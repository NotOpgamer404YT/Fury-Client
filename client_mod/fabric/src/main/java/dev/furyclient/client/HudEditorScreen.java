package dev.furyclient.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Mouse-draggable editor for the normalized positions of HUD widgets. */
public final class HudEditorScreen extends Screen {
    private final Screen parent;
    private HudWidget draggingWidget;
    private int dragOffsetX;
    private int dragOffsetY;

    public HudEditorScreen(Screen parent) {
        super(Text.translatable("gui.furyclient.editor_title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.furyclient.reset_hud"), button -> {
            FuryClientConfig config = FuryClientConfig.get();
            config.resetHudPositions();
            config.save();
        }).dimensions(width / 2 - 104, height - 25, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.furyclient.done"), button -> client.setScreen(parent))
                .dimensions(width / 2 + 4, height - 25, 100, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xB0060D15);
        context.drawCenteredTextWithShadow(client.textRenderer, getTitle(), width / 2, 8, 0xFFF5F8FF);
        context.drawCenteredTextWithShadow(client.textRenderer,
                Text.translatable("gui.furyclient.editor_hint"), width / 2, 21, 0xFFA3B0C3);

        for (FuryHud.WidgetBounds bounds : FuryHud.editorLayout(client)) {
            FuryHud.renderEditorWidget(context, client, bounds);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        if (button != 0) return false;

        for (FuryHud.WidgetBounds bounds : FuryHud.editorLayout(client)) {
            if (mouseX >= bounds.x && mouseX < bounds.x + bounds.width
                    && mouseY >= bounds.y && mouseY < bounds.y + bounds.height) {
                draggingWidget = bounds.widget;
                dragOffsetX = (int) mouseX - bounds.x;
                dragOffsetY = (int) mouseY - bounds.y;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingWidget == null || button != 0) return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);

        FuryClientConfig config = FuryClientConfig.get();
        FuryHud.WidgetBounds bounds = findBounds(draggingWidget);
        if (bounds == null) return true;

        int maxX = Math.max(1, client.getWindow().getScaledWidth() - bounds.width);
        int maxY = Math.max(1, client.getWindow().getScaledHeight() - bounds.height);
        int x = Math.max(0, Math.min(maxX, (int) mouseX - dragOffsetX));
        int y = Math.max(0, Math.min(maxY, (int) mouseY - dragOffsetY));
        config.setPosition(draggingWidget, (float) x / maxX, (float) y / maxY);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (draggingWidget != null && button == 0) {
            FuryClientConfig.get().save();
            draggingWidget = null;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private FuryHud.WidgetBounds findBounds(HudWidget widget) {
        for (FuryHud.WidgetBounds bounds : FuryHud.editorLayout(client)) {
            if (bounds.widget == widget) return bounds;
        }
        return null;
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
