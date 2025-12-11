package taethaprod.gunners.client.render.entity;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;
import taethaprod.gunners.entity.GunProjectileEntity;

public class GunProjectileRenderer extends FlyingItemEntityRenderer<GunProjectileEntity> {
    public GunProjectileRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
    }
}
