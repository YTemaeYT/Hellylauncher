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
            float flap = (float) Math.sin(age * 0.11f) * 11.0f;
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * flap));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-side * (9.0f + flap * 0.24f)));
            // Main curved silhouette, built from shaded polygon plates rather than block feathers.
            meshFeather(matrices, vertices, -0.035f, -0.08f, 0.30f, 0.085f, r*0.52f, g*0.52f, b*0.66f, light);
            for (int i = 0; i < 9; i++) {
                matrices.push();
                try {
                    float t = i / 8.0f;
                    float spread = (i - 4) * 0.073f;
                    float length = 0.28f + (float)Math.sin(t * Math.PI) * 0.20f;
                    matrices.translate(spread, 0.10f + t * 0.055f, -0.025f - t * 0.006f);
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-side * (17.0f + i * 5.4f)));
                    float shade = 0.70f + t * 0.28f;
                    meshFeather(matrices, vertices, 0.0f, 0.0f, length, 0.052f,
                            Math.min(1.0f, r*shade + 0.08f), Math.min(1.0f, g*shade + 0.08f),
                            Math.min(1.0f, b*shade + 0.12f), light);
                    // Bright central vane gives each feather a colored, polished ridge.
                    meshRibbon(matrices, vertices, -0.004f, 0.035f, 0.0f, length*0.78f,
                            Math.min(1.0f,r+0.24f), Math.min(1.0f,g+0.24f), Math.min(1.0f,b+0.24f), light);
                } finally { matrices.pop(); }
            }
        } finally { matrices.pop(); }
    }

    private static void meshFeather(MatrixStack matrices, VertexConsumer out, float x, float y, float length, float halfWidth,
                                    float r, float g, float b, int light) {
        var e = matrices.peek();
        float z = 0.0f;
        // Faceted feather silhouette: three shaded triangular faces form a tapered vane.
        quad(out,e,x-halfWidth,y,z,x,y+length,z,x+halfWidth,y,z,r*0.78f,g*0.78f,b*0.82f);
        quad(out,e,x-halfWidth,y,z,x,y+length*0.58f,z-0.012f,x,y+length,z,r,g,b);
        quad(out,e,x+halfWidth,y,z,x,y+length,z,x,y+length*0.58f,z-0.012f,r*0.88f,g*0.88f,b);
        // Thin back face adds depth and keeps the silhouette visible from either side.
        quad(out,e,x+halfWidth,y,z+0.018f,x,y+length,z+0.018f,x-halfWidth,y,z+0.018f,r*0.62f,g*0.62f,b*0.72f);
    }

    private static void meshRibbon(MatrixStack matrices, VertexConsumer out, float x, float y, float z, float length,
                                   float r, float g, float b, int light) {
        var e = matrices.peek();
        quad(out,e,x-0.006f,y,z+0.014f,x,y+length,z+0.018f,x+0.006f,y,z+0.014f,r,g,b);
    }

    private static void quad(VertexConsumer out, net.minecraft.client.util.math.MatrixStack.Entry e,
                             float x1,float y1,float z1,float x2,float y2,float z2,float x3,float y3,float z3,
                             float r,float g,float b) {
        out.vertex(e,x1,y1,z1).color(r,g,b,1.0f);
        out.vertex(e,x2,y2,z2).color(r,g,b,1.0f);
        out.vertex(e,x3,y3,z3).color(r,g,b,1.0f);
        out.vertex(e,x1,y1,z1).color(r,g,b,1.0f);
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
        try {
            double bob = Math.sin(age * 0.10f) * 0.045;
            double orbit = Math.sin(age * 0.035f) * 0.08;
            matrices.translate(0.62 + orbit, 0.42 + bob, 0.04);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 1.4f));

            // A small dragon familiar: layered body, chest plate, articulated head and limbs.
            cube(matrices, vertices, -0.115, -0.105, -0.105, 0.115, 0.075, 0.105,
                    r * 0.82f, g * 0.82f, b * 0.90f, 1.0f, light);
            cube(matrices, vertices, -0.078, -0.075, 0.092, 0.078, 0.045, 0.119,
                    sr, sg, sb, 1.0f, light);
            cube(matrices, vertices, -0.083, 0.035, 0.025, 0.083, 0.205, 0.145,
                    r, g, b, 1.0f, light);
            // Brow, muzzle and cheek plates make the face readable at game distance.
            cube(matrices, vertices, -0.092, 0.115, 0.125, 0.092, 0.205, 0.19,
                    sr * 0.92f, sg * 0.94f, sb, 1.0f, light);
            cube(matrices, vertices, -0.055, 0.085, 0.181, 0.055, 0.13, 0.226,
                    0.78f, 0.88f, 1.0f, 1.0f, light);
            cube(matrices, vertices, -0.072, 0.145, 0.188, -0.035, 0.178, 0.201,
                    0.035f, 0.045f, 0.075f, 1.0f, light);
            cube(matrices, vertices, 0.035, 0.145, 0.188, 0.072, 0.178, 0.201,
                    0.035f, 0.045f, 0.075f, 1.0f, light);
            cube(matrices, vertices, -0.078, 0.19, 0.12, -0.045, 0.275, 0.15,
                    0.92f, 0.78f, 0.48f, 1.0f, light);
            cube(matrices, vertices, 0.045, 0.19, 0.12, 0.078, 0.275, 0.15,
                    0.92f, 0.78f, 0.48f, 1.0f, light);

            // Four short legs with bright claws.
            for (int side : new int[]{-1, 1}) {
                for (int front : new int[]{-1, 1}) {
                    double x = side * 0.073;
                    double z = front * 0.064;
                    cube(matrices, vertices, x - 0.026, -0.16, z - 0.026, x + 0.026, -0.055, z + 0.026,
                            r * 0.72f, g * 0.76f, b * 0.86f, 1.0f, light);
                    cube(matrices, vertices, x - 0.024, -0.17, z + 0.012, x + 0.024, -0.145, z + 0.045,
                            0.82f, 0.91f, 1.0f, 1.0f, light);
                }
            }

            // Twin swept-back fins and a segmented, curled tail.
            cube(matrices, vertices, -0.205, 0.005, -0.055, -0.105, 0.12, 0.005,
                    r * 0.68f, g * 0.72f, b * 0.90f, 1.0f, light);
            cube(matrices, vertices, 0.105, 0.005, -0.055, 0.205, 0.12, 0.005,
                    r * 0.68f, g * 0.72f, b * 0.90f, 1.0f, light);
            cube(matrices, vertices, -0.035, -0.065, -0.19, 0.035, 0.005, -0.09,
                    r * 0.78f, g * 0.82f, b, 1.0f, light);
            cube(matrices, vertices, -0.025, -0.015, -0.255, 0.025, 0.035, -0.17,
                    sr, sg, sb, 1.0f, light);
            cube(matrices, vertices, -0.055, 0.015, -0.285, 0.055, 0.045, -0.245,
                    0.92f, 0.78f, 0.48f, 1.0f, light);

            // Small glowing crest and dorsal scales.
            for (int i = 0; i < 3; i++) {
                double z = -0.045 + i * 0.065;
                cube(matrices, vertices, -0.018, 0.075, z, 0.018, 0.13, z + 0.035,
                        Math.min(1.0f, r + 0.22f), Math.min(1.0f, g + 0.22f),
                        Math.min(1.0f, b + 0.22f), 1.0f, light);
            }
        } finally {
            matrices.pop();
        }
    }

    private static void cube(MatrixStack matrices, VertexConsumer vertices,
                             double minX, double minY, double minZ,
                             double maxX, double maxY, double maxZ,
                             float r, float g, float b, float alpha, int light) {
        VertexRendering.drawFilledBox(matrices, vertices,
                minX, minY, minZ, maxX, maxY, maxZ, r, g, b, alpha);
    }
}
