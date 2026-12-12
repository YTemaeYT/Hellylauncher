package ru.helly.visuals.mixin;

import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.helly.visuals.HellyVisualsClient;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "update", at = @At("TAIL"))
    private void hellyvisuals$applyFreelookRotation(BlockView area, Entity focusedEntity,
                                                    boolean thirdPerson, boolean inverseView,
                                                    float tickDelta, CallbackInfo ci) {
        if (HellyVisualsClient.freelookEnabled) {
            setRotation(HellyVisualsClient.freelookYaw, HellyVisualsClient.freelookPitch);
        }
    }
}
