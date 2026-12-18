package com.example.witherforcefield;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;

public class ForcefieldClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ForcefieldConfig.init(FabricLoader.getInstance().getConfigDir());
		ForcefieldConfig.load();
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> ForcefieldCommand.register(dispatcher));

		// Fires for every living-entity renderer, including both the default and slim player renderers.
		LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, helper, context) -> {
			if (entityRenderer instanceof AvatarRenderer<?> avatarRenderer) {
				helper.register(new ForcefieldLayer(avatarRenderer));
			}
		});
	}
}
