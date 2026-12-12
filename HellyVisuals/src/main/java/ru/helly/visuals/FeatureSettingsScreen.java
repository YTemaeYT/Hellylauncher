package ru.helly.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Per-feature context settings, opened with right-click in the Interface list. */
public final class FeatureSettingsScreen extends Screen {
    private final Screen parent;
    private final int feature;
    private static final String[] NAMES = {"HUD PANEL","COORDINATES","COMPASS","ARMOR HUD","SATURATION","PING HUD","BIOME HUD","KEYSTROKES","WORLD CLOCK","SPEEDOMETER","DAY COUNTER","HUD DESIGNER","CUSTOM HAND","POTION HUD","HELD ITEM HUD","TARGET HUD"};

    public FeatureSettingsScreen(Screen parent, int feature) {
        super(Text.literal("Feature settings"));
        this.parent = parent;
        this.feature = feature;
    }

    private boolean enabled() {
        return switch (feature) {
            case 0 -> HellyVisualsClient.hudEnabled;
            case 1 -> HellyVisualsClient.coordinatesEnabled;
            case 2 -> HellyVisualsClient.compassEnabled;
            case 3 -> HellyVisualsClient.armorHudEnabled;
            case 4 -> HellyVisualsClient.saturationEnabled;
            case 5 -> HellyVisualsClient.pingHudEnabled;
            case 6 -> HellyVisualsClient.biomeHudEnabled;
            case 7 -> HellyVisualsClient.keystrokesEnabled;
            case 8 -> HellyVisualsClient.worldClockEnabled;
            case 9 -> HellyVisualsClient.speedometerEnabled;
            case 10 -> HellyVisualsClient.dayCounterEnabled;
            case 12 -> HellyVisualsClient.customHandEnabled;
            case 13 -> HellyVisualsClient.potionHudEnabled;
            case 14 -> HellyVisualsClient.heldItemHudEnabled;
            case 15 -> HellyVisualsClient.targetHudEnabled;
            default -> true;
        };
    }

    private void toggle() {
        switch (feature) {
            case 0 -> HellyVisualsClient.hudEnabled = !HellyVisualsClient.hudEnabled;
            case 1 -> HellyVisualsClient.coordinatesEnabled = !HellyVisualsClient.coordinatesEnabled;
            case 2 -> HellyVisualsClient.compassEnabled = !HellyVisualsClient.compassEnabled;
            case 3 -> HellyVisualsClient.armorHudEnabled = !HellyVisualsClient.armorHudEnabled;
            case 4 -> HellyVisualsClient.saturationEnabled = !HellyVisualsClient.saturationEnabled;
            case 5 -> HellyVisualsClient.pingHudEnabled = !HellyVisualsClient.pingHudEnabled;
            case 6 -> HellyVisualsClient.biomeHudEnabled = !HellyVisualsClient.biomeHudEnabled;
            case 7 -> HellyVisualsClient.keystrokesEnabled = !HellyVisualsClient.keystrokesEnabled;
            case 8 -> HellyVisualsClient.worldClockEnabled = !HellyVisualsClient.worldClockEnabled;
            case 9 -> HellyVisualsClient.speedometerEnabled = !HellyVisualsClient.speedometerEnabled;
            case 10 -> HellyVisualsClient.dayCounterEnabled = !HellyVisualsClient.dayCounterEnabled;
            case 12 -> HellyVisualsClient.customHandEnabled = !HellyVisualsClient.customHandEnabled;
            case 13 -> HellyVisualsClient.potionHudEnabled = !HellyVisualsClient.potionHudEnabled;
            case 14 -> HellyVisualsClient.heldItemHudEnabled = !HellyVisualsClient.heldItemHudEnabled;
            case 15 -> HellyVisualsClient.targetHudEnabled = !HellyVisualsClient.targetHudEnabled;
        }
        HellyVisualsClient.saveConfig();
    }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        renderBackground(c, mx, my, delta);
        int a = HellyVisualsClient.THEMES[Math.floorMod(HellyVisualsClient.theme, HellyVisualsClient.THEMES.length)];
        c.fill(12, 12, width - 12, height - 12, 0xF20B0D14);
        c.fill(12, 12, width - 12, 15, a);
        c.drawTextWithShadow(textRenderer, "FEATURE SETTINGS  /  " + NAMES[feature], 24, 28, a);
        c.drawTextWithShadow(textRenderer, "RIGHT-CLICK CONTEXT CONFIGURATION", 24, 45, 0xFF8993A8);
        box(c, 24, 66, width - 24, 101, enabled() ? "ENABLED" : "DISABLED", enabled() ? 0xFF285C50 : 0xFF343B49);
        c.drawTextWithShadow(textRenderer, "HUD SCALE  " + Math.round(HellyVisualsClient.hudScale * 100) + "%", 24, 119, 0xFFF0F3FA);
        box(c, width - 112, 108, width - 70, 136, "-", 0xFF252D40);
        box(c, width - 62, 108, width - 24, 136, "+", 0xFF252D40);
        c.drawTextWithShadow(textRenderer, "HUD POSITION  X " + HellyVisualsClient.hudX + "  Y " + HellyVisualsClient.hudY, 24, 158, 0xFFF0F3FA);
        box(c, 24, 172, 70, 200, "X-", 0xFF252D40);
        box(c, 76, 172, 122, 200, "X+", 0xFF252D40);
        box(c, 128, 172, 174, 200, "Y-", 0xFF252D40);
        box(c, 180, 172, 226, 200, "Y+", 0xFF252D40);
        box(c, 24, height - 48, 112, height - 20, "RESET", 0xFF252D40);
        box(c, width - 112, height - 48, width - 24, height - 20, "BACK", a);
        c.drawTextWithShadow(textRenderer, "Settings are saved automatically", 24, height - 65, 0xFF8993A8);
        super.render(c, mx, my, delta);
    }

    private void box(DrawContext c, int x1, int y1, int x2, int y2, String label, int color) {
        c.fill(x1, y1, x2, y2, color);
        c.drawTextWithShadow(textRenderer, label, x1 + (x2-x1-textRenderer.getWidth(label))/2, y1 + (y2-y1-8)/2, 0xFFFFFFFF);
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return super.mouseClicked(mx, my, button);
        if (my >= 66 && my <= 101) { toggle(); return true; }
        if (my >= 108 && my <= 136) {
            if (mx >= width - 112 && mx <= width - 70) HellyVisualsClient.hudScale = Math.max(0.65f, HellyVisualsClient.hudScale - 0.05f);
            else if (mx >= width - 62 && mx <= width - 24) HellyVisualsClient.hudScale = Math.min(1.6f, HellyVisualsClient.hudScale + 0.05f);
            HellyVisualsClient.saveConfig(); return true;
        }
        if (my >= 172 && my <= 200) {
            if (mx >= 24 && mx <= 70) HellyVisualsClient.hudX = Math.max(0, HellyVisualsClient.hudX - 5);
            else if (mx >= 76 && mx <= 122) HellyVisualsClient.hudX = Math.min(width - 160, HellyVisualsClient.hudX + 5);
            else if (mx >= 128 && mx <= 174) HellyVisualsClient.hudY = Math.max(0, HellyVisualsClient.hudY - 5);
            else if (mx >= 180 && mx <= 226) HellyVisualsClient.hudY = Math.min(height - 70, HellyVisualsClient.hudY + 5);
            HellyVisualsClient.saveConfig(); return true;
        }
        if (my >= height - 48 && my <= height - 20) {
            if (mx >= 24 && mx <= 112) {
                HellyVisualsClient.hudX = 10; HellyVisualsClient.hudY = 10; HellyVisualsClient.hudScale = 1.0f;
                HellyVisualsClient.saveConfig(); return true;
            }
            if (mx >= width - 112 && mx <= width - 24) { client.setScreen(parent); return true; }
        }
        return true;
    }

    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_ESCAPE) { client.setScreen(parent); return true; }
        return super.keyPressed(key, scan, mods);
    }
    @Override public boolean shouldPause() { return false; }
}
