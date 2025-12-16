package taethaprod.gunners.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import taethaprod.gunners.item.GunItem;

/**
 * Cancel hand swing animations when holding our guns.
 * This prevents external combat mods from overriding the firing animation.
 */
@Mixin(value = LivingEntity.class, priority = 2000)
public class LivingEntitySwingMixin {
    @Inject(method = "swingHand(Lnet/minecraft/util/Hand;)V", at = @At("HEAD"), cancellable = true)
    private void gunners$cancelSwing(Hand hand, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.getStackInHand(hand).getItem() instanceof GunItem) {
            ci.cancel();
        }
    }

    @Inject(method = "swingHand(Lnet/minecraft/util/Hand;Z)V", at = @At("HEAD"), cancellable = true)
    private void gunners$cancelSwing2(Hand hand, boolean bl, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.getStackInHand(hand).getItem() instanceof GunItem) {
            ci.cancel();
        }
    }
}
