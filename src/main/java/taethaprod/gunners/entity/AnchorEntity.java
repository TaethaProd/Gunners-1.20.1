package taethaprod.gunners.entity;

import mod.azure.azurelib.animatable.GeoEntity;
import mod.azure.azurelib.core.animatable.instance.AnimatableInstanceCache;
import mod.azure.azurelib.core.animation.AnimatableManager;
import mod.azure.azurelib.util.AzureLibUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.network.packet.Packet;
import net.minecraft.scoreboard.AbstractTeam;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import taethaprod.gunners.GunnersItems;

import java.util.UUID;

/**
 * Simple placeable entity that behaves like a boat/minecart: it can be placed on
 * the ground, rendered via AzureLib, and removed by interaction or breaking.
 */
public class AnchorEntity extends Entity implements GeoEntity {
    private final AnimatableInstanceCache cache = AzureLibUtil.createInstanceCache(this);
    private static final double SLOW_RADIUS = 8.0;
    private static final int SLOW_DURATION_TICKS = 40;
    private static final int SLOW_AMPLIFIER = 1; // Slowness II
    private static final String OWNER_TAG = "Owner";
    private UUID ownerUuid;

    public AnchorEntity(EntityType<? extends AnchorEntity> type, World world) {
        super(type, world);
        this.intersectionChecked = true;
        this.setNoGravity(true);
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    public void tick() {
        super.tick();
        // Keep it stationary; physics aren't needed here.
        setVelocity(0.0, 0.0, 0.0);
        if (!getWorld().isClient && age % 10 == 0) {
            applySlowToNearbyEnemies();
        }
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isCollidable() {
        return true;
    }

    @Override
    public boolean isAttackable() {
        return true;
    }

    @Override
    public boolean canHit() {
        return true;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (getWorld().isClient) {
            return true;
        }
        if (!this.isRemoved()) {
            this.remove(RemovalReason.KILLED);
        }
        return true;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        if (nbt.containsUuid(OWNER_TAG)) {
            ownerUuid = nbt.getUuid(OWNER_TAG);
        }
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        if (ownerUuid != null) {
            nbt.putUuid(OWNER_TAG, ownerUuid);
        }
    }

    @Override
    public Packet<ClientPlayPacketListener> createSpawnPacket() {
        return new EntitySpawnS2CPacket(this);
    }

    @Override
    public ItemStack getPickBlockStack() {
        return new ItemStack(GunnersItems.ANCHOR);
    }

    public void setOwner(PlayerEntity player) {
        this.ownerUuid = player.getUuid();
    }

    private void applySlowToNearbyEnemies() {
        Box box = getBoundingBox().expand(SLOW_RADIUS);
        // Hostile mobs always affected
        getWorld().getEntitiesByClass(HostileEntity.class, box, Entity::isAlive)
                .forEach(this::applySlowEffect);

        // Enemy players: only if on opposing team to the owner
        if (ownerUuid != null) {
            PlayerEntity owner = getWorld().getPlayerByUuid(ownerUuid);
            AbstractTeam ownerTeam = owner != null ? owner.getScoreboardTeam() : null;
            getWorld().getEntitiesByClass(PlayerEntity.class, box, Entity::isAlive)
                    .forEach(player -> {
                        if (player.getUuid().equals(ownerUuid)) return;
                        AbstractTeam targetTeam = player.getScoreboardTeam();
                        if (ownerTeam != null && ownerTeam.equals(targetTeam)) {
                            return; // same team, skip
                        }
                        applySlowEffect(player);
                    });
        }
    }

    private void applySlowEffect(net.minecraft.entity.LivingEntity entity) {
        entity.addStatusEffect(new StatusEffectInstance(
                StatusEffects.SLOWNESS,
                SLOW_DURATION_TICKS,
                SLOW_AMPLIFIER,
                true,
                true
        ));
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (getWorld().isClient) {
            return ActionResult.SUCCESS;
        }
        discard();
        return ActionResult.SUCCESS;
    }

    // AzureLib hooks
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // No animations for a static prop
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
