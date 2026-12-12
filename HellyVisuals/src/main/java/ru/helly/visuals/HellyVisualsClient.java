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
    public static int accent = 0xFF9B5CFF;
    private KeyBinding menuKey;

    @Override public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.hellyvisuals.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.hellyvisuals"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) client.setScreen(new HellyVisualsScreen());
        });
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            var client = net.minecraft.client.MinecraftClient.getInstance();
            if (!hudEnabled || client.player == null) return;
            var player = client.player;
            drawContext.drawTextWithShadow(client.textRenderer, Text.literal("HellyVisuals • " + client.getCurrentFps() + " FPS"), 8, 8, accent);
            drawContext.drawTextWithShadow(client.textRenderer, Text.literal(String.format("XYZ %.1f / %.1f / %.1f", player.getX(), player.getY(), player.getZ())), 8, 20, 0xFFFFFFFF);
        });
    }
}
