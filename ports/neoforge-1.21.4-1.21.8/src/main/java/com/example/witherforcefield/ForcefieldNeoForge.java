package com.example.witherforcefield;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = "witherforcefield", dist = Dist.CLIENT)
public class ForcefieldNeoForge {

	public ForcefieldNeoForge(IEventBus modBus) {
		ForcefieldConfig.init(FMLPaths.CONFIGDIR.get());
		ForcefieldConfig.load();
		modBus.addListener(ForcefieldNeoForge::addLayers);
		NeoForge.EVENT_BUS.addListener(ForcefieldNeoForge::registerCommands);
	}

	/** Adds the forcefield layer to the default and slim player renderers. */
	private static void addLayers(EntityRenderersEvent.AddLayers event) {
		for (PlayerSkin.Model skin : event.getSkins()) {
			EntityRenderer<? extends Player, ?> renderer = event.getSkin(skin);
			if (renderer instanceof PlayerRenderer playerRenderer) {
				playerRenderer.addLayer(new ForcefieldLayer(playerRenderer));
			}
		}
	}

	private static void registerCommands(RegisterClientCommandsEvent event) {
		ForcefieldCommand.register(event.getDispatcher());
	}
}
