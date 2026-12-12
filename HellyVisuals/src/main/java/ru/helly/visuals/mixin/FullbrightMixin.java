package ru.helly.visuals.mixin;

import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.world.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.helly.visuals.HellyVisualsClient;

/** Forces both lightmap brightness calculations to full brightness while enabled. */
@Mixin(LightmapTextureManager.class)
public abstract class FullbrightMixin {
    @Inject(method = "getBrightness(Lnet/minecraft/world/dimension/DimensionType;I)F",
            at = @At("HEAD"), cancellable = true)
    private static void hellyvisuals$fullbrightForDimension(DimensionType type, int lightLevel,
                                                             CallbackInfoReturnable<Float> cir) {
        if (HellyVisualsClient.fullbrightEnabled) cir.setReturnValue(1.0f);
    }

    @Inject(method = "getBrightness(FI)F", at = @At("HEAD"), cancellable = true)
    private static void hellyvisuals$fullbrightForAmbient(float ambientLight, int lightLevel,
                                                           CallbackInfoReturnable<Float> cir) {
        if (HellyVisualsClient.fullbrightEnabled) cir.setReturnValue(1.0f);
    }
}
