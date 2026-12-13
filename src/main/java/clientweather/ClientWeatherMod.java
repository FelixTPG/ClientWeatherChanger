package clientweather;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;

import clientweather.WeatherOverride.Mode;

public class ClientWeatherMod implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("clientweather");

	@Override
	public void onInitializeClient() {
		WeatherOverride.load();
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> registerCommands(dispatcher));
		LOGGER.info("Client Weather loaded, mode: {}", WeatherOverride.mode().id);
	}

	private static void registerCommands(CommandDispatcher<FabricClientCommandSource> dispatcher) {
		LiteralArgumentBuilder<FabricClientCommandSource> root = ClientCommands.literal("cweather")
				.executes(ctx -> showStatus(ctx.getSource()));

		for (Mode mode : Mode.values()) {
			root.then(ClientCommands.literal(mode.id).executes(ctx -> applyMode(ctx.getSource(), mode)));
		}
		root.then(ClientCommands.literal("snowfall").executes(ctx -> applyMode(ctx.getSource(), Mode.SNOW)));
		root.then(ClientCommands.literal("reset").executes(ctx -> applyMode(ctx.getSource(), Mode.SERVER)));

		root.then(ClientCommands.literal("intensity")
				.executes(ctx -> {
					ctx.getSource().sendFeedback(message("Intensität: " + WeatherOverride.intensityPercent() + " %"));
					return 1;
				})
				.then(ClientCommands.argument("prozent", IntegerArgumentType.integer(1, 100))
						.executes(ctx -> {
							int percent = IntegerArgumentType.getInteger(ctx, "prozent");
							WeatherOverride.setIntensity(percent, shownRain(), shownThunder());
							ctx.getSource().sendFeedback(message("Intensität auf " + percent + " % gesetzt"));
							return 1;
						})));

		dispatcher.register(root);

		dispatcher.register(ClientCommands.literal("snowfall").executes(ctx ->
				applyMode(ctx.getSource(), WeatherOverride.mode() == Mode.SNOW ? Mode.SERVER : Mode.SNOW)));
	}

	private static int applyMode(FabricClientCommandSource source, Mode mode) {
		WeatherOverride.setMode(mode, shownRain(), shownThunder());
		if (mode == Mode.SERVER) {
			source.sendFeedback(message("Zurück zum normalen Server-Wetter"));
		} else {
			source.sendFeedback(message("Wetter (nur bei dir): " + mode.displayName));
		}
		return 1;
	}

	private static int showStatus(FabricClientCommandSource source) {
		source.sendFeedback(message("Modus: " + WeatherOverride.mode().displayName
				+ ", Intensität: " + WeatherOverride.intensityPercent() + " %"));
		source.sendFeedback(Component.literal(
				"/cweather <snow|rain|thunder|blizzard|clear|server>, /cweather intensity <1-100>, /snowfall")
				.withStyle(ChatFormatting.GRAY));
		return 1;
	}

	// These already include a running override, so a new mode fades in from what the player sees.
	private static float shownRain() {
		ClientLevel level = Minecraft.getInstance().level;
		return level == null ? 0.0F : level.getRainLevel(1.0F);
	}

	private static float shownThunder() {
		ClientLevel level = Minecraft.getInstance().level;
		return level == null ? 0.0F : level.getThunderLevel(1.0F);
	}

	private static Component message(String text) {
		return Component.literal("❄ ").withStyle(ChatFormatting.AQUA)
				.append(Component.literal(text).withStyle(ChatFormatting.WHITE));
	}
}
