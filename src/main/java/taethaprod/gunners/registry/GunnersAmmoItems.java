package taethaprod.gunners.registry;

import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import taethaprod.gunners.Gunners;

public class GunnersAmmoItems {
    public static Item PISTOL_AMMO;
    public static Item SHOTGUN_SHELL;
    public static Item SNIPER_AMMO;
    public static Item BALROG_AMMO;

    public static void register() {
        PISTOL_AMMO = register("pistol_ammo");
        SHOTGUN_SHELL = register("shotgun_shell");
        SNIPER_AMMO = register("sniper_ammo");
        BALROG_AMMO = register("balrog_ammo");
    }

    private static Item register(String name) {
        return Registry.register(Registries.ITEM, Gunners.id(name), new Item(new Item.Settings()));
    }
}
