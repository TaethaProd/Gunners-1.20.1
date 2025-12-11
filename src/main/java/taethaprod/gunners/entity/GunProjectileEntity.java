package taethaprod.gunners.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.FlyingItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;

public class GunProjectileEntity extends PersistentProjectileEntity implements FlyingItemEntity {
    private static final TrackedData<Float> FORCED_YAW = DataTracker.registerData(GunProjectileEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private float extraDamage = 0f;
    private ItemStack renderStack = ItemStack.EMPTY;

    public GunProjectileEntity(EntityType<? extends GunProjectileEntity> type, World world) {
        super(type, world);
        this.pickupType = PickupPermission.DISALLOWED;
    }

    public GunProjectileEntity(EntityType<? extends GunProjectileEntity> type, LivingEntity owner, World world, float damage, net.minecraft.item.Item ammoItem) {
        super(type, owner, world);
        this.extraDamage = damage;
        this.pickupType = PickupPermission.DISALLOWED;
        if (ammoItem != null) {
            this.renderStack = new ItemStack(ammoItem);
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult hitResult) {
        Entity target = hitResult.getEntity();
        Entity owner = this.getOwner();
        var damageSource = owner == null ? this.getDamageSources().arrow(this, this) : this.getDamageSources().arrow(this, owner);
        target.damage(damageSource, (float) getDamage());
        if (!getWorld().isClient) this.discard();
    }

    @Override
    protected void onBlockHit(BlockHitResult blockHitResult) {
        // No arrow thunk/particles; just disappear
        if (!getWorld().isClient) this.discard();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            this.getWorld().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
        }
        if (!getWorld().isClient && this.age > 40) {
            this.discard();
        }
        // PersistentProjectileEntity applies drag; re-apply original velocity to keep bullets snappy
        this.setVelocity(this.getVelocity());
        if (getOwner() instanceof LivingEntity) {
            // Keep yaw stable like HWG bullets
            this.setYaw(this.dataTracker.get(FORCED_YAW));
        }
    }

    @Override
    protected float getDragInWater() {
        return 0.99F;
    }

    @Override
    public double getDamage() {
        return super.getDamage() + extraDamage;
    }

    @Override
    public ItemStack asItemStack() {
        return renderStack.isEmpty() ? new ItemStack(net.minecraft.item.Items.ARROW) : renderStack;
    }

    @Override
    public ItemStack getStack() {
        return renderStack;
    }

    @Override
    public boolean hasNoGravity() {
        return true;
    }

    @Override
    protected SoundEvent getHitSound() {
        // Use a light metallic click instead of arrow thud
        return SoundEvents.ITEM_CROSSBOW_HIT;
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(FORCED_YAW, 0f);
    }

    @Override
    public void writeCustomDataToNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putFloat("ForcedYaw", this.dataTracker.get(FORCED_YAW));
    }

    @Override
    public void readCustomDataFromNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.dataTracker.set(FORCED_YAW, nbt.getFloat("ForcedYaw"));
    }
}
