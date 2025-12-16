package taethaprod.gunners.item;

import com.google.common.base.Suppliers;
import mod.azure.azurelib.animatable.GeoItem;
import mod.azure.azurelib.animatable.SingletonGeoAnimatable;
import mod.azure.azurelib.animatable.client.RenderProvider;
import mod.azure.azurelib.core.animatable.instance.AnimatableInstanceCache;
import mod.azure.azurelib.core.animation.AnimatableManager;
import mod.azure.azurelib.util.AzureLibUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import taethaprod.gunners.client.model.AnchorItemModel;
import taethaprod.gunners.client.render.item.AnchorItemRenderer;
import taethaprod.gunners.entity.AnchorEntity;
import taethaprod.gunners.registry.GunnersEntities;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class AnchorItem extends Item implements GeoItem {
    private final AnimatableInstanceCache cache = AzureLibUtil.createInstanceCache(this);
    private final Supplier<Object> renderProvider = Suppliers.memoize(() ->
            new RenderProvider() {
                private AnchorItemRenderer renderer;

                @Override
                public AnchorItemRenderer getCustomRenderer() {
                    if (renderer == null) {
                        renderer = new AnchorItemRenderer(new AnchorItemModel());
                    }
                    return renderer;
                }
            });

    public AnchorItem(Settings settings) {
        super(settings);
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        if (world.isClient) {
            return ActionResult.SUCCESS;
        }
        PlayerEntity player = context.getPlayer();
        BlockPos placePos = context.getBlockPos().offset(context.getSide());
        // Position the entity with its feet on the block surface
        Vec3d spawnPos = Vec3d.ofBottomCenter(placePos);

        AnchorEntity anchor = new AnchorEntity(GunnersEntities.ANCHOR, world);
        if (player != null) {
            anchor.setOwner(player);
        }
        anchor.refreshPositionAndAngles(spawnPos.x, spawnPos.y, spawnPos.z,
                player != null ? player.getYaw() : 0.0f, 0.0f);

        if (!world.isSpaceEmpty(anchor)) {
            return ActionResult.FAIL;
        }

        if (!world.spawnEntity(anchor)) {
            return ActionResult.FAIL;
        }
        if (player == null || !player.getAbilities().creativeMode) {
            context.getStack().decrement(1);
        }
        return ActionResult.SUCCESS;
    }

    // AzureLib animatable hooks
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // No animations for a static prop
    }

    @Override
    public boolean isPerspectiveAware() {
        return true;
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
}
