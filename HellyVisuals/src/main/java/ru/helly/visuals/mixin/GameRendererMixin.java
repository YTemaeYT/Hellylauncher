package ru.helly.visuals.mixin;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.helly.visuals.HellyVisualsClient;

/** Smooth client-side optical zoom; does not change player movement or server state. */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void hellyvisuals$applySmoothZoom(Camera camera, float tickDelta, boolean changingFov,
                                              CallbackInfoReturnable<Double> cir) {
        float zoom = HellyVisualsClient.zoomCurrent;
        if (zoom < 0.999f) {
            cir.setReturnValue(cir.getReturnValue() * (double) zoom);
        }
    }
}
