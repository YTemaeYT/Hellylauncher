package ru.helly.visuals.mixin;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.helly.visuals.HellyVisualsClient;

/** First-person hand positioning plus a subtle, local-only idle item animation. */
@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void hellyvisuals$customHand(AbstractClientPlayerEntity player, float tickProgress, float pitch,
                                         Hand hand, float swingProgress, ItemStack item,
                                         float equipProgress, MatrixStack matrices,
                                         VertexConsumerProvider vertexConsumers, int light,
                                         CallbackInfo ci) {
        matrices.push();
        if (item.isEmpty()) return;
        if (HellyVisualsClient.customHandEnabled) {
            matrices.translate(HellyVisualsClient.handOffsetX,
                    HellyVisualsClient.handOffsetY, HellyVisualsClient.handOffsetZ);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(HellyVisualsClient.handRotation));
            matrices.scale(HellyVisualsClient.handScale,
                    HellyVisualsClient.handScale, HellyVisualsClient.handScale);
        }
        if (HellyVisualsClient.itemAnimationEnabled) {
            float phase = (player.age + tickProgress) * 0.10f;
            float intensity = player.isUsingItem() ? 0.22f : 1.0f;
            switch (Math.floorMod(HellyVisualsClient.itemAnimationMode, 3)) {
                case 1 -> {
                    matrices.translate(0.0, Math.sin(phase * 1.2f) * 0.018f * intensity, 0.0);
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float) Math.sin(phase * 1.4f) * 7.0f * intensity));
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float) Math.cos(phase) * 2.2f * intensity));
                }
                case 2 -> {
                    matrices.translate(Math.cos(phase * 0.8f) * 0.018f * intensity,
                            Math.sin(phase * 1.6f) * 0.022f * intensity, 0.0);
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float) Math.sin(phase) * 5.0f * intensity));
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((float) Math.cos(phase * 0.7f) * 2.5f * intensity));
                }
                default -> {
                    matrices.translate(0.0, Math.sin(phase) * 0.012f * intensity, 0.0);
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float) Math.sin(phase) * 1.8f * intensity));
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((float) Math.cos(phase * 0.7f) * 0.8f * intensity));
                }
            }
            float swing = (float) Math.sin(swingProgress * Math.PI);
            matrices.translate(0.0, -swing * 0.025f, swing * 0.035f);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(swing * 5.0f));
        }
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void hellyvisuals$restoreHandMatrix(AbstractClientPlayerEntity player, float tickProgress, float pitch,
                                                Hand hand, float swingProgress, ItemStack item,
                                                float equipProgress, MatrixStack matrices,
                                                VertexConsumerProvider vertexConsumers, int light,
                                                CallbackInfo ci) {
        matrices.pop();
    }
}
