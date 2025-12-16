package taethaprod.gunners;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import taethaprod.gunners.registry.GunnersEntities;
import taethaprod.gunners.client.render.entity.AnchorEntityRenderer;
import taethaprod.gunners.client.render.entity.GunProjectileRenderer;
import taethaprod.gunners.config.SpellCooldownApplier;

public class GunnersClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityRendererRegistry.register(GunnersEntities.ANCHOR, AnchorEntityRenderer::new);
		EntityRendererRegistry.register(GunnersEntities.PROJECTILE, GunProjectileRenderer::new);
		// Ensure client-side spell registry picks up config cooldowns
		SpellCooldownApplier.applyClient();
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> SpellCooldownApplier.applyClient());
	}
}
