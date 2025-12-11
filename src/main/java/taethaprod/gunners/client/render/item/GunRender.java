package taethaprod.gunners.client.render.item;

import mod.azure.azurelib.cache.object.BakedGeoModel;
import mod.azure.azurelib.renderer.GeoItemRenderer;
import mod.azure.azurelib.renderer.layer.AutoGlowingGeoLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import taethaprod.gunners.client.model.GunModel;
import taethaprod.gunners.item.GunItem;

public class GunRender extends GeoItemRenderer<GunItem> {
    public GunRender(GunModel model, GunItem.GunType gunType) {
        super(model);
        if (gunType == GunItem.GunType.BALROG) {
            addRenderLayer(new AutoGlowingGeoLayer<>(this));
        }
    }

    @Override
    public void preRender(MatrixStack poseStack, GunItem animatable, BakedGeoModel model, VertexConsumerProvider bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
        // HWG hides rocket bone based on durability; we have no rocket launcher, so nothing extra here.
        // Keep hook if later needed.
    }
}
