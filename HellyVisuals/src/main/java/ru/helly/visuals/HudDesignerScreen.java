package ru.helly.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Drag-and-drop editor for the primary HUD group. */
public final class HudDesignerScreen extends Screen {
    private boolean dragging;
    private int dragOffsetX;
    private int dragOffsetY;

    public HudDesignerScreen() {
        super(Text.literal("HellyVisuals HUD Designer"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int x = HellyVisualsClient.hudX;
        int y = HellyVisualsClient.hudY;
        int accent = HellyVisualsClient.THEMES[Math.floorMod(HellyVisualsClient.theme, HellyVisualsClient.THEMES.length)];

        context.fill(0, 0, width, height, 0x99070A10);
        context.fill(12, 12, width - 12, 54, 0xF20F1520);
        context.fill(12, 12, width - 12, 14, accent);
        context.drawTextWithShadow(textRenderer, "HUD DESIGNER", 24, 25, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "DRAG THE PREVIEW TO MOVE YOUR HUD", 24, 39, 0xFF9AA7BC);

        // Preview the exact compact HUD group used in-game.
        context.getMatrices().push();
        context.getMatrices().translate(x * (1.0f - HellyVisualsClient.hudScale), y * (1.0f - HellyVisualsClient.hudScale), 0);
        context.getMatrices().scale(HellyVisualsClient.hudScale, HellyVisualsClient.hudScale, 1.0f);
        context.fill(x - 5, y - 5, x + 150, y + 42, 0xDD0B0A12);
        context.fill(x - 5, y - 5, x + 150, y - 3, accent);
        context.drawTextWithShadow(textRenderer, "HELLY  /  144 FPS", x, y, accent);
        context.drawTextWithShadow(textRenderer, "X 120.5  Y 64.0  Z -38.2", x, y + 13, 0xFFE7E3EF);
        context.drawTextWithShadow(textRenderer, "FACING  N", x, y + 26, 0xFFE7E3EF);
        context.getMatrices().pop();
        context.drawTextWithShadow(textRenderer, "X " + x + "   Y " + y + "   SCALE " + Math.round(HellyVisualsClient.hudScale * 100) + "%", 24, 67, 0xFF9AA7BC);

        int resetY = height - 42;
        context.fill(12, resetY, 112, resetY + 28, 0xFF252D40);
        context.drawTextWithShadow(textRenderer, "RESET", 43, resetY + 10, 0xFFFFFFFF);
        context.fill(width / 2 - 62, resetY, width / 2 - 8, resetY + 28, 0xFF252D40);
        context.drawTextWithShadow(textRenderer, "-", width / 2 - 42, resetY + 10, 0xFFFFFFFF);
        context.fill(width / 2 + 8, resetY, width / 2 + 62, resetY + 28, 0xFF252D40);
        context.drawTextWithShadow(textRenderer, "+", width / 2 + 30, resetY + 10, 0xFFFFFFFF);
        context.fill(width - 112, resetY, width - 12, resetY + 28, accent);
        context.drawTextWithShadow(textRenderer, "DONE", width - 76, resetY + 10, 0xFF10131A);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int resetY = height - 42;
        if (mouseY >= resetY && mouseY <= resetY + 28 && mouseX >= 12 && mouseX <= 112) {
            HellyVisualsClient.hudX = 10;
            HellyVisualsClient.hudY = 10;
            HellyVisualsClient.hudScale = 1.0f;
            HellyVisualsClient.saveConfig();
            return true;
        }
        if (mouseY >= resetY && mouseY <= resetY + 28 && mouseX >= width / 2 - 62 && mouseX <= width / 2 - 8) {
            HellyVisualsClient.hudScale = Math.max(0.65f, HellyVisualsClient.hudScale - 0.05f);
            HellyVisualsClient.saveConfig();
            return true;
        }
        if (mouseY >= resetY && mouseY <= resetY + 28 && mouseX >= width / 2 + 8 && mouseX <= width / 2 + 62) {
            HellyVisualsClient.hudScale = Math.min(1.6f, HellyVisualsClient.hudScale + 0.05f);
            HellyVisualsClient.saveConfig();
            return true;
        }
        if (mouseY >= resetY && mouseY <= resetY + 28 && mouseX >= width - 112 && mouseX <= width - 12) {
            close();
            return true;
        }
        int x = HellyVisualsClient.hudX;
        int y = HellyVisualsClient.hudY;
        if (mouseX >= x - 8 && mouseX <= x + 154 && mouseY >= y - 8 && mouseY <= y + 46) {
            dragging = true;
            dragOffsetX = (int) mouseX - x;
            dragOffsetY = (int) mouseY - y;
            return true;
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging && button == 0) {
            HellyVisualsClient.hudX = Math.max(0, Math.min(width - 160, (int) mouseX - dragOffsetX));
            HellyVisualsClient.hudY = Math.max(60, Math.min(height - 100, (int) mouseY - dragOffsetY));
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && dragging) {
            dragging = false;
            HellyVisualsClient.saveConfig();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
