package taethaprod.gunners.mixin;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import taethaprod.gunners.item.GunItem;

@Mixin(LivingEntity.class)
public class LivingEntitySwingMixin {
    @Inject(method = "swingHand(Lnet/minecraft/util/Hand;)V", at = @At("HEAD"), cancellable = true)
    private void gunners$cancelSwing(Hand hand, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof ClientPlayerEntity)) {
            return;
        }
        ItemStack stack = self.getStackInHand(hand);
        if (stack.getItem() instanceof GunItem) {
            ci.cancel();
        }
    }
}
