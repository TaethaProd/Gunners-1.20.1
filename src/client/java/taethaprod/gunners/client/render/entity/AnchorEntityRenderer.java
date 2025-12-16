package taethaprod.gunners.client.render.entity;

import mod.azure.azurelib.cache.object.BakedGeoModel;
import mod.azure.azurelib.renderer.GeoEntityRenderer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import taethaprod.gunners.client.model.AnchorEntityModel;
import taethaprod.gunners.entity.AnchorEntity;

public class AnchorEntityRenderer extends GeoEntityRenderer<AnchorEntity> {
    public AnchorEntityRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new AnchorEntityModel());
    }

    @Override
    public void preRender(MatrixStack poseStack, AnchorEntity animatable, BakedGeoModel model, VertexConsumerProvider bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        // Lift the model so its bottom rests on the block, then shrink to the intended size
        poseStack.translate(0.0f, 0.21f, 0.0f);
        poseStack.scale(0.1f, 0.1f, 0.1f);
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
