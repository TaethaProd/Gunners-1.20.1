package taethaprod.gunners.registry;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.EntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import taethaprod.gunners.Gunners;
import taethaprod.gunners.entity.GunProjectileEntity;

public class GunnersEntities {
    public static EntityType<GunProjectileEntity> PROJECTILE;

    public static void register() {
        PROJECTILE = Registry.register(
                Registries.ENTITY_TYPE,
                Gunners.id("gun_projectile"),
                FabricEntityTypeBuilder.<GunProjectileEntity>create(SpawnGroup.MISC, GunProjectileEntity::new)
                        .dimensions(EntityDimensions.fixed(0.25f, 0.25f))
                        .trackRangeBlocks(64)
                        .trackedUpdateRate(20)
                        .build()
        );
    }
}
