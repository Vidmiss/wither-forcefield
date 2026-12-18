package com.example.witherforcefield;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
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

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("forcefield")
				.executes(ForcefieldCommand::status)
				.then(Commands.literal("on").executes(ctx -> setEnabled(ctx, true)))
				.then(Commands.literal("off").executes(ctx -> setEnabled(ctx, false)))
				.then(Commands.literal("toggle").executes(ForcefieldCommand::toggle))
				.then(Commands.literal("speed")
						.then(Commands.argument("value", FloatArgumentType.floatArg(0.0f, 10.0f))
								.executes(ForcefieldCommand::speed)))
				.then(Commands.literal("color")
						.then(Commands.argument("hex", StringArgumentType.greedyString())
								.executes(ForcefieldCommand::color)))
				.then(Commands.literal("reset").executes(ForcefieldCommand::reset))
				.then(Commands.literal("reload").executes(ForcefieldCommand::reload))
		);
	}

	private static void say(CommandContext<CommandSourceStack> ctx, String text) {
		Component message = Component.literal("[Forcefield] " + text);
		ctx.getSource().sendSuccess(() -> message, false);
	}

	private static int status(CommandContext<CommandSourceStack> ctx) {
		ForcefieldConfig c = ForcefieldConfig.get();
		say(ctx, (c.enabled ? "ON" : "OFF") + ", speed " + c.speed + ", color " + c.color);
		return 1;
	}

	private static int setEnabled(CommandContext<CommandSourceStack> ctx, boolean value) {
		ForcefieldConfig.get().enabled = value;
		ForcefieldConfig.save();
		say(ctx, value ? "Enabled." : "Disabled.");
		return 1;
	}

	private static int toggle(CommandContext<CommandSourceStack> ctx) {
		return setEnabled(ctx, !ForcefieldConfig.get().enabled);
	}

	private static int speed(CommandContext<CommandSourceStack> ctx) {
		float value = FloatArgumentType.getFloat(ctx, "value");
		ForcefieldConfig.get().setSpeed(value);
		ForcefieldConfig.save();
		say(ctx, "Speed set to " + ForcefieldConfig.get().speed + " (1.0 = same as the Wither).");
		return 1;
	}

	private static int color(CommandContext<CommandSourceStack> ctx) {
		String hex = StringArgumentType.getString(ctx, "hex");
		if (ForcefieldConfig.get().setColor(hex)) {
			ForcefieldConfig.save();
			say(ctx, "Color set to " + ForcefieldConfig.get().color + ".");
			return 1;
		}
		say(ctx, "Invalid color. Use #RRGGBB, for example /forcefield color #00AAFF");
		return 0;
	}

	private static int reset(CommandContext<CommandSourceStack> ctx) {
		ForcefieldConfig.resetToDefaults();
		say(ctx, "Reset to defaults.");
		return 1;
	}

	private static int reload(CommandContext<CommandSourceStack> ctx) {
		ForcefieldConfig.load();
		say(ctx, "Reloaded config/witherforcefield.json.");
		return 1;
	}
}
