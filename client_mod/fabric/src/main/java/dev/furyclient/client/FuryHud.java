package dev.furyclient.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Renders lightweight, client-only HUD widgets through Fabric's HUD callback. */
public final class FuryHud {
    private static final int PANEL_COLOR = 0xA5101824;
    private static final int PANEL_BORDER = 0xD92A3A50;
    private static final int ACCENT_COLOR = 0xFF37E1CF;
    private static final int PRIMARY_TEXT = 0xFFF5F8FF;
    private static final int MUTED_TEXT = 0xFFA3B0C3;

    private static String coordinatesText = "XYZ 0 64 0  NORTH";
    private static String armorText = "ARMOR 0";
    private static BlockPos lastBlockPos;
    private static String lastFacing = "";
    private static int lastArmor = -1;

    private FuryHud() { }

    public static void onClientTick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            lastBlockPos = null;
            lastFacing = "";
            lastArmor = -1;
            return;
        }

        BlockPos blockPos = client.player.getBlockPos();
        String facing = client.player.getHorizontalFacing().asString();
        if (!blockPos.equals(lastBlockPos) || !facing.equals(lastFacing)) {
            coordinatesText = String.format(Locale.ROOT, "XYZ %d %d %d  %s",
                    blockPos.getX(), blockPos.getY(), blockPos.getZ(), facing.toUpperCase(Locale.ROOT));
            lastBlockPos = blockPos.toImmutable();
            lastFacing = facing;
        }

        int armor = client.player.getArmor();
        if (armor != lastArmor) {
            armorText = String.format(Locale.ROOT, "ARMOR %d", armor);
            lastArmor = armor;
        }
    }

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null) return;

        for (WidgetBounds bounds : layout(client, false)) {
            drawWidget(context, client, bounds, false);
        }
    }

    public static List<WidgetBounds> editorLayout(MinecraftClient client) {
        return layout(client, true);
    }

    public static void renderEditorWidget(DrawContext context, MinecraftClient client, WidgetBounds bounds) {
        drawWidget(context, client, bounds, true);
    }

    private static List<WidgetBounds> layout(MinecraftClient client, boolean includeDisabled) {
        FuryClientConfig config = FuryClientConfig.get();
        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();
        float scale = config.hudScalePercent / 100f;
        List<WidgetBounds> result = new ArrayList<>(HudWidget.values().length);

        for (HudWidget widget : HudWidget.values()) {
            boolean enabled = config.isHudWidgetEnabled(widget);
            if (!enabled && !includeDisabled) continue;

            String text = widgetText(widget, client);
            int width;
            int height;
            if (widget == HudWidget.KEYSTROKES) {
                width = Math.round(96 * scale);
                height = Math.round(58 * scale);
            } else {
                width = client.textRenderer.getWidth(text) + Math.round(12 * scale);
                height = Math.round(19 * scale);
            }

            width = Math.min(Math.max(width, 42), Math.max(42, screenWidth));
            height = Math.min(Math.max(height, 16), Math.max(16, screenHeight));
            int maxX = Math.max(0, screenWidth - width);
            int maxY = Math.max(0, screenHeight - height);
            int x = Math.round(config.positionX(widget) * maxX);
            int y = Math.round(config.positionY(widget) * maxY);
            result.add(new WidgetBounds(widget, x, y, width, height, enabled, text));
        }
        return result;
    }

    private static String widgetText(HudWidget widget, MinecraftClient client) {
        switch (widget) {
            case FPS:
                return String.format(Locale.ROOT, "FPS %d", client.getCurrentFps());
            case CPS:
                return String.format(Locale.ROOT, "CPS %d / %d", CpsCounter.leftCps(), CpsCounter.rightCps());
            case COORDINATES:
                return coordinatesText;
            case ARMOR:
                return armorText;
            case KEYSTROKES:
                return Text.translatable("hud.furyclient.keystrokes").getString();
            default:
                return "";
        }
    }

    private static void drawWidget(DrawContext context, MinecraftClient client, WidgetBounds bounds, boolean editor) {
        float scale = FuryClientConfig.get().hudScalePercent / 100f;
        int x = bounds.x;
        int y = bounds.y;
        int right = x + bounds.width;
        int bottom = y + bounds.height;
        int fill = bounds.enabled ? PANEL_COLOR : 0x70202B3A;
        int accent = bounds.enabled ? ACCENT_COLOR : MUTED_TEXT;

        context.fill(x, y, right, bottom, fill);
        context.fill(x, y, right, y + 1, PANEL_BORDER);
        context.fill(x, bottom - 1, right, bottom, PANEL_BORDER);
        context.fill(x, y, x + 1, bottom, PANEL_BORDER);
        context.fill(right - 1, y, right, bottom, PANEL_BORDER);
        context.fill(x, y, x + Math.max(2, Math.round(2 * scale)), bottom, accent);

        if (bounds.widget == HudWidget.KEYSTROKES) {
            drawKeystrokes(context, client, x, y, scale);
            if (editor && !bounds.enabled) {
                context.drawTextWithShadow(client.textRenderer,
                        Text.translatable("hud.furyclient.disabled"), x + 3, bottom - 10, MUTED_TEXT);
            }
            return;
        }

        int textY = y + Math.max(2, (bounds.height - client.textRenderer.fontHeight) / 2);
        context.drawTextWithShadow(client.textRenderer, Text.literal(bounds.text), x + Math.round(6 * scale), textY,
                bounds.enabled ? PRIMARY_TEXT : MUTED_TEXT);
        if (editor && !bounds.enabled) {
            context.drawTextWithShadow(client.textRenderer,
                    Text.translatable("hud.furyclient.disabled"), right + 3, textY, MUTED_TEXT);
        }
    }

    private static void drawKeystrokes(DrawContext context, MinecraftClient client, int x, int y, float scale) {
        int keyWidth = Math.max(14, Math.round(22 * scale));
        int keyHeight = Math.max(12, Math.round(16 * scale));
        int gap = Math.max(2, Math.round(3 * scale));
        int center = x + Math.round(48 * scale);
        int top = y + Math.max(2, Math.round(3 * scale));

        drawKey(context, client, "W", client.options.forwardKey, center - keyWidth / 2, top, keyWidth, keyHeight, scale);
        int rowY = top + keyHeight + gap;
        drawKey(context, client, "A", client.options.leftKey, center - keyWidth - gap, rowY, keyWidth, keyHeight, scale);
        drawKey(context, client, "S", client.options.backKey, center, rowY, keyWidth, keyHeight, scale);
        drawKey(context, client, "D", client.options.rightKey, center + keyWidth + gap, rowY, keyWidth, keyHeight, scale);

        int spaceWidth = keyWidth * 3 + gap * 2;
        int spaceX = center - spaceWidth / 2;
        drawKey(context, client, "SPACE", client.options.jumpKey, spaceX,
                rowY + keyHeight + gap, spaceWidth, Math.max(10, keyHeight - 2), scale);
    }

    private static void drawKey(DrawContext context, MinecraftClient client, String label, KeyBinding key,
                                int x, int y, int width, int height, float scale) {
        boolean pressed = key.isPressed();
        context.fill(x, y, x + width, y + height, pressed ? 0xFF18B7A5 : 0xB0182435);
        context.fill(x, y, x + width, y + 1, pressed ? ACCENT_COLOR : PANEL_BORDER);
        int color = pressed ? 0xFF061513 : PRIMARY_TEXT;
        context.drawCenteredTextWithShadow(client.textRenderer, Text.literal(label),
                x + width / 2, y + Math.max(1, (height - client.textRenderer.fontHeight) / 2), color);
    }

    public static void renderCustomCrosshair(DrawContext context, MinecraftClient client) {
        FuryClientConfig config = FuryClientConfig.get();
        int centerX = client.getWindow().getScaledWidth() / 2;
        int centerY = client.getWindow().getScaledHeight() / 2;
        float scale = config.crosshairScalePercent / 100f;
        int length = Math.max(3, Math.round(7 * scale));
        int gap = Math.max(2, Math.round(3 * scale));
        int thickness = Math.max(1, Math.round(2 * scale));
        int color = config.crosshairColor();
        int half = thickness / 2;

        context.fill(centerX - length, centerY - half, centerX - gap, centerY + half + 1, color);
        context.fill(centerX + gap, centerY - half, centerX + length, centerY + half + 1, color);
        context.fill(centerX - half, centerY - length, centerX + half + 1, centerY - gap, color);
        context.fill(centerX - half, centerY + gap, centerX + half + 1, centerY + length, color);
    }

    public static final class WidgetBounds {
        public final HudWidget widget;
        public final int x;
        public final int y;
        public final int width;
        public final int height;
        public final boolean enabled;
        public final String text;

        private WidgetBounds(HudWidget widget, int x, int y, int width, int height, boolean enabled, String text) {
            this.widget = widget;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.enabled = enabled;
            this.text = text;
        }
    }
}
