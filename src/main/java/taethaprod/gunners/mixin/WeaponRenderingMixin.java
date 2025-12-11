package taethaprod.gunners.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import taethaprod.gunners.item.GunItem;

/**
 * Force a steady arm pose (like crossbow hold) when holding our guns, to avoid the vanilla swing/bob on use.
 */
@Mixin(PlayerEntityRenderer.class)
public class WeaponRenderingMixin {
    @Inject(method = "getArmPose", at = @At("TAIL"), cancellable = true)
    private static void gunners$pose(AbstractClientPlayerEntity player, Hand hand, CallbackInfoReturnable<BipedEntityModel.ArmPose> cir) {
        ItemStack stack = player.getStackInHand(hand);
        if (stack.getItem() instanceof GunItem) {
            cir.setReturnValue(BipedEntityModel.ArmPose.CROSSBOW_HOLD);
        }
    }
}
