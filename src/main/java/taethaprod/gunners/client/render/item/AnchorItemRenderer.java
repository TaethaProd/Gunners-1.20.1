package taethaprod.gunners.client.render.item;

import mod.azure.azurelib.cache.object.BakedGeoModel;
import mod.azure.azurelib.renderer.GeoItemRenderer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import taethaprod.gunners.client.model.AnchorItemModel;
import taethaprod.gunners.item.AnchorItem;

public class AnchorItemRenderer extends GeoItemRenderer<AnchorItem> {
    public AnchorItemRenderer(AnchorItemModel model) {
        super(model);
    }

    @Override
    public void preRender(MatrixStack poseStack, AnchorItem animatable, BakedGeoModel model, VertexConsumerProvider bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
