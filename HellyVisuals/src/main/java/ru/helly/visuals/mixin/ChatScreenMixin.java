package ru.helly.visuals.mixin;

import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.helly.visuals.HellyVisualsScreen;

/** Local-only chat shortcuts: .helly and .helly <tab>. */
@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin {
    @Inject(method = "sendMessage(Ljava/lang/String;Z)V", at = @At("HEAD"), cancellable = true)
    private void hellyvisuals$localMenu(String message, boolean addToHistory, CallbackInfo ci) {
        String command = message.trim().toLowerCase(java.util.Locale.ROOT);
        if (command.equals(".helly") || command.equals(".helly menu") || command.equals(".hv")) {
            ci.cancel();
            MinecraftClient.getInstance().setScreen(new HellyVisualsScreen());
        }
    }
}
