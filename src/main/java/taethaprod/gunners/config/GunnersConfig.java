package taethaprod.gunners.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Simple JSON config to tweak gun damage and spell cooldowns.
 */
public class GunnersConfig {
    public Guns guns = new Guns();
    public Anchor anchor = new Anchor();

    public static class Guns {
        public Gun pistol = new Gun(4.0f, 60, 5);
        public Gun sniper = new Gun(8.0f, 5, 1);
    }

    public static class Gun {
        public float damage;
        public int spellCooldownSeconds;
        public int maxShots;

        public Gun(float damage, int spellCooldownSeconds, int maxShots) {
            this.damage = damage;
            this.spellCooldownSeconds = spellCooldownSeconds;
            this.maxShots = maxShots;
        }

        // for gson
        public Gun() {}
    }

    public static class Anchor {
        public int mainCooldownSeconds = 60;
        public int teleportCooldownSeconds = 15;
        public int lifetimeSeconds = 30;
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("gunners.json");
    public static GunnersConfig INSTANCE = new GunnersConfig();

    public static void load() {
        if (Files.exists(PATH)) {
            try (Reader reader = Files.newBufferedReader(PATH)) {
                INSTANCE = GSON.fromJson(reader, GunnersConfig.class);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        save(); // write defaults if missing or after load to ensure new fields
    }

    public static void save() {
        try {
            Files.createDirectories(PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(PATH)) {
                GSON.toJson(INSTANCE, writer);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
