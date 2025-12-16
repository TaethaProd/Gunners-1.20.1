package taethaprod.gunners.registry;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.EntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import taethaprod.gunners.Gunners;
import taethaprod.gunners.entity.AnchorEntity;
import taethaprod.gunners.entity.GunProjectileEntity;

public class GunnersEntities {
    public static EntityType<GunProjectileEntity> PROJECTILE;
    public static EntityType<AnchorEntity> ANCHOR;

    public static void register() {
        ANCHOR = Registry.register(
                Registries.ENTITY_TYPE,
                Gunners.id("anchor"),
                FabricEntityTypeBuilder.<AnchorEntity>create(SpawnGroup.MISC, AnchorEntity::new)
                        .dimensions(EntityDimensions.fixed(1.0f, 1.0f))
                        .trackRangeBlocks(64)
                        .trackedUpdateRate(10)
                        .build()
        );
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
