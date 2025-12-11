package taethaprod.gunners.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import taethaprod.gunners.item.GunItem;

/**
 * Prevent right/left hand swing animation when holding our guns.
 * Fixes cases where other combat mods still trigger arm swings, breaking our firing anim.
 */
@Mixin(value = PlayerEntity.class, priority = 2000)
public class PlayerEntitySwingMixin {
    @Inject(method = "swingHand(Lnet/minecraft/util/Hand;)V", at = @At("HEAD"), cancellable = true)
    private void gunners$stopSwing(Hand hand, CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (player.getStackInHand(hand).getItem() instanceof GunItem) {
            ci.cancel();
        }
    }

    @Inject(method = "swingHand(Lnet/minecraft/util/Hand;Z)V", at = @At("HEAD"), cancellable = true)
    private void gunners$stopSwing2(Hand hand, boolean fromServerPlayer, CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (player.getStackInHand(hand).getItem() instanceof GunItem) {
            ci.cancel();
        }
    }
}
