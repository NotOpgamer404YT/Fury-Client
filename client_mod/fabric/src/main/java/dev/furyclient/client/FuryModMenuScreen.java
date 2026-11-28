package dev.furyclient.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** In-game module screen; all changes affect client presentation or vanilla input state only. */
public final class FuryModMenuScreen extends Screen {
    private static final int GRID_COLUMNS = 3;

    public FuryModMenuScreen() {
        super(Text.translatable("gui.furyclient.title"));
    }

    @Override
    protected void init() {
        FuryClientConfig config = FuryClientConfig.get();
        int gridWidth = Math.max(120, Math.min(width - 20, 390));
        int columnGap = 4;
        int buttonWidth = (gridWidth - columnGap * (GRID_COLUMNS - 1)) / GRID_COLUMNS;
        int left = (width - gridWidth) / 2;
        int rowHeight = Math.max(12, Math.min(20, (height - 130) / 3));
        int gridTop = 36;

        addHudToggle(config, HudWidget.FPS, 0, left, gridTop, buttonWidth, rowHeight);
        addHudToggle(config, HudWidget.CPS, 1, left, gridTop, buttonWidth, rowHeight);
        addHudToggle(config, HudWidget.KEYSTROKES, 2, left, gridTop, buttonWidth, rowHeight);
        addHudToggle(config, HudWidget.COORDINATES, 3, left, gridTop, buttonWidth, rowHeight);
        addHudToggle(config, HudWidget.ARMOR, 4, left, gridTop, buttonWidth, rowHeight);
        addModuleToggle("gui.furyclient.module.sprint", () -> config.toggleSprintEnabled,
                value -> config.toggleSprintEnabled = value, 5, left, gridTop, buttonWidth, rowHeight);
        addModuleToggle("gui.furyclient.module.sneak", () -> config.toggleSneakEnabled,
                value -> config.toggleSneakEnabled = value, 6, left, gridTop, buttonWidth, rowHeight);
        addModuleToggle("gui.furyclient.module.zoom", () -> config.zoomEnabled,
                value -> config.zoomEnabled = value, 7, left, gridTop, buttonWidth, rowHeight);
        addModuleToggle("gui.furyclient.module.crosshair", () -> config.customCrosshairEnabled,
                value -> config.customCrosshairEnabled = value, 8, left, gridTop, buttonWidth, rowHeight);

        int footerWidth = (gridWidth - columnGap) / 2;
        int footerLeft = left;
        int footerHeight = 20;
        int footerY = height - 96;

        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.furyclient.hud_editor"), button ->
                        client.setScreen(new HudEditorScreen(this)))
                .dimensions(footerLeft, footerY, footerWidth, footerHeight).build());
        addScaleButton(config, footerLeft + footerWidth + columnGap, footerY, footerWidth, footerHeight);
        addCrosshairColorButton(config, footerLeft, footerY + 24, footerWidth, footerHeight);
        addZoomFactorButton(config, footerLeft + footerWidth + columnGap, footerY + 24, footerWidth, footerHeight);
        addCrosshairScaleButton(config, left, footerY + 48, gridWidth, footerHeight);
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.furyclient.done"), button -> client.setScreen(null))
                .dimensions(width / 2 - 50, height - 24, 100, footerHeight).build());
    }

    private void addHudToggle(FuryClientConfig config, HudWidget widget, int index,
                              int left, int top, int buttonWidth, int buttonHeight) {
        String key = "gui.furyclient.module." + widget.configKey();
        addModuleToggle(key,
                () -> config.isHudWidgetEnabled(widget),
                value -> config.setHudWidgetEnabled(widget, value),
                index, left, top, buttonWidth, buttonHeight);
    }

    private void addModuleToggle(String labelKey, BooleanSupplier enabled, Consumer<Boolean> setEnabled,
                                 int index, int left, int top, int buttonWidth, int buttonHeight) {
        int column = index % GRID_COLUMNS;
        int row = index / GRID_COLUMNS;
        int x = left + column * (buttonWidth + 4);
        int y = top + row * (buttonHeight + 3);
        ButtonWidget button = ButtonWidget.builder(toggleMessage(labelKey, enabled.getAsBoolean()), widget -> {
            boolean next = !enabled.getAsBoolean();
            setEnabled.accept(next);
            FuryClientConfig.get().save();
            widget.setMessage(toggleMessage(labelKey, next));
        }).dimensions(x, y, buttonWidth, buttonHeight).build();
        addDrawableChild(button);
    }

    private void addScaleButton(FuryClientConfig config, int x, int y, int buttonWidth, int buttonHeight) {
        int[] values = {80, 100, 120, 140, 160};
        ButtonWidget button = ButtonWidget.builder(scaleMessage(config.hudScalePercent), widget -> {
            config.hudScalePercent = nextValue(values, config.hudScalePercent);
            config.save();
            widget.setMessage(scaleMessage(config.hudScalePercent));
        }).dimensions(x, y, buttonWidth, buttonHeight).build();
        addDrawableChild(button);
    }

    private void addCrosshairColorButton(FuryClientConfig config, int x, int y, int buttonWidth, int buttonHeight) {
        ButtonWidget button = ButtonWidget.builder(crosshairMessage(config), widget -> {
            int paletteSize = FuryClientConfig.crosshairPalette().length;
            config.crosshairColorIndex = (config.crosshairColorIndex + 1) % paletteSize;
            config.save();
            widget.setMessage(crosshairMessage(config));
        }).dimensions(x, y, buttonWidth, buttonHeight).build();
        addDrawableChild(button);
    }

    private void addZoomFactorButton(FuryClientConfig config, int x, int y, int buttonWidth, int buttonHeight) {
        float[] values = {0.25f, 0.35f, 0.50f, 0.60f};
        ButtonWidget button = ButtonWidget.builder(zoomMessage(config.zoomFactor), widget -> {
            int next = 0;
            for (int i = 0; i < values.length; i++) {
                if (Math.abs(values[i] - config.zoomFactor) < 0.01f) {
                    next = (i + 1) % values.length;
                    break;
                }
            }
            config.zoomFactor = values[next];
            config.save();
            widget.setMessage(zoomMessage(config.zoomFactor));
        }).dimensions(x, y, buttonWidth, buttonHeight).build();
        addDrawableChild(button);
    }

    private void addCrosshairScaleButton(FuryClientConfig config, int x, int y, int buttonWidth, int buttonHeight) {
        int[] values = {70, 85, 100, 115, 130, 150};
        ButtonWidget button = ButtonWidget.builder(crosshairScaleMessage(config.crosshairScalePercent), widget -> {
            config.crosshairScalePercent = nextValue(values, config.crosshairScalePercent);
            config.save();
            widget.setMessage(crosshairScaleMessage(config.crosshairScalePercent));
        }).dimensions(x, y, buttonWidth, buttonHeight).build();
        addDrawableChild(button);
    }

    private static Text toggleMessage(String labelKey, boolean enabled) {
        return Text.translatable("gui.furyclient.toggle",
                Text.translatable(labelKey),
                Text.translatable(enabled ? "gui.furyclient.state.on" : "gui.furyclient.state.off"));
    }

    private static Text scaleMessage(int value) {
        return Text.translatable("gui.furyclient.hud_scale", value);
    }

    private static Text crosshairMessage(FuryClientConfig config) {
        return Text.translatable("gui.furyclient.crosshair_color",
                String.format("#%06X", config.crosshairColor() & 0xFFFFFF));
    }

    private static Text crosshairScaleMessage(int value) {
        return Text.translatable("gui.furyclient.crosshair_size", value);
    }

    private static Text zoomMessage(float factor) {
        return Text.translatable("gui.furyclient.zoom_strength", Math.round((1.0f - factor) * 100));
    }

    private static int nextValue(int[] values, int current) {
        for (int i = 0; i < values.length; i++) {
            if (values[i] == current) return values[(i + 1) % values.length];
        }
        return values[0];
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xB0060D15);
        int panelWidth = Math.min(width - 8, 420);
        int panelLeft = (width - panelWidth) / 2;
        context.fill(panelLeft, 2, panelLeft + panelWidth, height - 2, 0xE8111A27);
        context.drawCenteredTextWithShadow(client.textRenderer, getTitle(), width / 2, 8, 0xFFF5F8FF);
        context.drawCenteredTextWithShadow(client.textRenderer,
                Text.translatable("gui.furyclient.bindings"), width / 2, 22, 0xFFA3B0C3);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
