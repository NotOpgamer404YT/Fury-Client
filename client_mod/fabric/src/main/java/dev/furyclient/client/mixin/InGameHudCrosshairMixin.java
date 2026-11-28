package dev.furyclient.client.mixin;

import dev.furyclient.client.FuryClientConfig;
import dev.furyclient.client.FuryHud;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudCrosshairMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void furyclient$replaceCrosshair(DrawContext drawContext, CallbackInfo callbackInfo) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (FuryClientConfig.get().customCrosshairEnabled
                && client.player != null
                && client.world != null
                && client.currentScreen == null
                && client.options.getPerspective().isFirstPerson()) {
            callbackInfo.cancel();
            FuryHud.renderCustomCrosshair(drawContext, client);
        }
    }
}
