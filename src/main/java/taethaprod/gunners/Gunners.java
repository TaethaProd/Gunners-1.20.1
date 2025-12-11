package taethaprod.gunners;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import taethaprod.gunners.registry.GunnersEntities;
import taethaprod.gunners.registry.GunnersSounds;
import taethaprod.gunners.config.GunnersConfig;
import taethaprod.gunners.config.SpellCooldownApplier;

public class Gunners implements ModInitializer {
	public static final String MOD_ID = "gunners";
	// Legacy packet ID removed with conjured items; kept here only if needed in future

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		GunnersConfig.load();
		GunnersSounds.register();
		GunnersEntities.register();
		GunnersItems.register();
		GunnersItemGroups.register();
		GunnersSpells.registerCallbacks();
		// Patch spell cooldowns from config on start and every data pack reload
		ServerLifecycleEvents.SERVER_STARTED.register(server -> SpellCooldownApplier.applyServer());
		ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> SpellCooldownApplier.applyServer());
		LOGGER.info("Loaded {}", MOD_ID);
	}

	public static Identifier id(String path) {
		return new Identifier(MOD_ID, path);
	}
}
