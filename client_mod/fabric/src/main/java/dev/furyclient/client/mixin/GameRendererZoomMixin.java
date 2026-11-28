package dev.furyclient.client.mixin;

import dev.furyclient.client.FuryClientConfig;
import dev.furyclient.client.FuryClientMod;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererZoomMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void furyclient$adjustFov(Camera camera, float tickDelta, boolean changingFov,
                                      CallbackInfoReturnable<Double> callbackInfo) {
        if (FuryClientMod.isZoomActive()) {
            callbackInfo.setReturnValue(callbackInfo.getReturnValue() * FuryClientConfig.get().zoomFactor);
        }
    }
}
