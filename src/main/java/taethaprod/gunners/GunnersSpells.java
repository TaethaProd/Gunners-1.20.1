package taethaprod.gunners;

import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import net.spell_engine.api.event.CombatEvents;
import net.spell_engine.api.spell.SpellInfo;
import net.spell_engine.api.spell.SpellContainer;
import net.spell_engine.internals.SpellContainerHelper;
import net.spell_engine.internals.casting.SpellCasterEntity;
import taethaprod.gunners.entity.AnchorEntity;
import taethaprod.gunners.registry.GunnersEntities;
import taethaprod.gunners.registry.GunnersGunItems;
import taethaprod.gunners.item.GunItem;
import net.minecraft.nbt.NbtCompound;
import taethaprod.gunners.config.GunnersConfig;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GunnersSpells {
    public static final String PISTOL_SPELL_ID = "gunners:pistol";
    public static final String SNIPER_SPELL_ID = "gunners:sniper_rifle";
    public static final String ANCHOR_SPELL_ID = "gunners:anchor";
    public static final String ANCHOR_TELEPORT_SPELL_ID = "gunners:anchor_teleport";
    private static final double ANCHOR_TELEPORT_RANGE = 25.0; // match anchor_teleport.json range

    public static void registerCallbacks() {
        CombatEvents.SPELL_CAST.register(args -> {
            var spellId = args.spell().id().toString();
            if (!(args.caster() instanceof ServerPlayerEntity player)) return;
            if (!isGunnersSpell(spellId)) return;
            if (spellId.equals(ANCHOR_SPELL_ID)) {
                handleAnchorCast(player);
            } else if (spellId.equals(ANCHOR_TELEPORT_SPELL_ID)) {
                handleAnchorTeleport(player);
            } else {
                giveRewardItem(args.spell(), player);
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            long now = server.getOverworld().getTime();
            anchors.entrySet().removeIf(entry -> {
                AnchorState state = entry.getValue();
                ServerWorld world = server.getWorld(state.worldKey());
                if (world == null) return true;
                var anchorEntity = world.getEntity(state.anchorUuid());
                boolean expired = now >= state.expiresAt() || anchorEntity == null || !anchorEntity.isAlive();
                if (expired && anchorEntity != null) {
                    anchorEntity.discard();
                }
                return expired;
            });
        });
    }

    private static boolean isGunnersSpell(String id) {
        return id.equals(PISTOL_SPELL_ID) || id.equals(SNIPER_SPELL_ID)
                || id.equals(ANCHOR_SPELL_ID) || id.equals(ANCHOR_TELEPORT_SPELL_ID);
    }

    private static void giveRewardItem(SpellInfo spell, ServerPlayerEntity player) {
        String id = spell.id().toString();
        if (isOnCooldown(player.getUuid(), player.getWorld().getTime(), id)) {
            return;
        }
        ItemStack stack = switch (id) {
            case PISTOL_SPELL_ID -> new ItemStack(GunnersGunItems.PISTOL);
            case SNIPER_SPELL_ID -> new ItemStack(GunnersGunItems.SNIPER);
            default -> ItemStack.EMPTY;
        };

        if (!stack.isEmpty()) {
            Hand hand = Hand.MAIN_HAND;
            ItemStack current = player.getStackInHand(hand);
            // Copy the spell container from the currently held item (likely the spell book)
            SpellContainer container = SpellContainerHelper.containerFromItemStack(current);
            if (container != null && container.isUsable()) {
                SpellContainerHelper.addContainerToItemStack(container.copy(), stack);
            }
            NbtCompound tag = stack.getOrCreateNbt();
            // Preserve the true original item even if we are swapping between conjured guns
            NbtCompound original = current.getOrCreateNbt().contains(GunItem.ORIGINAL_STACK_KEY)
                    ? current.getOrCreateNbt().getCompound(GunItem.ORIGINAL_STACK_KEY)
                    : current.writeNbt(new NbtCompound());
            tag.put(GunItem.ORIGINAL_STACK_KEY, original);
            tag.putInt(GunItem.SHOTS_USED_KEY, 0);
            player.setStackInHand(hand, stack);
            player.currentScreenHandler.sendContentUpdates();
            applyCooldown(player.getUuid(), player, player.getWorld().getTime(), switch (id) {
                case PISTOL_SPELL_ID -> GunnersConfig.INSTANCE.guns.pistol.spellCooldownSeconds;
                case SNIPER_SPELL_ID -> GunnersConfig.INSTANCE.guns.sniper.spellCooldownSeconds;
                default -> 0;
            }, id);
        }
    }

    // Cooldowns per spell (seconds) from config, tracked manually
    private static final Map<UUID, Map<String, Long>> spellCooldowns = new ConcurrentHashMap<>();

    private static boolean isOnCooldown(UUID playerId, long now, String spellId) {
        long readyAt = spellCooldowns
                .getOrDefault(playerId, java.util.Collections.emptyMap())
                .getOrDefault(spellId, 0L);
        return now < readyAt;
    }

    private static void applyCooldown(UUID playerId, ServerPlayerEntity player, long now, int seconds, String spellId) {
        if (seconds <= 0) return;
        long readyAt = now + seconds * 20L;
        spellCooldowns.computeIfAbsent(playerId, k -> new java.util.concurrent.ConcurrentHashMap<>())
                .put(spellId, readyAt);
        if (player != null) {
            imposeVisualCooldown(player, spellId, seconds);
        }
    }

    private static void imposeVisualCooldown(ServerPlayerEntity player, String spellId, int seconds) {
        if (seconds <= 0 || player == null) return;
        if (player instanceof SpellCasterEntity caster) {
            caster.getCooldownManager().set(new Identifier(spellId), seconds * 20);
        }
    }

    // Anchor handling
    private record AnchorState(RegistryKey<net.minecraft.world.World> worldKey, UUID anchorUuid, long expiresAt) { }
    private static final Map<UUID, AnchorState> anchors = new ConcurrentHashMap<>();

    private static void handleAnchorCast(ServerPlayerEntity player) {
        UUID playerId = player.getUuid();
        long now = player.getWorld().getTime();
        if (isOnCooldown(playerId, now, ANCHOR_SPELL_ID)) return;

        // Remove any old anchor
        AnchorState existing = anchors.remove(playerId);
        if (existing != null) {
            ServerWorld w = player.getServer().getWorld(existing.worldKey());
            if (w != null) {
                var e = w.getEntity(existing.anchorUuid());
                if (e != null) e.discard();
            }
        }

        var cfg = GunnersConfig.INSTANCE.anchor;
        AnchorEntity anchor = new AnchorEntity(GunnersEntities.ANCHOR, player.getWorld());
        anchor.setOwner(player);
        // Try to place slightly in front of the player to avoid overlap
        Vec3d forward = player.getRotationVec(1.0f).normalize().multiply(0.8);
        Vec3d spawn = player.getPos().add(forward);
        anchor.refreshPositionAndAngles(spawn.x, Math.floor(spawn.y), spawn.z, player.getYaw(), 0.0f);
        if (!player.getWorld().isSpaceEmpty(anchor)) {
            anchor.refreshPositionAndAngles(player.getX(), Math.floor(player.getY()), player.getZ(), player.getYaw(), 0.0f);
        }
        if (!player.getWorld().isSpaceEmpty(anchor)) {
            return;
        }
        player.getWorld().spawnEntity(anchor);

        long lifetimeTicks = cfg.lifetimeSeconds > 0 ? cfg.lifetimeSeconds * 20L : Long.MAX_VALUE;
        long expiresAt = lifetimeTicks == Long.MAX_VALUE ? Long.MAX_VALUE : now + lifetimeTicks;
        anchors.put(playerId, new AnchorState(player.getWorld().getRegistryKey(), anchor.getUuid(), expiresAt));
        applyCooldown(playerId, player, now, cfg.mainCooldownSeconds, ANCHOR_SPELL_ID);
    }

    private static void handleAnchorTeleport(ServerPlayerEntity player) {
        UUID playerId = player.getUuid();
        long now = player.getWorld().getTime();
        if (isOnCooldown(playerId, now, ANCHOR_TELEPORT_SPELL_ID)) {
            long readyAt = spellCooldowns.getOrDefault(playerId, java.util.Collections.emptyMap())
                    .getOrDefault(ANCHOR_TELEPORT_SPELL_ID, 0L);
            int remaining = (int) Math.ceil((readyAt - now) / 20.0);
            imposeVisualCooldown(player, ANCHOR_TELEPORT_SPELL_ID, remaining);
            return;
        }

        AnchorState state = anchors.get(playerId);
        if (state == null) {
            notifyMissingAnchor(player);
            return;
        }
        ServerWorld world = player.getServer().getWorld(state.worldKey());
        if (world == null) {
            anchors.remove(playerId);
            notifyMissingAnchor(player);
            return;
        }
        var anchorEntity = world.getEntity(state.anchorUuid());
        if (anchorEntity == null || !anchorEntity.isAlive()) {
            anchors.remove(playerId);
            notifyMissingAnchor(player);
            return;
        }
        long nowWorld = player.getWorld().getTime();
        if (nowWorld >= state.expiresAt()) {
            anchors.remove(playerId);
            notifyMissingAnchor(player);
            return;
        }
        if (player.squaredDistanceTo(anchorEntity) > ANCHOR_TELEPORT_RANGE * ANCHOR_TELEPORT_RANGE) {
            notifyAnchorTooFar(player);
            return;
        }
        Vec3d pos = anchorEntity.getPos();
        player.requestTeleport(pos.x, pos.y, pos.z);
        player.setVelocity(Vec3d.ZERO);
        player.fallDistance = 0;
        applyCooldown(playerId, player, nowWorld, GunnersConfig.INSTANCE.anchor.teleportCooldownSeconds, ANCHOR_TELEPORT_SPELL_ID);
    }

    private static void notifyMissingAnchor(ServerPlayerEntity player) {
        player.sendMessage(Text.translatable("message.gunners.anchor_required"), true);
        clearVisualCooldown(player, ANCHOR_TELEPORT_SPELL_ID);
    }

    private static void notifyAnchorTooFar(ServerPlayerEntity player) {
        player.sendMessage(Text.translatable("message.gunners.anchor_too_far"), true);
        clearVisualCooldown(player, ANCHOR_TELEPORT_SPELL_ID);
    }

    private static void clearVisualCooldown(ServerPlayerEntity player, String spellId) {
        if (player instanceof SpellCasterEntity caster) {
            caster.getCooldownManager().set(new Identifier(spellId), 0);
        }
    }
}
