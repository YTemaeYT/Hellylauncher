package ru.helly.visuals.mixin;

import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.helly.visuals.HellyVisualsClient;
import ru.helly.visuals.HellyVisualsScreen;
import ru.helly.visuals.HandSettingsScreen;

/** Local-only chat controls. Commands are intercepted before being sent to a server. */
@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin {
    @Inject(method = "sendMessage(Ljava/lang/String;Z)V", at = @At("HEAD"), cancellable = true)
    private void hellyvisuals$localMenu(String message, boolean addToHistory, CallbackInfo ci) {
        String[] args = message.trim().toLowerCase(java.util.Locale.ROOT).split("\\s+");
        if (args.length == 0 || !(args[0].equals(".helly") || args[0].equals(".hv"))) return;
        ci.cancel();
        MinecraftClient client = MinecraftClient.getInstance();
        if (args.length == 1 || args[1].equals("menu") || args[1].equals("help")) {
            client.setScreen(new HellyVisualsScreen());
            return;
        }
        String feature = args[1];
        String value = args.length > 2 ? args[2] : "toggle";
        boolean enabled = value.equals("on") || value.equals("true");
        switch (feature) {
            case "hud" -> HellyVisualsClient.hudEnabled = value.equals("toggle") ? !HellyVisualsClient.hudEnabled : enabled;
            case "near", "betternear" -> HellyVisualsClient.betterNearEnabled = value.equals("toggle") ? !HellyVisualsClient.betterNearEnabled : enabled;
            case "target" -> HellyVisualsClient.targetHudEnabled = value.equals("toggle") ? !HellyVisualsClient.targetHudEnabled : enabled;
            case "potions", "potion" -> HellyVisualsClient.potionHudEnabled = value.equals("toggle") ? !HellyVisualsClient.potionHudEnabled : enabled;
            case "held", "item" -> HellyVisualsClient.heldItemHudEnabled = value.equals("toggle") ? !HellyVisualsClient.heldItemHudEnabled : enabled;
            case "armor" -> HellyVisualsClient.armorHudEnabled = value.equals("toggle") ? !HellyVisualsClient.armorHudEnabled : enabled;
            case "ping" -> HellyVisualsClient.pingHudEnabled = value.equals("toggle") ? !HellyVisualsClient.pingHudEnabled : enabled;
            case "biome" -> HellyVisualsClient.biomeHudEnabled = value.equals("toggle") ? !HellyVisualsClient.biomeHudEnabled : enabled;
            case "keys", "keystrokes" -> HellyVisualsClient.keystrokesEnabled = value.equals("toggle") ? !HellyVisualsClient.keystrokesEnabled : enabled;
            case "hand" -> { client.setScreen(new HandSettingsScreen(new HellyVisualsScreen())); return; }
            case "hudscale" -> {
                try { HellyVisualsClient.hudScale = Math.max(0.65f, Math.min(1.6f, Float.parseFloat(value))); }
                catch (NumberFormatException ignored) { client.setScreen(new HellyVisualsScreen()); return; }
            }
            default -> { client.setScreen(new HellyVisualsScreen()); return; }
        }
        HellyVisualsClient.saveConfig();
        client.inGameHud.getChatHud().addMessage(net.minecraft.text.Text.literal("[HellyVisuals] " + feature + " = " + (value.equals("toggle") ? "toggled" : value)));
    }
}
