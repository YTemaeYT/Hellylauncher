package ru.helly.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Neon-purple cosmetics wardrobe. Lightweight: only UI drawing and existing client-side cosmetic toggles. */
public final class CosmeticsScreen extends Screen {
    private final Screen parent;
    private int selected = 0;
    private int activeCategory = 0;
    private int panelX, panelY, panelW, panelH;
    private static final String[] NAMES = {
            "Крылья", "Гало", "Кристаллы", "Питомец",
            "Магическая аура", "Аврора", "Световой след", "Пыль движения",
            "Звездопад", "Звёздное небо", "Портал", "Искры тотема", "Чары вокруг"
    };
    private static final String[] GROUPS = {"Все", "3D", "Ауры", "Следы", "Небо", "Эффекты"};
    private static final int PURPLE = 0xFFB44CFF;
    private static final int TEXT = 0xFFF4EFFF;
    private static final int MUTED = 0xFFB7A7C9;
    private static final int CARD = 0xE51A1028;
    private static final int[] COLORS = {0xFFB44CFF,0xFFE7E0FF,0xFFFF4B63,0xFF41CFFF,0xFFFFC64D,0xFF9D75FF};

    public CosmeticsScreen(Screen parent) {
        super(Text.literal("HellyVisuals Cosmetics"));
        this.parent = parent;
    }

    @Override protected void init() {
        panelW = Math.min(width - 12, 980);
        panelH = Math.min(height - 12, 620);
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
    }

    private boolean[] active() {
        return new boolean[] {
                HellyVisualsClient.wingsFxEnabled,
                HellyVisualsClient.haloFxEnabled,
                HellyVisualsClient.orbitCrystalsEnabled,
                HellyVisualsClient.petCompanionEnabled,
                HellyVisualsClient.magicAtmosphereEnabled,
                HellyVisualsClient.auroraEnabled,
                HellyVisualsClient.trailFxEnabled,
                HellyVisualsClient.movementDustEnabled,
                HellyVisualsClient.starfallEnabled,
                HellyVisualsClient.skyStarsEnabled,
                HellyVisualsClient.portalFxEnabled,
                HellyVisualsClient.totemFxEnabled,
                HellyVisualsClient.enchantFxEnabled
        };
    }

    private void toggle(int index) {
        switch (index) {
            case 0 -> HellyVisualsClient.wingsFxEnabled = !HellyVisualsClient.wingsFxEnabled;
            case 1 -> HellyVisualsClient.haloFxEnabled = !HellyVisualsClient.haloFxEnabled;
            case 2 -> HellyVisualsClient.orbitCrystalsEnabled = !HellyVisualsClient.orbitCrystalsEnabled;
            case 3 -> HellyVisualsClient.petCompanionEnabled = !HellyVisualsClient.petCompanionEnabled;
            case 4 -> HellyVisualsClient.magicAtmosphereEnabled = !HellyVisualsClient.magicAtmosphereEnabled;
            case 5 -> HellyVisualsClient.auroraEnabled = !HellyVisualsClient.auroraEnabled;
            case 6 -> HellyVisualsClient.trailFxEnabled = !HellyVisualsClient.trailFxEnabled;
            case 7 -> HellyVisualsClient.movementDustEnabled = !HellyVisualsClient.movementDustEnabled;
            case 8 -> HellyVisualsClient.starfallEnabled = !HellyVisualsClient.starfallEnabled;
            case 9 -> HellyVisualsClient.skyStarsEnabled = !HellyVisualsClient.skyStarsEnabled;
            case 10 -> HellyVisualsClient.portalFxEnabled = !HellyVisualsClient.portalFxEnabled;
            case 11 -> HellyVisualsClient.totemFxEnabled = !HellyVisualsClient.totemFxEnabled;
            case 12 -> HellyVisualsClient.enchantFxEnabled = !HellyVisualsClient.enchantFxEnabled;
        }
        selected = index;
        HellyVisualsClient.saveConfig();
    }

    private int[] categoryItems() {
        return switch (activeCategory) {
            case 1 -> new int[]{0,1,2,3};
            case 2 -> new int[]{4,5};
            case 3 -> new int[]{6,7};
            case 4 -> new int[]{8,9};
            case 5 -> new int[]{10,11,12};
            default -> new int[]{0,1,2,3,4,5,6,7,8,9,10,11,12};
        };
    }

    @Override public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        renderBackground(c, mouseX, mouseY, delta);
        int x = panelX, y = panelY, w = panelW, h = panelH;
        c.fill(0, 0, width, height, 0x6605000B);
        c.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xFF8A28D8);
        c.fill(x, y, x + w, y + h, 0xF20D0719);
        c.fill(x, y, x + w, y + 3, PURPLE);

        boolean compactLayout = w < 640;
        int side = compactLayout ? 64 : Math.max(76, Math.min(150, w / 7));
        c.fill(x, y + 3, x + side, y + h, 0xFF12091F);
        c.drawTextWithShadow(textRenderer, compactLayout ? "H" : "♛ HELLY", x + 10, y + 13, PURPLE);
        if (!compactLayout) {
            c.drawTextWithShadow(textRenderer, "VISUALS", x + 10, y + 26, TEXT);
            c.drawTextWithShadow(textRenderer, "1.21.4 FABRIC", x + 10, y + 41, MUTED);
        }
        String[] nav = compactLayout
                ? new String[]{"⌂","▦","✦","⚙","▣","▤"}
                : new String[]{"⌂ Главная","▦ Модули","✦ Косметика","⚙ Настройки","▣ Профили","▤ HUD"};
        for (int i = 0; i < nav.length; i++) {
            int yy = y + (compactLayout ? 52 : 62) + i * (compactLayout ? 30 : 27);
            boolean chosen = i == 2;
            if (chosen) c.fill(x + 5, yy - 5, x + side - 5, yy + 18, 0xFF32104D);
            int labelX = compactLayout ? x + 27 : x + 11;
            c.drawTextWithShadow(textRenderer, nav[i], labelX, yy + 2, chosen ? TEXT : MUTED);
        }
        if (!compactLayout) {
            c.fill(x + 8, y + h - 54, x + side - 8, y + h - 10, 0xFF241038);
            c.drawTextWithShadow(textRenderer, "♛ PREMIUM", x + 14, y + h - 43, PURPLE);
            c.drawTextWithShadow(textRenderer, "HellyVisuals", x + 14, y + h - 28, TEXT);
        }

        int mainX = x + side + 12;
        int rightW = compactLayout ? 0 : Math.max(112, Math.min(220, w / 4));
        int rightX = x + w - rightW - 10;
        int mainW = rightX - mainX - 10;
        c.fill(mainX, y + 10, rightX - 6, y + 43, 0xFF1D102B);
        c.drawTextWithShadow(textRenderer, "✦  КОСМЕТИКА", mainX + 10, y + 15, TEXT);
        c.drawTextWithShadow(textRenderer, "Украшай свой Minecraft стиль", mainX + 10, y + 29, MUTED);

        int tabY = y + 51;
        String[] compactGroups = {"Все", "3D", "Ауры", "Следы", "Небо", "Эфф."};
        int tabW = Math.max(30, (mainW - 8) / GROUPS.length);
        for (int i = 0; i < GROUPS.length; i++) {
            int bx = mainX + i * tabW;
            c.fill(bx, tabY, bx + tabW - 3, tabY + 22, i == activeCategory ? 0xFF7620C8 : 0xFF251435);
            String tabLabel = compactLayout ? compactGroups[i] : GROUPS[i];
            c.drawTextWithShadow(textRenderer, tabLabel, bx + 4, tabY + 7, TEXT);
        }

        int cols = mainW > 470 ? 4 : mainW > 220 ? 3 : 2;
        int gap = 6;
        int gridTop = tabY + 31;
        int gridBottom = y + h - 62;
        int[] visibleItems = categoryItems();
        int rows = Math.max(1, (visibleItems.length + cols - 1) / cols);
        int cardW = Math.max(48, (mainW - (cols - 1) * gap) / cols);
        int cardH = Math.max(34, Math.min(82, (gridBottom - gridTop - (rows - 1) * gap) / rows));
        boolean[] on = active();
        for (int slot = 0; slot < visibleItems.length; slot++) {
            int i = visibleItems[slot];
            int col = slot % cols, row = slot / cols;
            int bx = mainX + col * (cardW + gap);
            int by = gridTop + row * (cardH + gap);
            boolean picked = selected == i;
            c.fill(bx - (picked ? 1 : 0), by - (picked ? 1 : 0), bx + cardW + (picked ? 1 : 0), by + cardH + (picked ? 1 : 0), picked ? PURPLE : 0xFF3B1A56);
            c.fill(bx + 1, by + 1, bx + cardW - 1, by + cardH - 1, CARD);
            int color = COLORS[i % COLORS.length];
            int cx = bx + cardW / 2, cy = by + cardH / 2 - 7;
            drawCosmeticIcon(c, i, cx, cy, color);
            String label = NAMES[i];
            while (textRenderer.getWidth(label) > cardW - 8 && label.length() > 5) label = label.substring(0, label.length() - 2) + "…";
            int tx = bx + (cardW - textRenderer.getWidth(label)) / 2;
            c.drawTextWithShadow(textRenderer, label, tx, by + cardH - 17, TEXT);
            if (on[i]) c.fill(bx + cardW - 10, by + 5, bx + cardW - 5, by + 10, 0xFF65E6A4);
        }
        if (visibleItems.length == 0) {
            c.drawTextWithShadow(textRenderer, "В этой категории пока пусто", mainX + 8, gridTop + 12, MUTED);
        }

        MinecraftClient client = MinecraftClient.getInstance();
        int activeCount = 0;
        for (boolean value : on) if (value) activeCount++;
        if (rightW > 0) {
            int previewTop = y + 50;
            c.fill(rightX, previewTop, x + w - 10, y + h - 62, 0xB91C102B);
            c.drawTextWithShadow(textRenderer, "ПЕРСОНАЖ 3D", rightX + 8, previewTop + 9, PURPLE);
            if (client.player != null && rightW > 120 && h > 180) {
                int modelX = rightX + 8, modelY = previewTop + 28;
                int modelW = rightW - 16, modelH = Math.max(75, y + h - 105 - modelY);
                InventoryScreen.drawEntity(c, modelX, modelY, modelX + modelW, modelY + modelH,
                        Math.min(65, Math.max(32, modelH / 3)), (float) mouseX, (float) mouseY, 0.0f, client.player);
            }
            c.drawTextWithShadow(textRenderer, "АКТИВНЫЕ", rightX + 8, y + h - 52, TEXT);
            c.drawTextWithShadow(textRenderer, "Эффектов: " + activeCount, rightX + 8, y + h - 38, MUTED);
        } else {
            c.drawTextWithShadow(textRenderer, "Активных эффектов: " + activeCount, mainX + 8, y + h - 38, MUTED);
        }

        c.fill(mainX, y + h - 25, x + w - 10, y + h - 5, 0xFF21102F);
        c.drawTextWithShadow(textRenderer, "Размер 100%   •   Цвет " + (HellyVisualsClient.theme + 1), mainX + 8, y + h - 18, MUTED);
        c.drawTextWithShadow(textRenderer, "СОХРАНИТЬ", x + w - 94, y + h - 18, PURPLE);
        super.render(c, mouseX, mouseY, delta);
    }

    private void drawCosmeticIcon(DrawContext c, int type, int cx, int cy, int color) {
        switch (type) {
            case 0 -> { // wings
                c.fill(cx - 18, cy - 3, cx - 3, cy + 10, color);
                c.fill(cx + 3, cy - 3, cx + 18, cy + 10, color);
                c.fill(cx - 12, cy - 10, cx - 5, cy + 5, color);
                c.fill(cx + 5, cy - 10, cx + 12, cy + 5, color);
            }
            case 1 -> { // halo
                c.fill(cx - 17, cy - 10, cx + 17, cy - 7, color);
                c.fill(cx - 17, cy + 7, cx + 17, cy + 10, color);
                c.fill(cx - 17, cy - 7, cx - 14, cy + 7, color);
                c.fill(cx + 14, cy - 7, cx + 17, cy + 7, color);
            }
            case 2, 8, 9 -> { // crystals and stars
                c.fill(cx - 3, cy - 16, cx + 3, cy + 16, color);
                c.fill(cx - 14, cy - 3, cx + 14, cy + 3, color);
                c.fill(cx - 9, cy - 9, cx + 9, cy + 9, 0xFFEDD7FF);
            }
            case 3 -> { // pet
                c.fill(cx - 10, cy - 8, cx + 10, cy + 10, color);
                c.fill(cx - 9, cy - 14, cx - 3, cy - 7, color);
                c.fill(cx + 3, cy - 14, cx + 9, cy - 7, color);
                c.fill(cx - 5, cy - 1, cx - 2, cy + 2, 0xFF101018);
                c.fill(cx + 2, cy - 1, cx + 5, cy + 2, 0xFF101018);
            }
            case 4, 5 -> { // aura and aurora
                c.fill(cx - 16, cy - 13, cx + 16, cy - 10, color);
                c.fill(cx - 16, cy + 10, cx + 16, cy + 13, color);
                c.fill(cx - 16, cy - 10, cx - 13, cy + 10, color);
                c.fill(cx + 13, cy - 10, cx + 16, cy + 10, color);
            }
            case 6, 7 -> { // trails
                c.fill(cx - 18, cy - 8, cx + 5, cy - 4, color);
                c.fill(cx - 12, cy, cx + 12, cy + 4, color);
                c.fill(cx - 5, cy + 8, cx + 18, cy + 12, color);
            }
            case 10 -> { // portal
                c.fill(cx - 13, cy - 16, cx - 9, cy + 16, color);
                c.fill(cx + 9, cy - 16, cx + 13, cy + 16, color);
                c.fill(cx - 9, cy - 16, cx + 9, cy - 12, color);
                c.fill(cx - 9, cy + 12, cx + 9, cy + 16, color);
            }
            case 11, 12 -> { // totem and enchantment
                c.fill(cx - 10, cy - 12, cx + 10, cy + 12, color);
                c.fill(cx - 3, cy - 17, cx + 3, cy + 17, 0xFFEDD7FF);
                c.fill(cx - 15, cy - 2, cx + 15, cy + 2, 0xFFEDD7FF);
            }
            default -> c.fill(cx - 7, cy - 7, cx + 7, cy + 7, color);
        }
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 1) {
            MinecraftClient.getInstance().setScreen(parent);
            return true;
        }
        boolean compactLayout = panelW < 640;
        int side = compactLayout ? 64 : Math.max(76, Math.min(150, panelW / 7));
        int mainX = panelX + side + 12;
        int rightW = compactLayout ? 0 : Math.max(112, Math.min(220, panelW / 4));
        int rightX = panelX + panelW - rightW - 10;
        int mainW = rightX - mainX - 10;
        int tabY = panelY + 51;
        int tabW = Math.max(30, (mainW - 8) / GROUPS.length);
        if (mouseY >= tabY && mouseY <= tabY + 22 && mouseX >= mainX && mouseX < mainX + tabW * GROUPS.length) {
            activeCategory = Math.max(0, Math.min(GROUPS.length - 1, (int) ((mouseX - mainX) / tabW)));
            selected = -1;
            return true;
        }
        int cols = mainW > 470 ? 4 : mainW > 220 ? 3 : 2;
        int gap = 6, gridTop = tabY + 31, gridBottom = panelY + panelH - 62;
        int[] visibleItems = categoryItems();
        int rows = Math.max(1, (visibleItems.length + cols - 1) / cols);
        int cardW = Math.max(48, (mainW - (cols - 1) * gap) / cols);
        int cardH = Math.max(34, Math.min(82, (gridBottom - gridTop - (rows - 1) * gap) / rows));
        for (int slot = 0; slot < visibleItems.length; slot++) {
            int i = visibleItems[slot];
            int bx = mainX + (slot % cols) * (cardW + gap);
            int by = gridTop + (slot / cols) * (cardH + gap);
            if (mouseX >= bx && mouseX <= bx + cardW && mouseY >= by && mouseY <= by + cardH) {
                toggle(i);
                return true;
            }
        }
        if (mouseY >= panelY + panelH - 27 && mouseX >= rightX - 5) {
            HellyVisualsClient.saveConfig();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            MinecraftClient.getInstance().setScreen(parent);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
