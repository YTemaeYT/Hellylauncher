package ru.helly.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class HellyVisualsScreen extends Screen {
    private int panelX, panelY;
    public HellyVisualsScreen() { super(Text.literal("HellyVisuals")); }
    @Override protected void init() {
        panelX = (width - 260) / 2; panelY = (height - 190) / 2;
        int x = panelX + 18, y = panelY + 52;
        addDrawableChild(ButtonWidget.builder(Text.literal("HUD: " + (HellyVisualsClient.hudEnabled ? "ON" : "OFF")), b -> {
            HellyVisualsClient.hudEnabled = !HellyVisualsClient.hudEnabled;
            b.setMessage(Text.literal("HUD: " + (HellyVisualsClient.hudEnabled ? "ON" : "OFF")));
        }).dimensions(x, y, 224, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Accent: Purple"), b -> {
            HellyVisualsClient.accent = HellyVisualsClient.accent == 0xFF9B5CFF ? 0xFF55D6FF : 0xFF9B5CFF;
            b.setMessage(Text.literal(HellyVisualsClient.accent == 0xFF9B5CFF ? "Accent: Purple" : "Accent: Ice"));
        }).dimensions(x, y + 28, 224, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> close()).dimensions(x, y + 66, 224, 20).build());
    }
    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.fill(panelX, panelY, panelX + 260, panelY + 190, 0xEE15121F);
        context.fill(panelX, panelY, panelX + 260, panelY + 3, HellyVisualsClient.accent);
        context.drawTextWithShadow(textRenderer, "HELLYVISUALS", panelX + 18, panelY + 17, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "Client visuals • Right Shift", panelX + 18, panelY + 34, 0xFFB7AFC5);
        super.render(context, mouseX, mouseY, delta);
    }
    @Override public boolean shouldPause() { return false; }
}
