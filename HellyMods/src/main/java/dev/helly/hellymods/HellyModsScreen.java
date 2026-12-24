package dev.helly.hellymods;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class HellyModsScreen extends Screen {
    private int scroll;
    private static final int PANEL = 0xEE171326;
    private static final int PURPLE = 0xFF9B63FF;

    public HellyModsScreen() { super(Text.literal("HellyMods")); }

    @Override
    protected void init() { rebuildButtons(); }

    private void rebuildButtons() {
        clearChildren();
        int left = width / 2 - 145;
        int top = height / 2 - 88;
        addDrawableChild(ButtonWidget.builder(Text.literal("↻ Обновить список"), b -> {
            AddonManager.reload(); rebuildButtons();
        }).dimensions(left, top, 140, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Открыть папку"), b -> {
            MinecraftClient.getInstance().keyboard.setClipboard(AddonManager.getDirectory().toAbsolutePath().toString());
        }).dimensions(left + 150, top, 140, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> close())
                .dimensions(width / 2 - 45, height / 2 + 105, 90, 20).build());

        int rowY = top + 32;
        int index = 0;
        for (AddonManager.Addon addon : AddonManager.getAddons()) {
            int y = rowY + index * 36 - scroll;
            if (y >= top + 24 && y < height / 2 + 92) {
                String label = addon.enabled() ? "ВЫКЛ" : "ВКЛ";
                boolean canToggle = addon.compatible() && addon.error() == null;
                addDrawableChild(ButtonWidget.builder(Text.literal(canToggle ? label : "ОШИБКА"), b -> {
                    AddonManager.toggle(addon); rebuildButtons();
                }).dimensions(left + 235, y, 55, 20).build()).active = canToggle;
            }
            index++;
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int max = Math.max(0, AddonManager.getAddons().size() * 36 - 150);
        scroll = Math.max(0, Math.min(max, scroll - (int)(verticalAmount * 24)));
        rebuildButtons();
        return true;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int left = width / 2 - 155;
        int top = height / 2 - 100;
        context.fill(left, top, left + 310, top + 225, PANEL);
        context.fill(left, top, left + 310, top + 3, PURPLE);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("HELLYMODS"), width / 2, top + 10, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Менеджер дополнений · Fabric 1.21.4"), width / 2, top + 23, 0xFFBBA6D8);
        int y = top + 57;
        for (AddonManager.Addon addon : AddonManager.getAddons()) {
            int itemY = y;
            y += 36;
            if (itemY - scroll > top + 48 && itemY - scroll < top + 190) {
                context.drawTextWithShadow(textRenderer, Text.literal(addon.name()), left + 12, itemY - scroll, 0xFFFFFFFF);
                String detail = addon.description() + " · MC " + addon.gameVersion();
                context.drawTextWithShadow(textRenderer, Text.literal(detail), left + 12, itemY - scroll + 12, 0xFFB9B0C7);
            }
        }
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(AddonManager.getStatus()), width / 2, top + 204, 0xFFD8B8FF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override public boolean shouldPause() { return false; }
}
