package taethaprod.gunners.registry;

import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import taethaprod.gunners.Gunners;
import taethaprod.gunners.config.GunnersConfig;
import taethaprod.gunners.item.GunItem;

public class GunnersGunItems {
    public static Item PISTOL;
    public static Item SHOTGUN;
    public static Item SNIPER;
    public static Item BALROG;

    private static final GunnersConfig.Gun SHOTGUN_DEFAULT = new GunnersConfig.Gun(3.0f, 5, 4);
    private static final GunnersConfig.Gun BALROG_DEFAULT = new GunnersConfig.Gun(5.0f, 5, 6);

    public static void register() {
        var cfg = taethaprod.gunners.config.GunnersConfig.INSTANCE.guns;
        PISTOL = registerGun("pistol", GunItem.GunType.PISTOL, cfg.pistol.damage, 0.625f, cfg.pistol.maxShots);
        SHOTGUN = registerGun("shotgun", GunItem.GunType.SHOTGUN, SHOTGUN_DEFAULT.damage, 1.16f, SHOTGUN_DEFAULT.maxShots);
        SNIPER = registerGun("sniper_rifle", GunItem.GunType.SNIPER, cfg.sniper.damage, 0.44f, cfg.sniper.maxShots);
        BALROG = registerGun("balrog_gun", GunItem.GunType.BALROG, BALROG_DEFAULT.damage, 1.0f, BALROG_DEFAULT.maxShots);
    }

    private static Item registerGun(String name, GunItem.GunType type, float damage, float firingAnimSeconds, int maxShots) {
        var assetSubpath = Gunners.id(name + "/" + name);
        Item item = new GunItem(new Item.Settings().maxCount(1), type, assetSubpath,
                switch (type) {
                    case PISTOL -> GunnersSounds.PISTOL;
                    case SHOTGUN -> GunnersSounds.SHOTGUN;
                    case SNIPER -> GunnersSounds.SNIPER;
                    case BALROG -> GunnersSounds.BALROG;
                },
                switch (type) {
                    case PISTOL -> GunnersSounds.PISTOL_RELOAD;
                    case SHOTGUN -> GunnersSounds.SHOTGUN_RELOAD;
                    case SNIPER -> GunnersSounds.SNIPER_RELOAD;
                    case BALROG -> GunnersSounds.BALROG_RELOAD;
                },
                damage,
                firingAnimSeconds,
                maxShots);
        return Registry.register(Registries.ITEM, Gunners.id(name), item);
    }
}
