package dev.helly.hellymods;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class HellyModsClient implements ClientModInitializer {
    private static KeyBinding openManager;

    @Override
    public void onInitializeClient() {
        AddonManager.load();
        openManager = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hellymods.open_manager", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H,
                "category.hellymods"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openManager.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new HellyModsScreen());
            }
        });
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;
            int y = 8;
            for (String line : AddonManager.getHudLines()) {
                drawContext.drawTextWithShadow(client.textRenderer, Text.literal(line), 8, y, 0xFFD8B8FF);
                y += 11;
            }
        });
    }
}
