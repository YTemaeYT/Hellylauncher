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

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void hellyvisuals$customHand(AbstractClientPlayerEntity player, float tickProgress, float pitch,
                                         Hand hand, float swingProgress, ItemStack item,
                                         float equipProgress, MatrixStack matrices,
                                         VertexConsumerProvider vertexConsumers, int light,
                                         CallbackInfo ci) {
        matrices.push();
        if (!HellyVisualsClient.customHandEnabled || item.isEmpty()) return;
        matrices.translate(HellyVisualsClient.handOffsetX,
                HellyVisualsClient.handOffsetY, HellyVisualsClient.handOffsetZ);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(HellyVisualsClient.handRotation));
        matrices.scale(HellyVisualsClient.handScale,
                HellyVisualsClient.handScale, HellyVisualsClient.handScale);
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
