package clientweather;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.level.biome.Biome;

/**
 * Client-side weather override. Purely visual: neither a remote server nor the integrated
 * singleplayer server ever sees any of this.
 */
public final class WeatherOverride {
	public enum Mode {
		SERVER("server", "Server-Wetter"),
		CLEAR("clear", "Klar"),
		RAIN("rain", "Regen"),
		SNOW("snow", "Schneefall"),
		THUNDER("thunder", "Gewitter"),
		BLIZZARD("blizzard", "Schneesturm");

		public final String id;
		public final String displayName;

		Mode(String id, String displayName) {
			this.id = id;
			this.displayName = displayName;
		}

		static Mode byId(String id) {
			for (Mode m : values()) {
				if (m.id.equalsIgnoreCase(id)) return m;
			}
			return SERVER;
		}
	}

	private static final long FADE_MS = 4000L;

	private static Mode mode = Mode.SERVER;
	private static float intensity = 1.0F;

	private static long fadeStart = 0L;
	private static float fadeFromRain;
	private static float fadeFromThunder;

	private WeatherOverride() {}

	public static Mode mode() {
		return mode;
	}

	public static int intensityPercent() {
		return Math.round(intensity * 100.0F);
	}

	/** {@code shownRain}/{@code shownThunder} are what is on screen right now, so the change fades in from there. */
	public static void setMode(Mode newMode, float shownRain, float shownThunder) {
		startFade(shownRain, shownThunder);
		mode = newMode;
		save();
	}

	public static void setIntensity(int percent, float shownRain, float shownThunder) {
		startFade(shownRain, shownThunder);
		intensity = Math.clamp(percent / 100.0F, 0.01F, 1.0F);
		save();
	}

	private static void startFade(float shownRain, float shownThunder) {
		fadeFromRain = shownRain;
		fadeFromThunder = shownThunder;
		fadeStart = System.currentTimeMillis();
	}

	private static float fadeProgress() {
		if (fadeStart == 0L) return 1.0F;
		float t = (System.currentTimeMillis() - fadeStart) / (float) FADE_MS;
		if (t >= 1.0F) {
			fadeStart = 0L;
			return 1.0F;
		}
		t = Math.max(t, 0.0F);
		return t * t * (3.0F - 2.0F * t);
	}

	/** Also true while fading back to server weather, otherwise the fade-out would snap. */
	public static boolean active() {
		return mode != Mode.SERVER || fadeStart != 0L;
	}

	public static float rain(float vanillaRain) {
		float target = switch (mode) {
			case SERVER -> vanillaRain;
			case CLEAR -> 0.0F;
			default -> intensity;
		};
		float t = fadeProgress();
		return t >= 1.0F ? target : fadeFromRain + (target - fadeFromRain) * t;
	}

	public static float thunder(float vanillaThunder) {
		float target = switch (mode) {
			case SERVER -> vanillaThunder;
			case THUNDER, BLIZZARD -> intensity;
			default -> 0.0F;
		};
		float t = fadeProgress();
		return t >= 1.0F ? target : fadeFromThunder + (target - fadeFromThunder) * t;
	}

	/** Precipitation to draw everywhere, or {@code null} to let the biome decide. */
	public static Biome.Precipitation precipitation() {
		return switch (mode) {
			case RAIN, THUNDER -> Biome.Precipitation.RAIN;
			case SNOW, BLIZZARD -> Biome.Precipitation.SNOW;
			default -> null;
		};
	}

	private static Path configFile() {
		return FabricLoader.getInstance().getConfigDir().resolve("clientweather.properties");
	}

	public static void load() {
		Path file = configFile();
		if (!Files.exists(file)) return;
		Properties props = new Properties();
		try (Reader reader = Files.newBufferedReader(file)) {
			props.load(reader);
			mode = Mode.byId(props.getProperty("mode", "server"));
			intensity = Math.clamp(Float.parseFloat(props.getProperty("intensity", "1.0")), 0.01F, 1.0F);
		} catch (IOException | NumberFormatException e) {
			ClientWeatherMod.LOGGER.warn("Could not read clientweather.properties", e);
		}
	}

	private static void save() {
		Properties props = new Properties();
		props.setProperty("mode", mode.id);
		props.setProperty("intensity", String.format(Locale.ROOT, "%.2f", intensity));
		try {
			Files.createDirectories(configFile().getParent());
			try (Writer writer = Files.newBufferedWriter(configFile())) {
				props.store(writer, "Client Weather - set in game with /cweather");
			}
		} catch (IOException e) {
			ClientWeatherMod.LOGGER.warn("Could not save clientweather.properties", e);
		}
	}
}
