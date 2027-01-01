package ru.helly.visuals.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.helly.visuals.HellyVisualsClient;

/**
 * Procedural, local-only 3D cosmetics. These are actual depth-tested cuboid meshes,
 * not particles or player outlines. They render with the player model in third person.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class CosmeticRenderMixin {
    @Inject(
        method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
        at = @At("TAIL")
    )
    private void hellyvisuals$renderCosmetics(LivingEntityRenderState state, MatrixStack matrices,
                                               VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        if (!(state instanceof PlayerEntityRenderState playerState)) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.player.isInvisible()
                || playerState.id != client.player.getId() || playerState.spectator) return;

        if (!HellyVisualsClient.wingsFxEnabled && !HellyVisualsClient.haloFxEnabled
                && !HellyVisualsClient.petCompanionEnabled && !HellyVisualsClient.orbitCrystalsEnabled) return;

        int accent = HellyVisualsClient.THEMES[Math.floorMod(HellyVisualsClient.theme, HellyVisualsClient.THEMES.length)];
        int secondary = 0xFFB9E8FF;
        float ar = ((accent >> 16) & 255) / 255.0f;
        float ag = ((accent >> 8) & 255) / 255.0f;
        float ab = (accent & 255) / 255.0f;
        float sr = ((secondary >> 16) & 255) / 255.0f;
        float sg = ((secondary >> 8) & 255) / 255.0f;
        float sb = (secondary & 255) / 255.0f;

        matrices.push();
        try {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f - playerState.bodyYaw));
            matrices.translate(0.0, 1.38, 0.12);
            VertexConsumer vertices = consumers.getBuffer(RenderLayer.getDebugFilledBox());

            if (HellyVisualsClient.orbitCrystalsEnabled) {
                renderOrbitShards(matrices, vertices, playerState.age, ar, ag, ab, light);
            }
            if (HellyVisualsClient.wingsFxEnabled) {
                // Use the shared filled-mesh buffer: avoids the fragile custom elytra UV path on mobile renderers.
                renderWing(matrices, vertices, -1, playerState.age, ar, ag, ab, light);
                renderWing(matrices, vertices, 1, playerState.age, ar, ag, ab, light);
            }
            if (HellyVisualsClient.haloFxEnabled) {
                renderHalo(matrices, vertices, playerState.age, ar, ag, ab, light);
            }
            if (HellyVisualsClient.petCompanionEnabled) {
                renderPet(matrices, vertices, playerState.age, ar, ag, ab, sr, sg, sb, light);
            }
        } catch (RuntimeException cosmeticRenderFailure) {
            // A cosmetic rendering fault must not rewrite settings or crash the client.
        } finally {
            matrices.pop();
        }
    }

    private static void renderOrbitShards(MatrixStack matrices, VertexConsumer vertices, float age,
                                           float r, float g, float b, int light) {
        for (int i = 0; i < 4; i++) {
            double angle = age * 0.055 + Math.PI * 0.5 * i;
            double x = Math.cos(angle) * 0.58;
            double z = Math.sin(angle) * 0.58;
            double y = 0.32 + Math.sin(age * 0.09f + i * 1.4f) * 0.12;
            matrices.push();
            matrices.translate(x, y, z);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 2.2f + i * 90.0f));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(45.0f));
            float shade = 0.82f + (i % 2) * 0.16f;
            cube(matrices, vertices, -0.055, -0.11, -0.045, 0.055, 0.11, 0.045,
                    r * shade, g * shade, b * shade, 0.96f, light);
            cube(matrices, vertices, -0.085, -0.025, -0.065, 0.085, 0.025, 0.065,
                    0.72f, 0.88f, 1.0f, 0.82f, light);
            matrices.pop();
        }
    }

    private static void renderWing(MatrixStack matrices, VertexConsumer vertices, int side, float age,
                                   float r, float g, float b, int light) {
        matrices.push();
        try {
            matrices.translate(side * 0.13, 0.10, 0.035);
            float flap = (float) Math.sin(age * 0.11f) * 9.0f;
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * flap));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-side * (10.0f + flap * 0.25f)));
            cube(matrices, vertices, -0.045, -0.08, -0.035, 0.045, 0.30, 0.035, r * 0.48f, g * 0.48f, b * 0.62f, 1.0f, light);
            for (int i = 0; i < 9; i++) {
                matrices.push();
                try {
                    float t = i / 8.0f;
                    float spread = (i - 4) * 0.073f;
                    float length = 0.29f + (float)Math.sin(t * Math.PI) * 0.16f;
                    matrices.translate(spread, 0.12f + t * 0.045f, -0.025f - t * 0.006f);
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-side * (20.0f + i * 5.2f)));
                    float shade = 0.72f + t * 0.25f;
                    cube(matrices, vertices, -0.026, -0.025, -0.012, 0.026, length, 0.012, Math.min(1.0f, r * shade + 0.08f), Math.min(1.0f, g * shade + 0.08f), Math.min(1.0f, b * shade + 0.12f), 1.0f, light);
                    cube(matrices, vertices, -0.012, 0.015, 0.013, 0.012, length * 0.78, 0.019, Math.min(1.0f, r + 0.22f), Math.min(1.0f, g + 0.22f), Math.min(1.0f, b + 0.22f), 1.0f, light);
                } finally { matrices.pop(); }
            }
        } finally { matrices.pop(); }
    }

    private static void renderHalo(MatrixStack matrices, VertexConsumer vertices, float age,
                                   float r, float g, float b, int light) {
        double rotation = age * 0.025;
        double radius = 0.34;
        for (int i = 0; i < 16; i++) {
            double angle = rotation + Math.PI * 2.0 * i / 16.0;
            double x = Math.cos(angle) * radius;
            double z = Math.sin(angle) * radius;
            float pulse = 0.82f + (float) Math.sin(age * 0.08f + i * 0.5f) * 0.12f;
            cube(matrices, vertices, x - 0.045, 0.78, z - 0.035, x + 0.045, 0.815, z + 0.035,
                    r * pulse, g * pulse, b * pulse, 0.98f, light);
        }
    }

    private static void renderPet(MatrixStack matrices, VertexConsumer vertices, float age,
                                  float r, float g, float b, float sr, float sg, float sb, int light) {
        matrices.push();
        double bob = Math.sin(age * 0.10f) * 0.055;
        double orbit = Math.sin(age * 0.035f) * 0.08;
        matrices.translate(0.62 + orbit, 0.42 + bob, 0.04);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 1.4f));
        cube(matrices, vertices, -0.105, -0.10, -0.08, 0.105, 0.10, 0.08,
                r, g, b, 1.0f, light);
        cube(matrices, vertices, -0.075, 0.075, -0.075, 0.075, 0.21, 0.075,
                sr, sg, sb, 1.0f, light);
        cube(matrices, vertices, -0.052, 0.13, 0.075, -0.022, 0.16, 0.092,
                0.10f, 0.12f, 0.18f, 1.0f, light);
        cube(matrices, vertices, 0.022, 0.13, 0.075, 0.052, 0.16, 0.092,
                0.10f, 0.12f, 0.18f, 1.0f, light);
        cube(matrices, vertices, -0.16, -0.025, -0.025, -0.105, 0.025, 0.025,
                sr, sg, sb, 0.9f, light);
        cube(matrices, vertices, 0.105, -0.025, -0.025, 0.16, 0.025, 0.025,
                sr, sg, sb, 0.9f, light);
        matrices.pop();
    }

    private static void cube(MatrixStack matrices, VertexConsumer vertices,
                             double minX, double minY, double minZ,
                             double maxX, double maxY, double maxZ,
                             float r, float g, float b, float alpha, int light) {
        VertexRendering.drawFilledBox(matrices, vertices,
                minX, minY, minZ, maxX, maxY, maxZ, r, g, b, alpha);
    }
}
