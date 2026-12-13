package clientweather.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;

import clientweather.PrecipitationHelper;

/**
 * Minecraft 26.2+: rendering, splash particles and rain sounds all ask ClientLevel for the
 * precipitation type. The method does not exist in 26.1, hence {@code require = 0}.
 */
@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
	@Inject(method = "getPrecipitationAt", at = @At("HEAD"), cancellable = true, require = 0)
	private void clientweather$precipitation(BlockPos pos, CallbackInfoReturnable<Biome.Precipitation> cir) {
		Biome.Precipitation forced = PrecipitationHelper.forced((ClientLevel) (Object) this, pos);
		if (forced != null) cir.setReturnValue(forced);
	}
}
