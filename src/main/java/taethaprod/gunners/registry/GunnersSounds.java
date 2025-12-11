package taethaprod.gunners.registry;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import taethaprod.gunners.Gunners;

public class GunnersSounds {
    public static SoundEvent PISTOL;
    public static SoundEvent PISTOL_RELOAD;
    public static SoundEvent SHOTGUN;
    public static SoundEvent SHOTGUN_RELOAD;
    public static SoundEvent SNIPER;
    public static SoundEvent SNIPER_RELOAD;
    public static SoundEvent BALROG;
    public static SoundEvent BALROG_RELOAD;

    private static SoundEvent register(String id) {
        SoundEvent event = SoundEvent.of(Gunners.id(id));
        return Registry.register(Registries.SOUND_EVENT, Gunners.id(id), event);
    }

    public static void register() {
        PISTOL = register("hwg.pistol");
        PISTOL_RELOAD = register("hwg.pistolreload");
        SHOTGUN = register("hwg.shotgun");
        SHOTGUN_RELOAD = register("hwg.shotgunreload");
        SNIPER = register("hwg.sniper");
        SNIPER_RELOAD = register("hwg.sniperreload");
        BALROG = register("hwg.balrog");
        BALROG_RELOAD = register("hwg.balrogreload");
    }
}
