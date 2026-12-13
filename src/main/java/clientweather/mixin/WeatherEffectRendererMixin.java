package clientweather.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

import clientweather.PrecipitationHelper;

/**
 * Minecraft 26.1 only: the renderer still has its own private getPrecipitationAt, which was moved
 * to ClientLevel in 26.2 (see {@link ClientLevelMixin}). Hence {@code require = 0}.
 */
@Mixin(WeatherEffectRenderer.class)
public abstract class WeatherEffectRendererMixin {
	@Inject(
			method = "getPrecipitationAt(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/biome/Biome$Precipitation;",
			at = @At("HEAD"),
			cancellable = true,
			require = 0)
	private void clientweather$precipitation(Level level, BlockPos pos, CallbackInfoReturnable<Biome.Precipitation> cir) {
		Biome.Precipitation forced = PrecipitationHelper.forced(level, pos);
		if (forced != null) cir.setReturnValue(forced);
	}
}
