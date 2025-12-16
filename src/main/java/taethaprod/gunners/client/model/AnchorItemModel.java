package taethaprod.gunners.client.model;

import mod.azure.azurelib.model.DefaultedItemGeoModel;
import net.minecraft.util.Identifier;
import taethaprod.gunners.Gunners;
import taethaprod.gunners.item.AnchorItem;

public class AnchorItemModel extends DefaultedItemGeoModel<AnchorItem> {
    public static final Identifier MODEL_ID = Gunners.id("item/anchor/anchor");

    public AnchorItemModel() {
        super(MODEL_ID);
    }

    @Override
    public Identifier getModelResource(AnchorItem animatable) {
        return new Identifier(MODEL_ID.getNamespace(), "geo/item/anchor/anchor.geo.json");
    }

    @Override
    public Identifier getTextureResource(AnchorItem animatable) {
        return new Identifier(MODEL_ID.getNamespace(), "textures/item/anchor/anchor.png");
    }

    @Override
    public Identifier getAnimationResource(AnchorItem animatable) {
        return new Identifier(MODEL_ID.getNamespace(), "animations/item/anchor/anchor.animation.json");
    }
}
