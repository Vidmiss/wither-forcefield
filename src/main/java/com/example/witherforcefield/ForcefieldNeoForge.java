package com.example.witherforcefield;

import net.minecraft.client.entity.ClientMannequin;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.player.PlayerModelType;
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
		for (PlayerModelType type : event.getSkins()) {
			AvatarRenderer<AbstractClientPlayer> player = event.getPlayerRenderer(type);
			if (player != null) {
				player.addLayer(new ForcefieldLayer(player));
			}
			AvatarRenderer<ClientMannequin> mannequin = event.getMannequinRenderer(type);
			if (mannequin != null) {
				mannequin.addLayer(new ForcefieldLayer(mannequin));
			}
		}
	}

	private static void registerCommands(RegisterClientCommandsEvent event) {
		ForcefieldCommand.register(event.getDispatcher());
	}
}
