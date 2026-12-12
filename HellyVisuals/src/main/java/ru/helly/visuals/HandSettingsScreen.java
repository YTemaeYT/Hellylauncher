package ru.helly.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Touch-friendly first-person item transform editor. */
public final class HandSettingsScreen extends Screen {
    private final Screen parent;

    public HandSettingsScreen(Screen parent) {
        super(Text.literal("Custom Hand"));
        this.parent = parent;
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        renderBackground(c, mouseX, mouseY, delta);
        c.fill(10, 10, width - 10, height - 10, 0xF20B0D14);
        int accent = HellyVisualsClient.THEMES[Math.floorMod(HellyVisualsClient.theme, HellyVisualsClient.THEMES.length)];
        c.fill(10, 10, width - 10, 13, accent);
        c.drawTextWithShadow(textRenderer, "CUSTOM HAND", 22, 24, accent);
        c.drawTextWithShadow(textRenderer, "FIRST-PERSON ITEM POSITION / SCALE / ROTATION", 22, 40, 0xFF8993A8);
        button(c, 22, 58, width - 22, 86, HellyVisualsClient.customHandEnabled ? "CUSTOM HAND: ON" : "CUSTOM HAND: OFF", HellyVisualsClient.customHandEnabled ? accent : 0xFF343B49);
        drawSetting(c, 0, "OFFSET X", HellyVisualsClient.handOffsetX, -1.0f, 1.0f);
        drawSetting(c, 1, "OFFSET Y", HellyVisualsClient.handOffsetY, -1.0f, 1.0f);
        drawSetting(c, 2, "OFFSET Z", HellyVisualsClient.handOffsetZ, -1.0f, 1.0f);
        drawSetting(c, 3, "SCALE", HellyVisualsClient.handScale, 0.5f, 1.5f);
        drawSetting(c, 4, "ROTATION", HellyVisualsClient.handRotation, -180.0f, 180.0f);
        int by = height - 42;
        button(c, 22, by, 112, by + 28, "RESET", 0xFF252D40);
        button(c, width - 112, by, width - 22, by + 28, "BACK", accent);
        c.drawTextWithShadow(textRenderer, "Changes save automatically", 22, height - 57, 0xFF8993A8);
        super.render(c, mouseX, mouseY, delta);
    }

    private void drawSetting(DrawContext c, int index, String label, float value, float min, float max) {
        int top = 96 + index * 39;
        c.fill(22, top, width - 22, top + 32, 0xFF131722);
        c.drawTextWithShadow(textRenderer, label + "  " + String.format("%.2f", value), 30, top + 11, 0xFFF0F3FA);
        button(c, width - 112, top + 4, width - 78, top + 28, "-", 0xFF303849);
        button(c, width - 66, top + 4, width - 32, top + 28, "+", 0xFF303849);
    }

    private void button(DrawContext c, int x1, int y1, int x2, int y2, String label, int color) {
        c.fill(x1, y1, x2, y2, color);
        int tx = x1 + (x2 - x1 - textRenderer.getWidth(label)) / 2;
        c.drawTextWithShadow(textRenderer, label, tx, y1 + (y2 - y1 - 8) / 2, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return super.mouseClicked(mx, my, button);
        if (my >= 58 && my <= 86) {
            HellyVisualsClient.customHandEnabled = !HellyVisualsClient.customHandEnabled;
            HellyVisualsClient.saveConfig();
            return true;
        }
        int by = height - 42;
        if (my >= by && my <= by + 28 && mx >= 22 && mx <= 112) {
            HellyVisualsClient.handOffsetX = 0;
            HellyVisualsClient.handOffsetY = 0;
            HellyVisualsClient.handOffsetZ = 0;
            HellyVisualsClient.handScale = 1;
            HellyVisualsClient.handRotation = 0;
            HellyVisualsClient.saveConfig();
            return true;
        }
        if (my >= by && my <= by + 28 && mx >= width - 112 && mx <= width - 22) {
            client.setScreen(parent);
            return true;
        }
        for (int i = 0; i < 5; i++) {
            int top = 96 + i * 39;
            if (my < top || my > top + 32) continue;
            float step = i == 4 ? 5.0f : (i == 3 ? 0.05f : 0.05f);
            float min = i == 3 ? 0.5f : (i == 4 ? -180.0f : -1.0f);
            float max = i == 3 ? 1.5f : (i == 4 ? 180.0f : 1.0f);
            boolean decrease = mx >= width - 112 && mx <= width - 78;
            boolean increase = mx >= width - 66 && mx <= width - 32;
            if (!decrease && !increase) return true;
            float delta = decrease ? -step : step;
            switch (i) {
                case 0 -> HellyVisualsClient.handOffsetX = clamp(HellyVisualsClient.handOffsetX + delta, min, max);
                case 1 -> HellyVisualsClient.handOffsetY = clamp(HellyVisualsClient.handOffsetY + delta, min, max);
                case 2 -> HellyVisualsClient.handOffsetZ = clamp(HellyVisualsClient.handOffsetZ + delta, min, max);
                case 3 -> HellyVisualsClient.handScale = clamp(HellyVisualsClient.handScale + delta, min, max);
                case 4 -> HellyVisualsClient.handRotation = clamp(HellyVisualsClient.handRotation + delta, min, max);
            }
            HellyVisualsClient.saveConfig();
            return true;
        }
        return true;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            client.setScreen(parent);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override public boolean shouldPause() { return false; }
}
