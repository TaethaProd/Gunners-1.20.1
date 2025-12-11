package taethaprod.gunners.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import taethaprod.gunners.item.GunItem;

/**
 * Prevents equip/swing bob on guns by pinning equip progress to 1.0 when holding same item.
 */
@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Shadow private float equipProgressMainHand;
    @Shadow private float equipProgressOffHand;
    @Shadow private float prevEquipProgressMainHand;
    @Shadow private float prevEquipProgressOffHand;
    @Shadow private ItemStack mainHand;
    @Shadow private ItemStack offHand;

    @Inject(method = "updateHeldItems", at = @At("TAIL"))
    private void gunners$cancelEquipBob(CallbackInfo ci) {
        var player = MinecraftClient.getInstance().player;
        if (player == null) return;

        ItemStack main = player.getMainHandStack();
        ItemStack off = player.getOffHandStack();

        if (this.mainHand.getItem() instanceof GunItem && ItemStack.areEqual(this.mainHand, main)) {
            this.equipProgressMainHand = 1.0F;
            this.prevEquipProgressMainHand = 1.0F;
            this.mainHand = main;
        }
        if (this.offHand.getItem() instanceof GunItem && ItemStack.areEqual(this.offHand, off)) {
            this.equipProgressOffHand = 1.0F;
            this.prevEquipProgressOffHand = 1.0F;
            this.offHand = off;
        }
    }
}
