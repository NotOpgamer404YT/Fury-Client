package dev.furyclient.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.lwjgl.glfw.GLFW;

public final class FuryClientMod implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("FuryClient");

    private static KeyBinding menuKey;
    private static KeyBinding zoomKey;
    private static KeyBinding sprintToggleKey;
    private static KeyBinding sneakToggleKey;
    private static boolean sprintToggleActive;
    private static boolean sneakToggleActive;

    @Override
    public void onInitializeClient() {
        FuryClientConfig.load();
        menuKey = registerKey("menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        zoomKey = registerKey("zoom", GLFW.GLFW_KEY_C);
        sprintToggleKey = registerKey("toggle_sprint", GLFW.GLFW_KEY_G);
        sneakToggleKey = registerKey("toggle_sneak", GLFW.GLFW_KEY_H);

        ClientTickEvents.END_CLIENT_TICK.register(FuryClientMod::onEndClientTick);
        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> FuryHud.render(drawContext));
        LOGGER.info("FuryClient Fabric client initialized for Minecraft 1.20.1");
    }

    private static KeyBinding registerKey(String id, int keyCode) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.furyclient." + id,
                InputUtil.Type.KEYSYM,
                keyCode,
                "category.furyclient"
        ));
    }

    private static void onEndClientTick(MinecraftClient client) {
        FuryClientConfig config = FuryClientConfig.get();
        boolean wasSprintToggleActive = sprintToggleActive;
        boolean wasSneakToggleActive = sneakToggleActive;

        if (menuKey.wasPressed() && client.player != null && client.world != null) {
            if (client.currentScreen instanceof FuryModMenuScreen) {
                client.setScreen(null);
            } else if (client.currentScreen == null) {
                client.setScreen(new FuryModMenuScreen());
            }
        }

        while (sprintToggleKey.wasPressed()) {
            if (client.currentScreen == null && config.toggleSprintEnabled) {
                sprintToggleActive = !sprintToggleActive;
            }
        }
        while (sneakToggleKey.wasPressed()) {
            if (client.currentScreen == null && config.toggleSneakEnabled) {
                sneakToggleActive = !sneakToggleActive;
            }
        }
        if (!config.toggleSprintEnabled) sprintToggleActive = false;
        if (!config.toggleSneakEnabled) sneakToggleActive = false;

        if (client.player == null || client.world == null) {
            sprintToggleActive = false;
            sneakToggleActive = false;
        } else {
            if (config.toggleSprintEnabled && client.currentScreen == null && sprintToggleActive) {
                client.player.setSprinting(true);
            } else if (wasSprintToggleActive) {
                client.player.setSprinting(client.options.sprintKey.isPressed());
            }

            if (config.toggleSneakEnabled && client.currentScreen == null && sneakToggleActive) {
                client.player.setSneaking(true);
            } else if (wasSneakToggleActive) {
                client.player.setSneaking(client.options.sneakKey.isPressed());
            }
        }

        FuryHud.onClientTick(client);
    }

    public static boolean isZoomActive() {
        MinecraftClient client = MinecraftClient.getInstance();
        return zoomKey != null
                && FuryClientConfig.get().zoomEnabled
                && client.player != null
                && client.currentScreen == null
                && zoomKey.isPressed();
    }

}
