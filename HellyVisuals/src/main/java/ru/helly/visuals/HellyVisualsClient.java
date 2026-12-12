package ru.helly.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class HellyVisualsClient implements ClientModInitializer {
    public static boolean hudEnabled = true;
    public static boolean coordinatesEnabled = true;
    public static boolean compassEnabled = true;
    public static boolean betterNearEnabled = true;
    public static boolean armorHudEnabled = true;
    public static boolean saturationEnabled = false;
    public static int nearRange = 100;
    public static int nearScale = 100;
    public static int theme = 0;
    public static final int[] THEMES = {0xFFAA75FF, 0xFF55D6FF, 0xFFFFB45E, 0xFF75E0B0};
    private KeyBinding menuKey;
    private KeyBinding nearScaleKey;

    @Override
    public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hellyvisuals.menu", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, "category.hellyvisuals"));
        nearScaleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hellyvisuals.near_scale", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_K, "category.hellyvisuals"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) client.setScreen(new HellyVisualsScreen());
            while (nearScaleKey.wasPressed()) {
                int[] scales = {50, 75, 100, 125, 150};
                int next = 0;
                for (int i = 0; i < scales.length; i++) if (scales[i] == nearScale) next = (i + 1) % scales.length;
                nearScale = scales[next];
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> renderHud(MinecraftClient.getInstance(), drawContext));
    }

    private static void renderHud(MinecraftClient client, net.minecraft.client.gui.DrawContext c) {
        if (client.player == null || client.world == null) return;
        int accent = THEMES[Math.floorMod(theme, THEMES.length)];
        int x = 10, y = 10;
        if (hudEnabled) {
            c.fill(x - 5, y - 5, x + 150, y + 42, 0x990B0A12);
            c.fill(x - 5, y - 5, x + 150, y - 3, accent);
            c.drawTextWithShadow(client.textRenderer, Text.literal("HELLY  /  " + client.getCurrentFps() + " FPS"), x, y, accent);
            if (coordinatesEnabled) {
                var p = client.player;
                c.drawTextWithShadow(client.textRenderer,
                        Text.literal(String.format("X %.1f  Y %.1f  Z %.1f", p.getX(), p.getY(), p.getZ())),
                        x, y + 13, 0xFFE7E3EF);
            }
            if (compassEnabled) {
                float yaw = (client.player.getYaw() % 360 + 360) % 360;
                String[] directions = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
                String direction = directions[Math.floorMod(Math.round(yaw / 45f), 8)];
                c.drawTextWithShadow(client.textRenderer, Text.literal("FACING  " + direction), x, y + 26, 0xFFE7E3EF);
            }
        }

        if (betterNearEnabled) renderBetterNear(client, c, accent);
        if (armorHudEnabled) renderArmor(client, c, accent);
        if (saturationEnabled) {
            float saturation = client.player.getHungerManager().getSaturationLevel();
            c.drawTextWithShadow(client.textRenderer, Text.literal("SATURATION  " + String.format("%.1f", saturation)),
                    10, client.getWindow().getScaledHeight() - 48, 0xFFFFD18A);
        }
    }

    private static void renderBetterNear(MinecraftClient client, net.minecraft.client.gui.DrawContext c, int accent) {
        List<PlayerEntity> nearby = new ArrayList<>();
        for (PlayerEntity player : client.world.getPlayers()) {
            if (player == client.player || player.isRemoved()) continue;
            if (client.player.distanceTo(player) <= nearRange) nearby.add(player);
        }
        nearby.sort(Comparator.comparingDouble(client.player::distanceTo));
        int x = client.getWindow().getScaledWidth() - 158;
        int y = 12;
        int shown = Math.min(5, nearby.size());
        c.fill(x - 7, y - 7, x + 151, y + 22 + shown * 19, 0xB90B0E16);
        c.fill(x - 7, y - 7, x + 151, y - 5, accent);
        c.drawTextWithShadow(client.textRenderer, Text.literal("BETTER NEAR  " + nearby.size()), x, y, accent);
        for (int i = 0; i < shown; i++) {
            PlayerEntity p = nearby.get(i);
            int yy = y + 17 + i * 19;
            double distance = client.player.distanceTo(p);
            String line = p.getGameProfile().getName() + "  " + Math.round(distance) + "m  " + Math.round(p.getHealth()) + " HP";
            c.drawTextWithShadow(client.textRenderer, Text.literal(line), x, yy, 0xFFE9EDF7);
        }
        if (nearby.isEmpty()) c.drawTextWithShadow(client.textRenderer, Text.literal("No players nearby"), x, y + 18, 0xFF8993A8);
    }

    private static void renderArmor(MinecraftClient client, net.minecraft.client.gui.DrawContext c, int accent) {
        int x = 10;
        int y = client.getWindow().getScaledHeight() - 35;
        int slot = 0;
        for (ItemStack stack : client.player.getInventory().armor) {
            if (stack.isEmpty()) { slot++; continue; }
            int remaining = stack.getMaxDamage() - stack.getDamage();
            int max = Math.max(1, stack.getMaxDamage());
            int color = remaining * 4 < max ? 0xFFFF7777 : accent;
            String label = stack.getName().getString();
            if (label.length() > 9) label = label.substring(0, 9);
            c.drawTextWithShadow(client.textRenderer, Text.literal(label + " " + Math.round(remaining * 100f / max) + "%"),
                    x, y - slot * 11, color);
            slot++;
        }
    }
}
