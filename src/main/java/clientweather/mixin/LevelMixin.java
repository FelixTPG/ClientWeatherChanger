package clientweather.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;

import clientweather.WeatherOverride;

/**
 * Targets {@link Level} rather than {@link ClientLevel} because ClientLevel does not override these
 * methods. The instanceof check keeps the integrated server (ServerLevel) untouched in singleplayer.
 */
@Mixin(Level.class)
public abstract class LevelMixin {
	@Shadow
	public abstract boolean canHaveWeather();

	@Inject(method = "getRainLevel", at = @At("RETURN"), cancellable = true)
	private void clientweather$rainLevel(float partialTick, CallbackInfoReturnable<Float> cir) {
		if ((Object) this instanceof ClientLevel && WeatherOverride.active() && this.canHaveWeather()) {
			cir.setReturnValue(WeatherOverride.rain(cir.getReturnValueF()));
		}
	}

	@Inject(method = "getThunderLevel", at = @At("RETURN"), cancellable = true)
	private void clientweather$thunderLevel(float partialTick, CallbackInfoReturnable<Float> cir) {
		if ((Object) this instanceof ClientLevel && WeatherOverride.active() && this.canHaveWeather()) {
			cir.setReturnValue(WeatherOverride.thunder(cir.getReturnValueF()));
		}
	}
}
