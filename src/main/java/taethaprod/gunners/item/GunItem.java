package taethaprod.gunners.item;

import com.google.common.base.Suppliers;
import mod.azure.azurelib.animatable.GeoItem;
import mod.azure.azurelib.animatable.SingletonGeoAnimatable;
import mod.azure.azurelib.animatable.client.RenderProvider;
import mod.azure.azurelib.core.animatable.instance.AnimatableInstanceCache;
import mod.azure.azurelib.core.animation.AnimatableManager;
import mod.azure.azurelib.core.animation.AnimationController;
import mod.azure.azurelib.core.animation.Animation;
import mod.azure.azurelib.core.animation.RawAnimation;
import mod.azure.azurelib.core.object.PlayState;
import mod.azure.azurelib.util.AzureLibUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.spell_engine.api.spell.SpellContainer;
import net.spell_engine.internals.SpellCasterItemStack;
import taethaprod.gunners.client.model.GunModel;
import taethaprod.gunners.client.render.item.GunRender;
import taethaprod.gunners.entity.GunProjectileEntity;
import taethaprod.gunners.registry.GunnersEntities;

import java.util.function.Consumer;
import java.util.function.Supplier;


public class GunItem extends Item implements GeoItem, SpellCasterItemStack {
    public enum GunType {PISTOL, SHOTGUN, SNIPER, BALROG}

    private final GunType type;
    private final net.minecraft.util.Identifier assetSubpath;
    private final SoundEvent fireSound;
    private final SoundEvent reloadSound;
    private final float damage;
    // firing animation length (seconds), used for ROF/cooldown
    private final float firingAnimSeconds;
    private final int maxShots;
    public static final String ORIGINAL_STACK_KEY = "gunners_original_stack";
    public static final String SHOTS_USED_KEY = "gunners_shots_used";
    private final AnimatableInstanceCache cache = AzureLibUtil.createInstanceCache(this);
    private final Supplier<Object> renderProvider = Suppliers.memoize(() ->
            new RenderProvider() {
                private GunRender renderer;

                @Override
                public GunRender getCustomRenderer() {
                    if (renderer == null) {
                        renderer = new GunRender(new GunModel(assetSubpath, type), type);
                    }
                    return renderer;
                }
            });

    public GunItem(Settings settings, GunType type, net.minecraft.util.Identifier assetSubpath, SoundEvent fireSound, SoundEvent reloadSound, float damage, float firingAnimSeconds, int maxShots) {
        super(settings);
        this.type = type;
        this.assetSubpath = assetSubpath;
        this.fireSound = fireSound;
        this.reloadSound = reloadSound;
        this.damage = damage;
        this.firingAnimSeconds = firingAnimSeconds;
        this.maxShots = maxShots;
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        // Не даем начать новый выстрел/анимацию, пока не закончилась предыдущая
        if (user.getItemCooldownManager().isCoolingDown(this)) {
            return TypedActionResult.fail(stack);
        }
        if (!consumeAmmo(user)) {
            world.playSound(null, user.getX(), user.getY(), user.getZ(), reloadSound, SoundCategory.PLAYERS, 0.8f, 1.0f);
            triggerAnim(user, stack, "reload");
            return TypedActionResult.fail(stack);
        }
        if (!world.isClient) {
            shoot(world, user);
        }
        triggerAnim(user, stack, "firing");
        user.getItemCooldownManager().set(this, firingLengthTicks());
        world.playSound(null, user.getX(), user.getY(), user.getZ(), fireSound, SoundCategory.PLAYERS, 1.0f, 1.0f);
        handleConjuredShots(user, hand, stack);
        return TypedActionResult.success(stack, world.isClient());
    }

    private void shoot(World world, PlayerEntity user) {
        switch (type) {
            case PISTOL -> spawnProjectile(world, user, damage, 20.0f, 0.05f);
            case SHOTGUN -> {
                for (int i = 0; i < 6; i++) {
                    spawnProjectile(world, user, damage * 0.6f, 16.0f, 6.0f);
                }
            }
            case SNIPER -> spawnProjectile(world, user, damage * 2.5f, 28.0f, 0.0f);
            case BALROG -> spawnProjectile(world, user, damage * 1.2f, 18.0f, 0.0f);
        }
    }

    private void spawnProjectile(World world, PlayerEntity user, float dmg, float velocity, float inaccuracyDegrees) {
        GunProjectileEntity proj = new GunProjectileEntity(GunnersEntities.PROJECTILE, user, world, dmg, null);
        Vec3d dir = user.getRotationVec(1.0f);
        proj.setVelocity(dir.x, dir.y, dir.z, velocity, inaccuracyDegrees);
        world.spawnEntity(proj);
    }

    private int firingLengthTicks() {
        // Tie ROF to firing animation length (seconds * 20)
        return Math.max(1, Math.round(this.firingAnimSeconds * 20f));
    }

    private boolean consumeAmmo(PlayerEntity user) {
        // Ammo-less design: always allow shooting
        return true;
    }

    // AzureLib animatable
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", event -> {
            // Балрог (как в HWG) крутит idle в фоне, остальным — держим контроллер в стопе, чтобы триггеры перезапускали анимацию с начала
            if (type == GunType.BALROG) return event.setAndContinue(RawAnimation.begin().thenLoop("idle"));
            return PlayState.STOP;
        }).triggerableAnim("firing", RawAnimation.begin().then("firing", Animation.LoopType.PLAY_ONCE))
          .triggerableAnim("reload", RawAnimation.begin().then("reload", Animation.LoopType.PLAY_ONCE))
          .triggerableAnim("pullout", RawAnimation.begin().then("pullout", Animation.LoopType.PLAY_ONCE)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void createRenderer(Consumer<Object> consumer) {
        consumer.accept(renderProvider.get());
    }

    @Override
    public Supplier<Object> getRenderProvider() {
        return renderProvider;
    }

    @Override
    public boolean isItemBarVisible(ItemStack stack) {
        return this.maxShots > 0;
    }

    @Override
    public int getItemBarStep(ItemStack stack) {
        int remain = getShotsRemaining(stack);
        return Math.round(13.0f * (remain / (float) this.maxShots));
    }

    @Override
    public int getItemBarColor(ItemStack stack) {
        float f = Math.max(0.0f, getShotsRemaining(stack) / (float) this.maxShots);
        return MathHelper.hsvToRgb(f / 3.0f, 1.0f, 1.0f);
    }

    @Override
    public boolean isPerspectiveAware() {
        return true;
    }

    // Spell Engine: treat this item as a proxy caster so the spell hotbar stays visible
    @Override
    public SpellContainer getSpellContainer() {
        // Proxy container is now assigned via data/spell_assignments; return null here to avoid duplicate data
        return null;
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, world, entity, slot, selected);
        if (!(entity instanceof PlayerEntity player)) return;
        var nbt = stack.getOrCreateNbt();
        // If this is a conjured weapon and the player tries to stash it anywhere except the main hand, restore the original item.
        if (nbt.contains(ORIGINAL_STACK_KEY)) {
            boolean inMainHand = player.getMainHandStack() == stack;
            if (!inMainHand) {
                ItemStack original = ItemStack.fromNbt(nbt.getCompound(ORIGINAL_STACK_KEY));
                if (player.getInventory().getStack(slot) == stack) {
                    player.getInventory().setStack(slot, original);
                    player.currentScreenHandler.sendContentUpdates();
                }
                return;
            }
        }
        boolean played = nbt.getBoolean("gunners_pullout_played");
        if (selected) {
            // Force-stop vanilla/BetterCombat hand swing so our firing animation isn't overridden
            player.handSwinging = false;
            player.handSwingProgress = 0.0f;
            player.lastHandSwingProgress = 0.0f;
            if (!played) {
                triggerAnim(player, stack, "pullout");
                nbt.putBoolean("gunners_pullout_played", true);
            }
        } else {
            if (played) {
                nbt.putBoolean("gunners_pullout_played", false);
            }
        }
    }

    private void triggerAnim(PlayerEntity player, ItemStack stack, String anim) {
        // Let AzureLib handle id/sync; works client+server via GeoItem default trigger
        GeoItem.super.triggerAnim(player, GeoItem.getId(stack), "controller", anim);
    }

    private void handleConjuredShots(PlayerEntity user, Hand hand, ItemStack stack) {
        var nbt = stack.getOrCreateNbt();
        if (!nbt.contains(ORIGINAL_STACK_KEY)) {
            return;
        }
        int used = nbt.getInt(SHOTS_USED_KEY) + 1;
        if (used >= maxShots) {
            // Restore original stack
            var original = ItemStack.fromNbt(nbt.getCompound(ORIGINAL_STACK_KEY));
            user.setStackInHand(hand, original);
            user.currentScreenHandler.sendContentUpdates();
        } else {
            nbt.putInt(SHOTS_USED_KEY, used);
        }
    }

    private int getShotsRemaining(ItemStack stack) {
        if (this.maxShots <= 0) return 0;
        var nbt = stack.getNbt();
        int used = nbt != null ? nbt.getInt(SHOTS_USED_KEY) : 0;
        int remain = this.maxShots - used;
        return MathHelper.clamp(remain, 0, this.maxShots);
    }
}
