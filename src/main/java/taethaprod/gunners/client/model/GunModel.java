package taethaprod.gunners.client.model;

import mod.azure.azurelib.model.DefaultedItemGeoModel;
import net.minecraft.util.Identifier;
import taethaprod.gunners.Gunners;
import taethaprod.gunners.item.GunItem;

/**
 * HWG-style model wrapper for gun items.
 * Pass in asset path like "pistol/pistol"; we prepend "item/" to match geo/textures/animations layout.
 * Animations can be overridden per gun type similarly to HWG's GunModel.
 */
public class GunModel extends DefaultedItemGeoModel<GunItem> {
    private final Identifier assetPath;
    private final GunItem.GunType gunType;

    public GunModel(Identifier assetSubpath, GunItem.GunType gunType) {
        // DefaultedItemGeoModel base expects the root path without the "geo/" prefix.
        super(new Identifier(assetSubpath.getNamespace(), "item/" + assetSubpath.getPath()));
        this.assetPath = assetSubpath;
        this.gunType = gunType;
    }

    @Override
    public Identifier getModelResource(GunItem animatable) {
        return new Identifier(assetPath.getNamespace(), "geo/item/" + assetPath.getPath() + ".geo.json");
    }

    @Override
    public Identifier getTextureResource(GunItem animatable) {
        return new Identifier(assetPath.getNamespace(), "textures/item/" + assetPath.getPath() + ".png");
    }

    @Override
    public Identifier getAnimationResource(GunItem animatable) {
        // Match HWG pattern: choose animation path per gun type if needed
        return switch (gunType) {
            case PISTOL -> Gunners.id("animations/item/pistol/pistol.animation.json");
            case SHOTGUN -> Gunners.id("animations/item/shotgun/shotgun.animation.json");
            case SNIPER -> Gunners.id("animations/item/sniper_rifle/sniper_rifle.animation.json");
            case BALROG -> Gunners.id("animations/item/balrog_gun/balrog_gun.animation.json");
        };
    }
}
