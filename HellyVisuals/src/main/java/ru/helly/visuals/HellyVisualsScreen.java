package ru.helly.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class HellyVisualsScreen extends Screen {
    private int panelX, panelY;
    private static int page = 0;

    public HellyVisualsScreen() { super(Text.literal("HellyVisuals Reality Engine")); }

    @Override protected void init() {
        panelX = (width - 360) / 2;
        panelY = (height - 238) / 2;
        int left = panelX + 16;
        int top = panelY + 58;

        addDrawableChild(ButtonWidget.builder(Text.literal(page == 0 ? "● OVERLAY" : "OVERLAY"),
                b -> { page = 0; clearAndInit(); }).dimensions(left, top, 102, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(page == 1 ? "● STYLE" : "STYLE"),
                b -> { page = 1; clearAndInit(); }).dimensions(left + 108, top, 102, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(page == 2 ? "● ABOUT" : "ABOUT"),
                b -> { page = 2; clearAndInit(); }).dimensions(left + 216, top, 102, 20).build());

        if (page == 0) {
            addDrawableChild(ButtonWidget.builder(Text.literal(toggle("HUD", HellyVisualsClient.hudEnabled)),
                    b -> { HellyVisualsClient.hudEnabled = !HellyVisualsClient.hudEnabled; b.setMessage(Text.literal(toggle("HUD", HellyVisualsClient.hudEnabled))); })
                    .dimensions(left, top + 34, 318, 22).build());
            addDrawableChild(ButtonWidget.builder(Text.literal(toggle("Coordinates", HellyVisualsClient.coordinatesEnabled)),
                    b -> { HellyVisualsClient.coordinatesEnabled = !HellyVisualsClient.coordinatesEnabled; b.setMessage(Text.literal(toggle("Coordinates", HellyVisualsClient.coordinatesEnabled))); })
                    .dimensions(left, top + 62, 318, 22).build());
            addDrawableChild(ButtonWidget.builder(Text.literal(toggle("Compass", HellyVisualsClient.compassEnabled)),
                    b -> { HellyVisualsClient.compassEnabled = !HellyVisualsClient.compassEnabled; b.setMessage(Text.literal(toggle("Compass", HellyVisualsClient.compassEnabled))); })
                    .dimensions(left, top + 90, 318, 22).build());
        } else if (page == 1) {
            addDrawableChild(ButtonWidget.builder(Text.literal("THEME  /  " + themeName()),
                    b -> { HellyVisualsClient.theme = (HellyVisualsClient.theme + 1) % HellyVisualsClient.THEMES.length; b.setMessage(Text.literal("THEME  /  " + themeName())); })
                    .dimensions(left, top + 34, 318, 24).build());
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("DONE"), b -> close())
                .dimensions(left, panelY + 202, 318, 20).build());
    }

    private static String toggle(String name, boolean enabled) {
        return name + "   /   " + (enabled ? "ON" : "OFF");
    }

    private static String themeName() {
        return new String[]{"VIOLET", "ICE", "AMBER", "MINT"}[Math.floorMod(HellyVisualsClient.theme, 4)];
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int accent = HellyVisualsClient.THEMES[Math.floorMod(HellyVisualsClient.theme, 4)];
        context.fill(panelX, panelY, panelX + 360, panelY + 238, 0xF20C0B13);
        context.fill(panelX, panelY, panelX + 360, panelY + 3, accent);
        context.fill(panelX + 1, panelY + 1, panelX + 359, panelY + 42, 0xFF171522);
        context.drawTextWithShadow(textRenderer, "H E L L Y  /  V I S U A L S", panelX + 16, panelY + 13, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "REALITY ENGINE     •     CLIENT VISUALS", panelX + 16, panelY + 29, 0xFFAAA4B8);
        if (page == 0) {
            context.drawTextWithShadow(textRenderer, "OVERLAY MODULES", panelX + 16, panelY + 91, accent);
            context.drawTextWithShadow(textRenderer, "A clean live information panel for your world.", panelX + 16, panelY + 178, 0xFFAAA4B8);
        } else if (page == 1) {
            context.drawTextWithShadow(textRenderer, "PERSONALIZATION", panelX + 16, panelY + 91, accent);
            context.drawTextWithShadow(textRenderer, "Choose the accent that defines your client.", panelX + 16, panelY + 150, 0xFFAAA4B8);
        } else {
            context.drawTextWithShadow(textRenderer, "BUILT FOR YOUR WORLD", panelX + 16, panelY + 91, accent);
            context.drawTextWithShadow(textRenderer, "HellyVisuals  •  Fabric 1.21.4  •  Java 21", panelX + 16, panelY + 118, 0xFFE7E3EF);
            context.drawTextWithShadow(textRenderer, "Right Shift  /  Open interface", panelX + 16, panelY + 138, 0xFFAAA4B8);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override public boolean shouldPause() { return false; }
}
