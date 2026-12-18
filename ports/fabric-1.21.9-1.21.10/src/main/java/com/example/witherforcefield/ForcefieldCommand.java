package com.example.witherforcefield;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

/**
 * Client-side chat commands (they never go to the server):
 *   /forcefield                 shows the current settings
 *   /forcefield on | off | toggle
 *   /forcefield speed <0-10>
 *   /forcefield color <#RRGGBB>
 *   /forcefield reset
 *   /forcefield reload          re-reads config/witherforcefield.json
 */
public final class ForcefieldCommand {

	private ForcefieldCommand() {
	}

	public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
		dispatcher.register(ClientCommandManager.literal("forcefield")
				.executes(ForcefieldCommand::status)
				.then(ClientCommandManager.literal("on").executes(ctx -> setEnabled(ctx, true)))
				.then(ClientCommandManager.literal("off").executes(ctx -> setEnabled(ctx, false)))
				.then(ClientCommandManager.literal("toggle").executes(ForcefieldCommand::toggle))
				.then(ClientCommandManager.literal("speed")
						.then(ClientCommandManager.argument("value", FloatArgumentType.floatArg(0.0f, 10.0f))
								.executes(ForcefieldCommand::speed)))
				.then(ClientCommandManager.literal("color")
						.then(ClientCommandManager.argument("hex", StringArgumentType.greedyString())
								.executes(ForcefieldCommand::color)))
				.then(ClientCommandManager.literal("reset").executes(ForcefieldCommand::reset))
				.then(ClientCommandManager.literal("reload").executes(ForcefieldCommand::reload))
		);
	}

	private static void say(CommandContext<FabricClientCommandSource> ctx, String text) {
		Component message = Component.literal("[Forcefield] " + text);
		ctx.getSource().sendFeedback(message);
	}

	private static int status(CommandContext<FabricClientCommandSource> ctx) {
		ForcefieldConfig c = ForcefieldConfig.get();
		say(ctx, (c.enabled ? "ON" : "OFF") + ", speed " + c.speed + ", color " + c.color);
		return 1;
	}

	private static int setEnabled(CommandContext<FabricClientCommandSource> ctx, boolean value) {
		ForcefieldConfig.get().enabled = value;
		ForcefieldConfig.save();
		say(ctx, value ? "Enabled." : "Disabled.");
		return 1;
	}

	private static int toggle(CommandContext<FabricClientCommandSource> ctx) {
		return setEnabled(ctx, !ForcefieldConfig.get().enabled);
	}

	private static int speed(CommandContext<FabricClientCommandSource> ctx) {
		float value = FloatArgumentType.getFloat(ctx, "value");
		ForcefieldConfig.get().setSpeed(value);
		ForcefieldConfig.save();
		say(ctx, "Speed set to " + ForcefieldConfig.get().speed + " (1.0 = same as the Wither).");
		return 1;
	}

	private static int color(CommandContext<FabricClientCommandSource> ctx) {
		String hex = StringArgumentType.getString(ctx, "hex");
		if (ForcefieldConfig.get().setColor(hex)) {
			ForcefieldConfig.save();
			say(ctx, "Color set to " + ForcefieldConfig.get().color + ".");
			return 1;
		}
		say(ctx, "Invalid color. Use #RRGGBB, for example /forcefield color #00AAFF");
		return 0;
	}

	private static int reset(CommandContext<FabricClientCommandSource> ctx) {
		ForcefieldConfig.resetToDefaults();
		say(ctx, "Reset to defaults.");
		return 1;
	}

	private static int reload(CommandContext<FabricClientCommandSource> ctx) {
		ForcefieldConfig.load();
		say(ctx, "Reloaded config/witherforcefield.json.");
		return 1;
	}
}
