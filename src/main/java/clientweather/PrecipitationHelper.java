package clientweather;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

public final class PrecipitationHelper {
	private PrecipitationHelper() {}

	/** Forced precipitation at {@code pos}, or {@code null} to keep vanilla behaviour. */
	public static Biome.Precipitation forced(Level level, BlockPos pos) {
		Biome.Precipitation forced = WeatherOverride.precipitation();
		if (forced == null || !level.canHaveWeather()) return null;
		// Vanilla draws nothing over unloaded chunks; keep that.
		if (!level.getChunkSource().hasChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()))) {
			return null;
		}
		return forced;
	}
}
