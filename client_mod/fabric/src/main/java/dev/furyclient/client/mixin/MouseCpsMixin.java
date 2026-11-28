package dev.furyclient.client.mixin;

import dev.furyclient.client.CpsCounter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public abstract class MouseCpsMixin {
    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void furyclient$recordPress(long window, int button, int action, int modifiers, CallbackInfo callbackInfo) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (action == GLFW.GLFW_PRESS && client.player != null && client.currentScreen == null) {
            CpsCounter.recordPress(button);
        }
    }
}
