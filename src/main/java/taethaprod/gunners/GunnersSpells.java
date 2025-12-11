package taethaprod.gunners;

import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.spell_engine.api.event.CombatEvents;
import net.spell_engine.api.spell.SpellInfo;
import net.spell_engine.api.spell.SpellContainer;
import net.spell_engine.internals.SpellContainerHelper;
import taethaprod.gunners.registry.GunnersGunItems;
import taethaprod.gunners.item.GunItem;
import net.minecraft.nbt.NbtCompound;
import taethaprod.gunners.config.GunnersConfig;

public class GunnersSpells {
    public static final String PISTOL_SPELL_ID = "gunners:pistol";
    public static final String SHOTGUN_SPELL_ID = "gunners:shotgun";
    public static final String SNIPER_SPELL_ID = "gunners:sniper_rifle";
    public static final String BALROG_SPELL_ID = "gunners:balrog_gun";

    public static void registerCallbacks() {
        CombatEvents.SPELL_CAST.register(args -> {
            var spellId = args.spell().id().toString();
            if (!(args.caster() instanceof ServerPlayerEntity player)) return;
            if (!isGunnersSpell(spellId)) return;

            giveRewardItem(args.spell(), player);
        });
    }

    private static boolean isGunnersSpell(String id) {
        return id.equals(PISTOL_SPELL_ID) || id.equals(SHOTGUN_SPELL_ID) || id.equals(SNIPER_SPELL_ID) || id.equals(BALROG_SPELL_ID);
    }

    private static void giveRewardItem(SpellInfo spell, ServerPlayerEntity player) {
        String id = spell.id().toString();
        if (isOnCooldown(player, id)) {
            return;
        }
        ItemStack stack = switch (id) {
            case PISTOL_SPELL_ID -> new ItemStack(GunnersGunItems.PISTOL);
            case SHOTGUN_SPELL_ID -> new ItemStack(GunnersGunItems.SHOTGUN);
            case SNIPER_SPELL_ID -> new ItemStack(GunnersGunItems.SNIPER);
            case BALROG_SPELL_ID -> new ItemStack(GunnersGunItems.BALROG);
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
            applyCooldown(player, id);
        }
    }

    // Cooldowns per spell (seconds) from config, tracked manually
    private static final java.util.Map<java.util.UUID, java.util.Map<String, Long>> spellCooldowns = new java.util.concurrent.ConcurrentHashMap<>();

    private static boolean isOnCooldown(ServerPlayerEntity player, String spellId) {
        long now = player.getWorld().getTime();
        long readyAt = spellCooldowns
                .getOrDefault(player.getUuid(), java.util.Collections.emptyMap())
                .getOrDefault(spellId, 0L);
        return now < readyAt;
    }

    private static void applyCooldown(ServerPlayerEntity player, String spellId) {
        int seconds = switch (spellId) {
            case PISTOL_SPELL_ID -> GunnersConfig.INSTANCE.guns.pistol.spellCooldownSeconds;
            case SHOTGUN_SPELL_ID -> GunnersConfig.INSTANCE.guns.shotgun.spellCooldownSeconds;
            case SNIPER_SPELL_ID -> GunnersConfig.INSTANCE.guns.sniper.spellCooldownSeconds;
            case BALROG_SPELL_ID -> GunnersConfig.INSTANCE.guns.balrog.spellCooldownSeconds;
            default -> 0;
        };
        if (seconds <= 0) return;
        long readyAt = player.getWorld().getTime() + seconds * 20L;
        spellCooldowns.computeIfAbsent(player.getUuid(), k -> new java.util.concurrent.ConcurrentHashMap<>())
                .put(spellId, readyAt);
    }
}
