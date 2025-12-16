package taethaprod.gunners.client.model;

import mod.azure.azurelib.model.DefaultedEntityGeoModel;
import net.minecraft.util.Identifier;
import taethaprod.gunners.entity.AnchorEntity;

public class AnchorEntityModel extends DefaultedEntityGeoModel<AnchorEntity> {
    public AnchorEntityModel() {
        super(AnchorItemModel.MODEL_ID);
    }

    @Override
    public Identifier getModelResource(AnchorEntity animatable) {
        return new Identifier(AnchorItemModel.MODEL_ID.getNamespace(), "geo/item/anchor/anchor.geo.json");
    }

    @Override
    public Identifier getTextureResource(AnchorEntity animatable) {
        return new Identifier(AnchorItemModel.MODEL_ID.getNamespace(), "textures/item/anchor/anchor.png");
    }

    @Override
    public Identifier getAnimationResource(AnchorEntity animatable) {
        return new Identifier(AnchorItemModel.MODEL_ID.getNamespace(), "animations/item/anchor/anchor.animation.json");
    }
}
