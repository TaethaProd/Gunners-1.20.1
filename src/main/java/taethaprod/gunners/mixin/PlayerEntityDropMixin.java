package taethaprod.gunners.mixin;

import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import taethaprod.gunners.item.GunItem;

@Mixin(value = PlayerEntity.class, priority = 2000)
public abstract class PlayerEntityDropMixin {
    @Inject(method = "dropItem(Lnet/minecraft/item/ItemStack;ZZ)Lnet/minecraft/entity/ItemEntity;", at = @At("HEAD"), cancellable = true)
    private void gunners$blockConjuredDrop(ItemStack stack, boolean throwRandomly, boolean retainOwnership, CallbackInfoReturnable<ItemEntity> cir) {
        if (!(stack.getItem() instanceof GunItem)) return;
        var nbt = stack.getNbt();
        if (nbt == null || !nbt.contains(GunItem.ORIGINAL_STACK_KEY)) return;

        PlayerEntity player = (PlayerEntity) (Object) this;
        var original = ItemStack.fromNbt(nbt.getCompound(GunItem.ORIGINAL_STACK_KEY));

        // Restore original item to main hand if empty, otherwise offer to inventory
        if (player.getMainHandStack() == stack) {
            player.setStackInHand(Hand.MAIN_HAND, original);
        } else {
            player.getInventory().offerOrDrop(original);
        }
        player.currentScreenHandler.sendContentUpdates();
        cir.setReturnValue(null); // cancel drop
    }
}
