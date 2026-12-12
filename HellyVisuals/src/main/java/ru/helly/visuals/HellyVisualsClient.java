package ru.helly.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class HellyVisualsClient implements ClientModInitializer {
    public static boolean hudEnabled = true;
    public static boolean coordinatesEnabled = true;
    public static boolean compassEnabled = true;
    public static int theme = 0;
    public static final int[] THEMES = {0xFFAA75FF, 0xFF55D6FF, 0xFFFFB45E, 0xFF75E0B0};
    private KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hellyvisuals.menu", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, "category.hellyvisuals"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) client.setScreen(new HellyVisualsScreen());
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            var client = net.minecraft.client.MinecraftClient.getInstance();
            if (client.player == null || !hudEnabled) return;

            int color = THEMES[Math.floorMod(theme, THEMES.length)];
            int x = 10;
            int y = 10;
            drawContext.fill(x - 5, y - 5, x + 145, y + 34, 0x990B0A12);
            drawContext.fill(x - 5, y - 5, x + 145, y - 3, color);
            drawContext.drawTextWithShadow(client.textRenderer,
                    Text.literal("HELLY  /  " + client.getCurrentFps() + " FPS"), x, y, color);
            if (coordinatesEnabled) {
                var p = client.player;
                drawContext.drawTextWithShadow(client.textRenderer,
                        Text.literal(String.format("X %.1f   Y %.1f   Z %.1f", p.getX(), p.getY(), p.getZ())),
                        x, y + 13, 0xFFE7E3EF);
            }
            if (compassEnabled) {
                float yaw = (client.player.getYaw() % 360 + 360) % 360;
                String[] directions = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
                String direction = directions[Math.floorMod(Math.round(yaw / 45f), 8)];
                drawContext.drawTextWithShadow(client.textRenderer,
                        Text.literal("FACING  " + direction), x + 158, y, 0xFFE7E3EF);
            }
        });
    }
}
