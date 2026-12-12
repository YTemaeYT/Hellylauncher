package ru.helly.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class HellyVisualsClient implements ClientModInitializer {
    public static boolean hudEnabled = true;
    public static boolean coordinatesEnabled = true;
    public static boolean compassEnabled = true;
    public static boolean betterNearEnabled = true;
    public static boolean freelookEnabled = false;
    public static boolean zoomEnabled = true;
    public static boolean fullbrightEnabled = false;
    public static boolean itemAnimationEnabled = false;
    private static double savedGamma = 1.0;
    private static boolean gammaCaptured;
    public static float zoomCurrent = 1.0f;
    private static final float ZOOM_FACTOR = 0.18f;
    public static float freelookYaw;
    public static float freelookPitch;
    public static boolean armorHudEnabled = true;
    public static boolean saturationEnabled = false;
    public static boolean pingHudEnabled = true;
    public static boolean biomeHudEnabled = false;
    public static boolean keystrokesEnabled = false;
    public static boolean trailFxEnabled = false;
    public static boolean orbitCrystalsEnabled = false;
    public static boolean wingsFxEnabled = false;
    public static boolean haloFxEnabled = false;
    public static boolean petCompanionEnabled = false;
    public static boolean worldParticlesEnabled = false;
    public static boolean starfallEnabled = false;
    public static boolean portalFxEnabled = false;
    public static boolean totemFxEnabled = false;
    public static boolean enchantFxEnabled = false;
    public static boolean crystalHeldEnabled = false;
    public static boolean dropFxEnabled = false;
    public static boolean rareItemGlowEnabled = false;
    public static boolean auroraEnabled = false;
    public static boolean magicAtmosphereEnabled = false;
    public static boolean rainFxEnabled = false;
    public static boolean skyStarsEnabled = false;
    public static boolean landingFxEnabled = false;
    public static boolean waterFxEnabled = false;
    public static boolean movementDustEnabled = false;
    public static boolean worldClockEnabled = false;
    public static boolean speedometerEnabled = false;
    public static boolean dayCounterEnabled = false;
    public static boolean potionHudEnabled = false;
    public static boolean heldItemHudEnabled = false;
    public static boolean targetHudEnabled = false;
    public static boolean healthHudEnabled = false;
    public static boolean foodHudEnabled = false;
    public static boolean experienceHudEnabled = false;
    public static boolean totemCounterEnabled = false;
    public static boolean pearlCounterEnabled = false;
    public static boolean goldenAppleCounterEnabled = false;
    public static boolean dimensionHudEnabled = false;
    public static boolean fpsGraphEnabled = false;
    private static final int[] fpsHistory = new int[48];
    private static int fpsHistoryIndex;
    private static int fpsHistoryTick;
    private static boolean wasOnGround = true;
    private static int fxTick;
    private static double lastX, lastY, lastZ;
    private static boolean hasLastPosition;
    public static final int nearRange = 300;
    public static int theme = 0;
    public static int hudX = 10;
    public static int hudY = 10;
    public static int hudPreset = 0;
    public static float hudScale = 1.0f;
    public static boolean customHandEnabled = false;
    public static float handOffsetX = 0.0f;
    public static float handOffsetY = 0.0f;
    public static float handOffsetZ = 0.0f;
    public static float handScale = 1.0f;
    public static float handRotation = 0.0f;
    public static final int[] THEMES = {0xFFAA75FF, 0xFF55D6FF, 0xFFFFB45E, 0xFF75E0B0};

    private static boolean wasRightShiftDown;
    private static boolean wasKDown;
    private static boolean wasGDown;

    @Override
    public void onInitializeClient() {
        loadConfig();
        HudLayout.load();
    }

    private static Path configPath() {
        return MinecraftClient.getInstance().runDirectory.toPath().resolve("config").resolve("hellyvisuals.properties");
    }

    public static void loadConfig() {
        Properties p = new Properties();
        Path path = configPath();
        if (!Files.isRegularFile(path)) return;
        try (InputStream in = Files.newInputStream(path)) {
            p.load(in);
            hudEnabled = Boolean.parseBoolean(p.getProperty("hud", "true"));
            coordinatesEnabled = Boolean.parseBoolean(p.getProperty("coordinates", "true"));
            compassEnabled = Boolean.parseBoolean(p.getProperty("compass", "true"));
            betterNearEnabled = Boolean.parseBoolean(p.getProperty("betterNear", "true"));
            zoomEnabled = Boolean.parseBoolean(p.getProperty("zoomEnabled", "true"));
            fullbrightEnabled = Boolean.parseBoolean(p.getProperty("fullbrightEnabled", "false"));
            itemAnimationEnabled = Boolean.parseBoolean(p.getProperty("itemAnimationEnabled", "false"));
            armorHudEnabled = Boolean.parseBoolean(p.getProperty("armorHud", "true"));
            saturationEnabled = Boolean.parseBoolean(p.getProperty("saturation", "false"));
            pingHudEnabled = Boolean.parseBoolean(p.getProperty("pingHud", "true"));
            biomeHudEnabled = Boolean.parseBoolean(p.getProperty("biomeHud", "false"));
            keystrokesEnabled = Boolean.parseBoolean(p.getProperty("keystrokes", "false"));
            trailFxEnabled = Boolean.parseBoolean(p.getProperty("trailFx", "false"));
            orbitCrystalsEnabled = Boolean.parseBoolean(p.getProperty("orbitCrystals", "false"));
            wingsFxEnabled = Boolean.parseBoolean(p.getProperty("wingsFx", "false"));
            haloFxEnabled = Boolean.parseBoolean(p.getProperty("haloFx", "false"));
            petCompanionEnabled = Boolean.parseBoolean(p.getProperty("petCompanion", "false"));
            worldParticlesEnabled = Boolean.parseBoolean(p.getProperty("worldParticles", "false"));
            starfallEnabled = Boolean.parseBoolean(p.getProperty("starfall", "false"));
            portalFxEnabled = Boolean.parseBoolean(p.getProperty("portalFx", "false"));
            totemFxEnabled = Boolean.parseBoolean(p.getProperty("totemFx", "false"));
            enchantFxEnabled = Boolean.parseBoolean(p.getProperty("enchantFx", "false"));
            crystalHeldEnabled = Boolean.parseBoolean(p.getProperty("crystalHeld", "false"));
            dropFxEnabled = Boolean.parseBoolean(p.getProperty("dropFx", "false"));
            rareItemGlowEnabled = Boolean.parseBoolean(p.getProperty("rareItemGlow", "false"));
            auroraEnabled = Boolean.parseBoolean(p.getProperty("aurora", "false"));
            magicAtmosphereEnabled = Boolean.parseBoolean(p.getProperty("magicAtmosphere", "false"));
            rainFxEnabled = Boolean.parseBoolean(p.getProperty("rainFx", "false"));
            skyStarsEnabled = Boolean.parseBoolean(p.getProperty("skyStars", "false"));
            landingFxEnabled = Boolean.parseBoolean(p.getProperty("landingFx", "false"));
            waterFxEnabled = Boolean.parseBoolean(p.getProperty("waterFx", "false"));
            movementDustEnabled = Boolean.parseBoolean(p.getProperty("movementDust", "false"));
            worldClockEnabled = Boolean.parseBoolean(p.getProperty("worldClock", "false"));
            speedometerEnabled = Boolean.parseBoolean(p.getProperty("speedometer", "false"));
            dayCounterEnabled = Boolean.parseBoolean(p.getProperty("dayCounter", "false"));
            potionHudEnabled = Boolean.parseBoolean(p.getProperty("potionHud", "false"));
            heldItemHudEnabled = Boolean.parseBoolean(p.getProperty("heldItemHud", "false"));
            targetHudEnabled = Boolean.parseBoolean(p.getProperty("targetHud", "false"));
            healthHudEnabled = Boolean.parseBoolean(p.getProperty("healthHud", "false"));
            foodHudEnabled = Boolean.parseBoolean(p.getProperty("foodHud", "false"));
            experienceHudEnabled = Boolean.parseBoolean(p.getProperty("experienceHud", "false"));
            totemCounterEnabled = Boolean.parseBoolean(p.getProperty("totemCounter", "false"));
            pearlCounterEnabled = Boolean.parseBoolean(p.getProperty("pearlCounter", "false"));
            goldenAppleCounterEnabled = Boolean.parseBoolean(p.getProperty("goldenAppleCounter", "false"));
            dimensionHudEnabled = Boolean.parseBoolean(p.getProperty("dimensionHud", "false"));
            fpsGraphEnabled = Boolean.parseBoolean(p.getProperty("fpsGraph", "false"));
            theme = Math.floorMod(Integer.parseInt(p.getProperty("theme", "0")), THEMES.length);
            hudX = Integer.parseInt(p.getProperty("hudX", "10"));
            hudY = Integer.parseInt(p.getProperty("hudY", "10"));
            hudPreset = Math.floorMod(Integer.parseInt(p.getProperty("hudPreset", "0")), 3);
            hudScale = Math.max(0.65f, Math.min(1.6f, Float.parseFloat(p.getProperty("hudScale", "1.0"))));
            customHandEnabled = Boolean.parseBoolean(p.getProperty("customHandEnabled", "false"));
            handOffsetX = clamp(Float.parseFloat(p.getProperty("handOffsetX", "0")), -1.0f, 1.0f);
            handOffsetY = clamp(Float.parseFloat(p.getProperty("handOffsetY", "0")), -1.0f, 1.0f);
            handOffsetZ = clamp(Float.parseFloat(p.getProperty("handOffsetZ", "0")), -1.0f, 1.0f);
            handScale = clamp(Float.parseFloat(p.getProperty("handScale", "1")), 0.5f, 1.5f);
            handRotation = clamp(Float.parseFloat(p.getProperty("handRotation", "0")), -180.0f, 180.0f);
        } catch (IOException | NumberFormatException ignored) {
            // Invalid config falls back to defaults instead of crashing the client.
        }
    }

    public static void saveConfig() {
        Properties p = new Properties();
        p.setProperty("hud", Boolean.toString(hudEnabled));
        p.setProperty("coordinates", Boolean.toString(coordinatesEnabled));
        p.setProperty("compass", Boolean.toString(compassEnabled));
        p.setProperty("betterNear", Boolean.toString(betterNearEnabled));
        p.setProperty("zoomEnabled", Boolean.toString(zoomEnabled));
        p.setProperty("fullbrightEnabled", Boolean.toString(fullbrightEnabled));
        p.setProperty("itemAnimationEnabled", Boolean.toString(itemAnimationEnabled));
        p.setProperty("armorHud", Boolean.toString(armorHudEnabled));
        p.setProperty("saturation", Boolean.toString(saturationEnabled));
        p.setProperty("pingHud", Boolean.toString(pingHudEnabled));
        p.setProperty("biomeHud", Boolean.toString(biomeHudEnabled));
        p.setProperty("keystrokes", Boolean.toString(keystrokesEnabled));
        p.setProperty("trailFx", Boolean.toString(trailFxEnabled));
        p.setProperty("orbitCrystals", Boolean.toString(orbitCrystalsEnabled));
        p.setProperty("wingsFx", Boolean.toString(wingsFxEnabled));
        p.setProperty("haloFx", Boolean.toString(haloFxEnabled));
        p.setProperty("petCompanion", Boolean.toString(petCompanionEnabled));
        p.setProperty("worldParticles", Boolean.toString(worldParticlesEnabled));
        p.setProperty("starfall", Boolean.toString(starfallEnabled));
        p.setProperty("portalFx", Boolean.toString(portalFxEnabled));
        p.setProperty("totemFx", Boolean.toString(totemFxEnabled));
        p.setProperty("enchantFx", Boolean.toString(enchantFxEnabled));
        p.setProperty("crystalHeld", Boolean.toString(crystalHeldEnabled));
        p.setProperty("dropFx", Boolean.toString(dropFxEnabled));
        p.setProperty("rareItemGlow", Boolean.toString(rareItemGlowEnabled));
        p.setProperty("aurora", Boolean.toString(auroraEnabled));
        p.setProperty("magicAtmosphere", Boolean.toString(magicAtmosphereEnabled));
        p.setProperty("rainFx", Boolean.toString(rainFxEnabled));
        p.setProperty("skyStars", Boolean.toString(skyStarsEnabled));
        p.setProperty("landingFx", Boolean.toString(landingFxEnabled));
        p.setProperty("waterFx", Boolean.toString(waterFxEnabled));
        p.setProperty("movementDust", Boolean.toString(movementDustEnabled));
        p.setProperty("worldClock", Boolean.toString(worldClockEnabled));
        p.setProperty("speedometer", Boolean.toString(speedometerEnabled));
        p.setProperty("dayCounter", Boolean.toString(dayCounterEnabled));
        p.setProperty("potionHud", Boolean.toString(potionHudEnabled));
        p.setProperty("heldItemHud", Boolean.toString(heldItemHudEnabled));
        p.setProperty("targetHud", Boolean.toString(targetHudEnabled));
        p.setProperty("healthHud", Boolean.toString(healthHudEnabled));
        p.setProperty("foodHud", Boolean.toString(foodHudEnabled));
        p.setProperty("experienceHud", Boolean.toString(experienceHudEnabled));
        p.setProperty("totemCounter", Boolean.toString(totemCounterEnabled));
        p.setProperty("pearlCounter", Boolean.toString(pearlCounterEnabled));
        p.setProperty("goldenAppleCounter", Boolean.toString(goldenAppleCounterEnabled));
        p.setProperty("dimensionHud", Boolean.toString(dimensionHudEnabled));
        p.setProperty("fpsGraph", Boolean.toString(fpsGraphEnabled));
        p.setProperty("theme", Integer.toString(theme));
        p.setProperty("hudX", Integer.toString(hudX));
        p.setProperty("hudY", Integer.toString(hudY));
        p.setProperty("hudPreset", Integer.toString(hudPreset));
        p.setProperty("hudScale", Float.toString(hudScale));
        p.setProperty("customHandEnabled", Boolean.toString(customHandEnabled));
        p.setProperty("handOffsetX", Float.toString(handOffsetX));
        p.setProperty("handOffsetY", Float.toString(handOffsetY));
        p.setProperty("handOffsetZ", Float.toString(handOffsetZ));
        p.setProperty("handScale", Float.toString(handScale));
        p.setProperty("handRotation", Float.toString(handRotation));
        Path path = configPath();
        try {
            Files.createDirectories(path.getParent());
            try (OutputStream out = Files.newOutputStream(path)) {
                p.store(out, "HellyVisuals settings");
            }
        } catch (IOException ignored) {
            // Config saving is optional and must never crash Minecraft.
        }
    }

    public static void onClientTick(MinecraftClient client) {
        if (client == null || client.getWindow() == null) return;
        long handle = client.getWindow().getHandle();
        boolean shiftDown = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        boolean kDown = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_K) == GLFW.GLFW_PRESS;
        boolean gDown = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_G) == GLFW.GLFW_PRESS;
        if (gDown && !wasGDown && client.player != null) toggleFreelook(client);
        if (freelookEnabled && (client.player == null || client.world == null)) freelookEnabled = false;
        tickVisualEffects(client);
        if (fullbrightEnabled) {
            if (!gammaCaptured) { savedGamma = client.options.getGamma().getValue(); gammaCaptured = true; }
            client.options.getGamma().setValue(16.0);
        } else if (gammaCaptured) {
            client.options.getGamma().setValue(savedGamma);
            gammaCaptured = false;
        }
        float zoomTarget = zoomEnabled && GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_C) == GLFW.GLFW_PRESS ? ZOOM_FACTOR : 1.0f;
        zoomCurrent += (zoomTarget - zoomCurrent) * 0.38f;
        if (Math.abs(zoomTarget - zoomCurrent) < 0.002f) zoomCurrent = zoomTarget;
        if (client.player != null && ++fpsHistoryTick % 5 == 0) {
            fpsHistory[fpsHistoryIndex] = Math.max(0, client.getCurrentFps());
            fpsHistoryIndex = (fpsHistoryIndex + 1) % fpsHistory.length;
        }

        if (shiftDown && !wasRightShiftDown && client.currentScreen == null) {
            client.setScreen(new HellyVisualsScreen());
        }
        if (kDown && !wasKDown) {
            // Fixed 300-block radius; K toggles the nearby-player panel.
            betterNearEnabled = !betterNearEnabled;
            saveConfig();
        }
        wasRightShiftDown = shiftDown;
        wasKDown = kDown;
        wasGDown = gDown;
    }


    private static void tickVisualEffects(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            hasLastPosition = false;
            return;
        }
        fxTick++;
        var player = client.player;
        double px = player.getX(), py = player.getY(), pz = player.getZ();
        double dx = px - lastX, dy = py - lastY, dz = pz - lastZ;
        boolean moving = hasLastPosition && (dx * dx + dy * dy + dz * dz) > 0.0025;
        boolean onGround = player.isOnGround();
        if (landingFxEnabled && onGround && !wasOnGround && fxTick % 2 == 0) {
            for (int i = 0; i < 10; i++) {
                double a = Math.PI * 2.0 * i / 10.0;
                client.world.addParticle(ParticleTypes.CLOUD, px + Math.cos(a) * 0.55, py + 0.08, pz + Math.sin(a) * 0.55,
                        Math.cos(a) * 0.035, 0.015, Math.sin(a) * 0.035);
            }
        }
        wasOnGround = onGround;
        if (waterFxEnabled && player.isTouchingWater() && moving && fxTick % 4 == 0) {
            client.world.addParticle(ParticleTypes.BUBBLE, px, py + 0.25, pz, 0, 0.025, 0);
            client.world.addParticle(ParticleTypes.SPLASH, px, py + 0.05, pz, dx * 0.5, 0.01, dz * 0.5);
        }
        if (movementDustEnabled && moving && onGround && !player.isTouchingWater() && fxTick % 5 == 0) {
            client.world.addParticle(ParticleTypes.CLOUD, px, py + 0.06, pz, -dx * 0.7, 0.008, -dz * 0.7);
        }
        if (trailFxEnabled && moving && fxTick % 3 == 0) {
            client.world.addParticle(ParticleTypes.SOUL_FIRE_FLAME, px, py + 0.12, pz, 0.0, 0.015, 0.0);
            client.world.addParticle(ParticleTypes.END_ROD, px, py + 0.35, pz, 0.0, 0.008, 0.0);
        }
        if (orbitCrystalsEnabled && fxTick % 4 == 0) {
            double angle = fxTick * 0.12;
            for (int i = 0; i < 4; i++) {
                double a = angle + (Math.PI * 2.0 * i / 4.0);
                double ox = Math.cos(a) * 0.82;
                double oz = Math.sin(a) * 0.82;
                double oy = 0.65 + Math.sin(angle * 1.7 + i) * 0.22;
                client.world.addParticle(ParticleTypes.END_ROD, px + ox, py + oy, pz + oz, 0.0, 0.012, 0.0);
                client.world.addParticle(ParticleTypes.PORTAL, px + ox, py + oy, pz + oz, 0.0, 0.01, 0.0);
            }
        }

        float yaw = (float) Math.toRadians(player.getYaw());
        double backX = Math.sin(yaw), backZ = -Math.cos(yaw);
        double sideX = Math.cos(yaw), sideZ = Math.sin(yaw);
        if (wingsFxEnabled && fxTick % 3 == 0) {
            for (int side = -1; side <= 1; side += 2) {
                for (int point = 0; point < 5; point++) {
                    double spread = 0.22 + point * 0.19;
                    double lift = 1.15 + Math.sin(point * 0.55) * 0.28;
                    client.world.addParticle(ParticleTypes.END_ROD,
                            px + backX * 0.34 + sideX * spread * side,
                            py + lift, pz + backZ * 0.34 + sideZ * spread * side, 0, 0.008, 0);
                }
            }
        }
        if (haloFxEnabled && fxTick % 3 == 0) {
            for (int i = 0; i < 12; i++) {
                double angle = fxTick * 0.035 + Math.PI * 2 * i / 12.0;
                client.world.addParticle(ParticleTypes.WAX_ON,
                        px + Math.cos(angle) * 0.38, py + 2.18,
                        pz + Math.sin(angle) * 0.38, 0, 0.002, 0);
            }
        }
        if (worldParticlesEnabled && fxTick % 8 == 0) {
            double ox = (Math.random() - 0.5) * 9.0;
            double oz = (Math.random() - 0.5) * 9.0;
            client.world.addParticle(ParticleTypes.HAPPY_VILLAGER, px + ox, py + 0.4 + Math.random() * 1.8, pz + oz, 0, 0.006, 0);
            client.world.addParticle(ParticleTypes.COMPOSTER, px - ox, py + 0.3 + Math.random() * 1.5, pz - oz, 0, 0.008, 0);
        }
        if (starfallEnabled && fxTick % 12 == 0) {
            double sx = px + (Math.random() - 0.5) * 18.0;
            double sz = pz + (Math.random() - 0.5) * 18.0;
            double sy = py + 8.0 + Math.random() * 7.0;
            client.world.addParticle(ParticleTypes.END_ROD, sx, sy, sz, 0.0, -0.22, 0.0);
            client.world.addParticle(ParticleTypes.FIREWORK, sx, sy - 0.2, sz, 0.0, -0.18, 0.0);
        }
        if (portalFxEnabled && fxTick % 4 == 0) {
            double angle = fxTick * 0.09;
            for (int i = 0; i < 6; i++) {
                double a = angle + Math.PI * 2.0 * i / 6.0;
                client.world.addParticle(ParticleTypes.PORTAL, px + Math.cos(a) * 0.72, py + 0.55 + Math.sin(a * 2) * 0.25, pz + Math.sin(a) * 0.72, 0, 0.025, 0);
            }
        }
        if (totemFxEnabled && fxTick % 16 == 0) {
            client.world.addParticle(ParticleTypes.TOTEM_OF_UNDYING, px, py + 1.0, pz, 0, 0.08, 0);
        }
        if (enchantFxEnabled && fxTick % 6 == 0) {
            for (int i = 0; i < 4; i++) {
                double a = fxTick * 0.07 + Math.PI * 2.0 * i / 4.0;
                client.world.addParticle(ParticleTypes.ENCHANT, px + Math.cos(a) * 0.55, py + 0.9 + (i % 2) * 0.45, pz + Math.sin(a) * 0.55, 0, 0.04, 0);
            }
        }
        if (auroraEnabled && fxTick % 5 == 0) {
            double phase = fxTick * 0.025;
            for (int i = 0; i < 8; i++) {
                double a = phase + Math.PI * 2.0 * i / 8.0;
                double radius = 5.0 + Math.sin(phase + i * 0.7) * 1.2;
                double height = 5.0 + Math.sin(phase * 1.4 + i) * 0.8;
                client.world.addParticle(ParticleTypes.END_ROD, px + Math.cos(a) * radius, py + height, pz + Math.sin(a) * radius, 0, -0.008, 0);
            }
        }
        if (magicAtmosphereEnabled && fxTick % 7 == 0) {
            double a = fxTick * 0.04;
            double radius = 2.2 + Math.sin(a * 1.8) * 0.4;
            client.world.addParticle(ParticleTypes.WAX_ON, px + Math.cos(a) * radius, py + 1.2 + Math.sin(a * 2.0) * 0.7, pz + Math.sin(a) * radius, 0, 0.012, 0);
            client.world.addParticle(ParticleTypes.ENCHANT, px - Math.cos(a) * radius, py + 0.7 + Math.cos(a * 1.7) * 0.5, pz - Math.sin(a) * radius, 0, 0.018, 0);
        }
        if (rainFxEnabled && client.world.isRaining() && fxTick % 3 == 0) {
            for (int i = 0; i < 3; i++) {
                double rx = px + (Math.random() - 0.5) * 8.0;
                double rz = pz + (Math.random() - 0.5) * 8.0;
                client.world.addParticle(ParticleTypes.DRIPPING_WATER, rx, py + 5.0 + Math.random() * 3.0, rz, 0, -0.12, 0);
            }
        }
        if (skyStarsEnabled && fxTick % 10 == 0) {
            double sx = px + (Math.random() - 0.5) * 16.0;
            double sz = pz + (Math.random() - 0.5) * 16.0;
            client.world.addParticle(ParticleTypes.END_ROD, sx, py + 10.0 + Math.random() * 3.0, sz, 0, 0.002, 0);
        }
        ItemStack held = player.getMainHandStack();
        if (crystalHeldEnabled && held.isOf(Items.END_CRYSTAL) && fxTick % 4 == 0) {
            double angle = fxTick * 0.13;
            for (int i = 0; i < 5; i++) {
                double a = angle + Math.PI * 2.0 * i / 5.0;
                client.world.addParticle(ParticleTypes.END_ROD, px + Math.cos(a) * 0.48, py + 1.0 + Math.sin(angle + i) * 0.22, pz + Math.sin(a) * 0.48, 0, 0.018, 0);
            }
        }
        if (rareItemGlowEnabled && !held.isEmpty() && held.hasGlint() && fxTick % 5 == 0) {
            client.world.addParticle(ParticleTypes.WAX_ON, px + (Math.random() - 0.5) * 0.7, py + 1.0 + Math.random() * 0.7, pz + (Math.random() - 0.5) * 0.7, 0, 0.025, 0);
        }
        if (dropFxEnabled && fxTick % 8 == 0) {
            var box = player.getBoundingBox().expand(12.0);
            for (ItemEntity dropped : client.world.getEntitiesByClass(ItemEntity.class, box, entity -> true)) {
                if (dropped.isRemoved() || dropped.getStack().isEmpty()) continue;
                double tx = dropped.getX(), ty = dropped.getY() + 0.25, tz = dropped.getZ();
                client.world.addParticle(dropped.getStack().hasGlint() ? ParticleTypes.END_ROD : ParticleTypes.HAPPY_VILLAGER,
                        tx, ty, tz, 0, 0.025, 0);
            }
        }
        if (petCompanionEnabled && fxTick % 4 == 0) {
            double angle = fxTick * 0.045;
            double petX = px + Math.cos(angle) * 1.15 + sideX * 0.65;
            double petZ = pz + Math.sin(angle) * 1.15 + sideZ * 0.65;
            double petY = py + 0.85 + Math.sin(angle * 2.0) * 0.16;
            client.world.addParticle(ParticleTypes.END_ROD, petX, petY, petZ, 0, 0.01, 0);
            client.world.addParticle(ParticleTypes.PORTAL, petX, petY + 0.12, petZ, 0, 0.01, 0);
        }
        lastX = px; lastY = py; lastZ = pz;
        hasLastPosition = true;
    }


    private static float clamp(float value, float min, float max) { return Math.max(min, Math.min(max, value)); }

    public static void applyHudPreset(int preset) {
        hudPreset = Math.floorMod(preset, 3);
        if (hudPreset == 0) {
            hudEnabled = true; coordinatesEnabled = true; compassEnabled = true;
            armorHudEnabled = true; pingHudEnabled = true; saturationEnabled = false;
            biomeHudEnabled = false; keystrokesEnabled = false;
            worldClockEnabled = false; speedometerEnabled = false; dayCounterEnabled = false;
            hudX = 10; hudY = 10; theme = 0;
        } else if (hudPreset == 1) {
            hudEnabled = true; coordinatesEnabled = true; compassEnabled = true;
            armorHudEnabled = true; pingHudEnabled = true; saturationEnabled = true;
            biomeHudEnabled = true; keystrokesEnabled = true;
            worldClockEnabled = true; speedometerEnabled = true; dayCounterEnabled = false;
            hudX = 10; hudY = 10; theme = 1;
        } else {
            hudEnabled = true; coordinatesEnabled = false; compassEnabled = false;
            armorHudEnabled = false; pingHudEnabled = false; saturationEnabled = false;
            biomeHudEnabled = false; keystrokesEnabled = false;
            worldClockEnabled = false; speedometerEnabled = false; dayCounterEnabled = false;
            hudX = 10; hudY = 10; theme = 3;
        }
        saveConfig();
    }

    public static void toggleFreelook(MinecraftClient client) {
        if (client == null || client.player == null) { freelookEnabled = false; return; }
        freelookEnabled = !freelookEnabled;
        if (freelookEnabled) {
            freelookYaw = client.player.getYaw();
            freelookPitch = client.player.getPitch();
        }
    }

    public static void applyFreelookMouse(double deltaX, double deltaY, MinecraftClient client) {
        if (!freelookEnabled || client == null || client.player == null) return;
        double sensitivity = client.options.getMouseSensitivity().getValue();
        double factor = sensitivity * 0.6 + 0.2;
        double scale = factor * factor * factor * 8.0 * 0.15;
        freelookYaw += (float) (deltaX * scale);
        freelookPitch += (float) (deltaY * scale);
        freelookPitch = Math.max(-90.0f, Math.min(90.0f, freelookPitch));
    }

    public static void renderHud(MinecraftClient client, DrawContext c) {
        if (client.player == null || client.world == null) return;
        int accent = THEMES[Math.floorMod(theme, THEMES.length)];
        int x = hudX, y = hudY;
        if (hudEnabled) HudLayout.draw(c,0,()->{
            c.getMatrices().push();
            c.getMatrices().translate(x * (1.0f - hudScale), y * (1.0f - hudScale), 0);
            c.getMatrices().scale(hudScale, hudScale, 1.0f);
            c.fill(x - 5, y - 5, x + 150, y + 42, HudLayout.panel(0,0x990B0A12));
            c.fill(x - 5, y - 5, x + 150, y - 3, HudLayout.accent(0,accent));
            c.drawTextWithShadow(client.textRenderer, Text.literal("HELLY  /  " + client.getCurrentFps() + " FPS"), x, y, accent);
            if (coordinatesEnabled) c.drawTextWithShadow(client.textRenderer, Text.literal(String.format("X %.1f  Y %.1f  Z %.1f", client.player.getX(), client.player.getY(), client.player.getZ())), x, y + 13, 0xFFE7E3EF);
            if (compassEnabled) {
                float yaw = (client.player.getYaw() % 360 + 360) % 360;
                String[] directions = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
                c.drawTextWithShadow(client.textRenderer, Text.literal("FACING  " + directions[Math.floorMod(Math.round(yaw / 45f), 8)]), x, y + 26, 0xFFE7E3EF);
            }
            c.getMatrices().pop();
        });
        if (betterNearEnabled) HudLayout.draw(c,1,()->renderBetterNear(client,c,HudLayout.accent(1,accent)));
        if (armorHudEnabled) HudLayout.draw(c,2,()->renderArmor(client,c,HudLayout.accent(2,accent)));
        if (pingHudEnabled) HudLayout.draw(c,3,()->renderPing(client,c,HudLayout.accent(3,accent)));
        if (biomeHudEnabled) HudLayout.draw(c,4,()->renderBiome(client,c,HudLayout.accent(4,accent)));
        if (keystrokesEnabled) HudLayout.draw(c,5,()->renderKeystrokes(client,c,HudLayout.accent(5,accent)));
        if (worldClockEnabled) HudLayout.draw(c,6,()->renderWorldClock(client,c,HudLayout.accent(6,accent)));
        if (speedometerEnabled) HudLayout.draw(c,7,()->renderSpeedometer(client,c,HudLayout.accent(7,accent)));
        if (dayCounterEnabled) HudLayout.draw(c,8,()->renderDayCounter(client,c,HudLayout.accent(8,accent)));
        if (potionHudEnabled) HudLayout.draw(c,9,()->renderPotionHud(client,c,HudLayout.accent(9,accent)));
        if (heldItemHudEnabled) HudLayout.draw(c,10,()->renderHeldItemHud(client,c,HudLayout.accent(10,accent)));
        if (targetHudEnabled) HudLayout.draw(c,11,()->renderTargetHud(client,c,HudLayout.accent(11,accent)));
        if (saturationEnabled) HudLayout.draw(c,12,()->{
            float saturation = client.player.getHungerManager().getSaturationLevel();
            c.fill(6,client.getWindow().getScaledHeight()-52,132,client.getWindow().getScaledHeight()-32,HudLayout.panel(12,0xB00B0E16));
            c.drawTextWithShadow(client.textRenderer, Text.literal("SATURATION  " + String.format("%.1f", saturation)),10,client.getWindow().getScaledHeight()-48,HudLayout.accent(12,0xFFFFD18A));
        });
        if (healthHudEnabled) HudLayout.draw(c,13,()->renderHealthHud(client,c,HudLayout.accent(13,accent)));
        if (foodHudEnabled) HudLayout.draw(c,14,()->renderFoodHud(client,c,HudLayout.accent(14,accent)));
        if (experienceHudEnabled) HudLayout.draw(c,15,()->renderExperienceHud(client,c,HudLayout.accent(15,accent)));
        if (totemCounterEnabled) HudLayout.draw(c,16,()->renderItemCounter(client,c,Items.TOTEM_OF_UNDYING,"TOTEMS",HudLayout.accent(16,accent),16));
        if (pearlCounterEnabled) HudLayout.draw(c,17,()->renderItemCounter(client,c,Items.ENDER_PEARL,"PEARLS",HudLayout.accent(17,accent),17));
        if (goldenAppleCounterEnabled) HudLayout.draw(c,18,()->renderItemCounter(client,c,Items.GOLDEN_APPLE,"GOLDEN APPLES",HudLayout.accent(18,accent),18));
        if (dimensionHudEnabled) HudLayout.draw(c,19,()->renderDimensionHud(client,c,HudLayout.accent(19,accent)));
        if (fpsGraphEnabled) HudLayout.draw(c,20,()->renderFpsGraph(client,c,HudLayout.accent(20,accent)));
    }

    private static void renderPotionHud(MinecraftClient client, DrawContext c, int accent) {
        var effects = client.player.getStatusEffects();
        if (effects.isEmpty()) return;
        int x = 10, y = 12;
        int width = 150, height = 8 + Math.min(8, effects.size()) * 14;
        c.fill(x, y, x + width, y + height, HudLayout.panel(9,0xC00B0E16));
        c.fill(x, y, x + width, y + 2, accent);
        c.drawTextWithShadow(client.textRenderer, Text.literal("EFFECTS"), x + 5, y + 5, accent);
        int row = 0;
        for (var effect : effects) {
            if (row >= 8) break;
            String name = effect.getEffectType().value().getName().getString();
            String level = effect.getAmplifier() > 0 ? " " + (effect.getAmplifier() + 1) : "";
            int seconds = Math.max(0, effect.getDuration() / 20);
            String time = String.format("%d:%02d", seconds / 60, seconds % 60);
            c.drawTextWithShadow(client.textRenderer, Text.literal(name + level), x + 5, y + 18 + row * 14, 0xFFE9EDF7);
            int tx = x + width - 5 - client.textRenderer.getWidth(time);
            c.drawTextWithShadow(client.textRenderer, Text.literal(time), tx, y + 18 + row * 14, 0xFFB7C0D0);
            row++;
        }
    }

    private static void renderHeldItemHud(MinecraftClient client, DrawContext c, int accent) {
        ItemStack main = client.player.getMainHandStack();
        ItemStack off = client.player.getOffHandStack();
        int x = 10, y = client.getWindow().getScaledHeight() - 98;
        c.fill(x - 4, y - 4, x + 158, y + 35, HudLayout.panel(10,0xC00B0E16));
        c.fill(x - 4, y - 4, x - 2, y + 35, accent);
        drawItemDurability(client, c, main, x, y, "MAIN");
        drawItemDurability(client, c, off, x, y + 17, "OFF");
    }

    private static void drawItemDurability(MinecraftClient client, DrawContext c, ItemStack stack, int x, int y, String hand) {
        String label = hand + "  " + (stack.isEmpty() ? "Empty" : stack.getName().getString());
        int color = 0xFFE9EDF7;
        if (!stack.isEmpty() && stack.isDamageable()) {
            int remaining = stack.getMaxDamage() - stack.getDamage();
            int percent = Math.round(remaining * 100.0f / Math.max(1, stack.getMaxDamage()));
            label += "  " + percent + "%";
            if (percent <= 20) color = 0xFFFF7777;
            else if (percent <= 50) color = 0xFFFFD18A;
        }
        if (client.textRenderer.getWidth(label) > 154) {
            while (label.length() > 4 && client.textRenderer.getWidth(label + "...") > 154) label = label.substring(0, label.length() - 1);
            label += "...";
        }
        c.drawTextWithShadow(client.textRenderer, Text.literal(label), x, y, color);
    }

    private static void renderTargetHud(MinecraftClient client, DrawContext c, int accent) {
        if (!(client.crosshairTarget instanceof EntityHitResult hit) || !(hit.getEntity() instanceof LivingEntity target)
                || target == client.player || !target.isAlive()) return;
        int x = (client.getWindow().getScaledWidth() - 166) / 2;
        int y = 12;
        float health = Math.max(0.0f, target.getHealth());
        float maxHealth = Math.max(1.0f, target.getMaxHealth());
        float ratio = Math.max(0.0f, Math.min(1.0f, health / maxHealth));
        c.fill(x, y, x + 166, y + 39, HudLayout.panel(11,0xD00B0E16));
        c.fill(x, y, x + 166, y + 2, accent);
        String name = target.getName().getString();
        c.drawTextWithShadow(client.textRenderer, Text.literal(name), x + 7, y + 7, 0xFFFFFFFF);
        String hp = String.format("%.1f / %.1f HP", health, maxHealth);
        c.drawTextWithShadow(client.textRenderer, Text.literal(hp), x + 7, y + 21, 0xFFE9EDF7);
        c.fill(x + 7, y + 33, x + 159, y + 36, 0xFF303849);
        c.fill(x + 7, y + 33, x + 7 + Math.round(152 * ratio), y + 36, ratio <= 0.25f ? 0xFFFF6666 : 0xFF62D69B);
    }

    private static void renderWorldClock(MinecraftClient client, DrawContext c, int accent) {
        long time = Math.floorMod(client.world.getTimeOfDay() + 6000L, 24000L);
        int hours = (int) (time / 1000L);
        int minutes = (int) ((time % 1000L) * 60L / 1000L);
        String clock = String.format("%02d:%02d", hours, minutes);
        int x = hudX, y = hudY + 52;
        c.fill(x - 4, y - 3, x + 72, y + 13, HudLayout.panel(6,0xB00B0E16));
        c.fill(x - 4, y - 3, x - 2, y + 13, accent);
        c.drawTextWithShadow(client.textRenderer, Text.literal("TIME  " + clock), x, y, 0xFFE9EDF7);
    }

    private static void renderSpeedometer(MinecraftClient client, DrawContext c, int accent) {
        double speed = client.player.getVelocity().horizontalLength() * 20.0;
        int x = hudX, y = hudY + 70;
        c.fill(x - 4, y - 3, x + 100, y + 13, HudLayout.panel(7,0xB00B0E16));
        c.fill(x - 4, y - 3, x - 2, y + 13, accent);
        c.drawTextWithShadow(client.textRenderer, Text.literal(String.format("SPEED  %.2f m/s", speed)), x, y, 0xFFE9EDF7);
    }


    private static void renderHealthHud(MinecraftClient client, DrawContext c, int accent) {
        float health = client.player.getHealth();
        float max = Math.max(1.0f, client.player.getMaxHealth());
        float absorption = client.player.getAbsorptionAmount();
        int x = 10, y = client.getWindow().getScaledHeight() - 118;
        c.fill(x - 4, y - 3, x + 126, y + 18, HudLayout.panel(13, 0xC00B0E16));
        c.fill(x - 4, y - 3, x - 2, y + 18, accent);
        c.drawTextWithShadow(client.textRenderer, Text.literal("HEALTH  " + String.format("%.1f", health) + "/" + String.format("%.0f", max)
                + (absorption > 0 ? "  +" + String.format("%.1f", absorption) : "")), x, y, 0xFFE9EDF7);
        c.fill(x, y + 11, x + 116, y + 15, 0xFF343B49);
        c.fill(x, y + 11, x + Math.max(0, Math.min(116, Math.round(116 * health / max))), y + 15, health / max <= 0.25f ? 0xFFFF6868 : accent);
    }

    private static void renderFoodHud(MinecraftClient client, DrawContext c, int accent) {
        int food = client.player.getHungerManager().getFoodLevel();
        float saturation = client.player.getHungerManager().getSaturationLevel();
        int x = 10, y = client.getWindow().getScaledHeight() - 99;
        c.fill(x - 4, y - 3, x + 126, y + 18, HudLayout.panel(14, 0xC00B0E16));
        c.fill(x - 4, y - 3, x - 2, y + 18, accent);
        c.drawTextWithShadow(client.textRenderer, Text.literal("FOOD  " + food + "/20  SAT " + String.format("%.1f", saturation)), x, y, 0xFFE9EDF7);
        c.fill(x, y + 11, x + 116, y + 15, 0xFF343B49);
        c.fill(x, y + 11, x + Math.max(0, Math.min(116, food * 116 / 20)), y + 15, accent);
    }

    private static void renderExperienceHud(MinecraftClient client, DrawContext c, int accent) {
        int level = client.player.experienceLevel;
        float progress = client.player.experienceProgress;
        int x = 10, y = client.getWindow().getScaledHeight() - 80;
        c.fill(x - 4, y - 3, x + 126, y + 18, HudLayout.panel(15, 0xC00B0E16));
        c.fill(x - 4, y - 3, x - 2, y + 18, accent);
        c.drawTextWithShadow(client.textRenderer, Text.literal("EXPERIENCE  LVL " + level + "  " + Math.round(progress * 100) + "%"), x, y, 0xFFE9EDF7);
        c.fill(x, y + 11, x + 116, y + 15, 0xFF343B49);
        c.fill(x, y + 11, x + Math.max(0, Math.min(116, Math.round(progress * 116))), y + 15, accent);
    }

    private static void renderItemCounter(MinecraftClient client, DrawContext c, net.minecraft.item.Item item, String label, int accent, int widget) {
        int count = client.player.getInventory().count(item);
        int x = 10;
        int y = client.getWindow().getScaledHeight() - (61 - (widget - 16) * 19);
        c.fill(x - 4, y - 3, x + 126, y + 15, HudLayout.panel(widget, 0xC00B0E16));
        c.fill(x - 4, y - 3, x - 2, y + 15, accent);
        c.drawTextWithShadow(client.textRenderer, Text.literal(label + "  " + count), x, y, 0xFFE9EDF7);
    }

    private static void renderDimensionHud(MinecraftClient client, DrawContext c, int accent) {
        String dimension = client.world.getRegistryKey().getValue().toString();
        int x = client.getWindow().getScaledWidth() - 184;
        int y = client.getWindow().getScaledHeight() - 38;
        c.fill(x - 4, y - 3, x + 174, y + 15, HudLayout.panel(19, 0xC00B0E16));
        c.fill(x - 4, y - 3, x - 2, y + 15, accent);
        c.drawTextWithShadow(client.textRenderer, Text.literal("DIMENSION  " + dimension), x, y, 0xFFE9EDF7);
    }

    private static void renderFpsGraph(MinecraftClient client, DrawContext c, int accent) {
        int x = client.getWindow().getScaledWidth() - 124;
        int y = 12;
        c.fill(x - 5, y - 5, x + 116, y + 39, HudLayout.panel(20, 0xC00B0E16));
        c.fill(x - 5, y - 5, x + 116, y - 3, accent);
        c.drawTextWithShadow(client.textRenderer, Text.literal("FPS " + client.getCurrentFps()), x, y - 1, 0xFFE9EDF7);
        for (int i = 0; i < fpsHistory.length; i++) {
            int value = fpsHistory[(fpsHistoryIndex + i) % fpsHistory.length];
            int bar = Math.max(1, Math.min(22, value * 22 / 240));
            int bx = x + i * 2 + 1;
            c.fill(bx, y + 33 - bar, bx + 1, y + 33, value < 30 ? 0xFFFF6868 : accent);
        }
    }

    private static void renderDayCounter(MinecraftClient client, DrawContext c, int accent) {
        long day = Math.max(1L, client.world.getTimeOfDay() / 24000L + 1L);
        int x = hudX, y = hudY + 88;
        c.fill(x - 4, y - 3, x + 82, y + 13, HudLayout.panel(8,0xB00B0E16));
        c.fill(x - 4, y - 3, x - 2, y + 13, accent);
        c.drawTextWithShadow(client.textRenderer, Text.literal("DAY  " + day), x, y, 0xFFE9EDF7);
    }

    private static void renderBetterNear(MinecraftClient client, DrawContext c, int accent) {
        List<PlayerEntity> nearby = new ArrayList<>();
        for (PlayerEntity player : client.world.getPlayers()) {
            if (player == client.player || player.isRemoved()) continue;
            if (client.player.squaredDistanceTo(player) <= (double) nearRange * nearRange) nearby.add(player);
        }
        nearby.sort(Comparator.comparingDouble(client.player::distanceTo));

        int screenWidth = client.getWindow().getScaledWidth();
        int x = Math.max(4, screenWidth - 184);
        int y = 12;
        int shown = Math.min(12, nearby.size());
        int panelWidth = Math.min(180, screenWidth - x - 4);
        int panelHeight = 24 + Math.max(1, shown) * 13;
        // Square, pixel-style panel; no rounded corners and no player highlighting.
        c.fill(x, y, x + panelWidth, y + panelHeight, HudLayout.panel(1,0xC00B0E16));
        c.fill(x, y, x + panelWidth, y + 2, accent);
        c.drawTextWithShadow(client.textRenderer,
                Text.literal("PLAYERS NEARBY [" + nearby.size() + "]"), x + 5, y + 6, accent);

        if (nearby.isEmpty()) {
            c.drawTextWithShadow(client.textRenderer, Text.literal("No players in 300 blocks"),
                    x + 5, y + 19, 0xFF8993A8);
            return;
        }

        for (int i = 0; i < shown; i++) {
            PlayerEntity player = nearby.get(i);
            int yy = y + 20 + i * 13;
            String name = player.getGameProfile().getName();
            int maxNameWidth = Math.max(20, panelWidth - 54);
            if (client.textRenderer.getWidth(name) > maxNameWidth) {
                while (!name.isEmpty() && client.textRenderer.getWidth(name + "...") > maxNameWidth) {
                    name = name.substring(0, name.length() - 1);
                }
                name += "...";
            }
            c.drawTextWithShadow(client.textRenderer, Text.literal(name), x + 5, yy, 0xFFE9EDF7);
            String distance = Math.round(client.player.distanceTo(player)) + " blocks";
            int distanceX = x + panelWidth - 5 - client.textRenderer.getWidth(distance);
            c.drawTextWithShadow(client.textRenderer, Text.literal(distance), distanceX, yy, 0xFFB7C0D0);
        }
        if (nearby.size() > shown) {
            c.drawTextWithShadow(client.textRenderer, Text.literal("+" + (nearby.size() - shown) + " more"),
                    x + 5, y + panelHeight - 11, 0xFF8993A8);
        }
    }

    private static void renderPing(MinecraftClient client, DrawContext c, int accent) {
        if (client.getNetworkHandler() == null) return;
        var entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
        if (entry == null) return;
        int ping = Math.max(0, entry.getLatency());
        int x = 10, y = client.getWindow().getScaledHeight() - 62;
        c.fill(x - 4, y - 3, x + 88, y + 13, HudLayout.panel(3,0xB00B0E16));
        c.fill(x - 4, y - 3, x - 2, y + 13, accent);
        c.drawTextWithShadow(client.textRenderer, Text.literal("PING  " + ping + " ms"), x, y, 0xFFE9EDF7);
    }

    private static void renderBiome(MinecraftClient client, DrawContext c, int accent) {
        String biome = client.world.getBiome(client.player.getBlockPos()).getKey()
                .map(key -> key.getValue().toString()).orElse("unknown");
        int x = 10, y = client.getWindow().getScaledHeight() - 77;
        c.fill(x - 4, y - 3, x + 170, y + 13, HudLayout.panel(4,0xB00B0E16));
        c.fill(x - 4, y - 3, x - 2, y + 13, accent);
        c.drawTextWithShadow(client.textRenderer, Text.literal("BIOME  " + biome), x, y, 0xFFE9EDF7);
    }

    private static void renderKeystrokes(MinecraftClient client, DrawContext c, int accent) {
        long window = client.getWindow().getHandle();
        int x = 10, y = 66, size = 17, gap = 2;
        c.fill(x-4,y-4,x+59,y+59,HudLayout.panel(5,0xB00B0E16));
        drawKey(c, client, "W", x + size + gap, y, GLFW.GLFW_KEY_W, accent, window);
        drawKey(c, client, "A", x, y + size + gap, GLFW.GLFW_KEY_A, accent, window);
        drawKey(c, client, "S", x + size + gap, y + size + gap, GLFW.GLFW_KEY_S, accent, window);
        drawKey(c, client, "D", x + (size + gap) * 2, y + size + gap, GLFW.GLFW_KEY_D, accent, window);
        drawKey(c, client, "SP", x, y + (size + gap) * 2, GLFW.GLFW_KEY_SPACE, accent, window);
        drawKey(c, client, "SH", x + size + gap, y + (size + gap) * 2, GLFW.GLFW_KEY_LEFT_SHIFT, accent, window);
    }

    private static void drawKey(DrawContext c, MinecraftClient client, String label, int x, int y, int key, int accent, long window) {
        boolean down = GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
        c.fill(x, y, x + 17, y + 17, down ? accent : HudLayout.panel(5,0xC0181D29));
        int color = down ? 0xFF10131A : 0xFFE9EDF7;
        int tx = x + (17 - client.textRenderer.getWidth(label)) / 2;
        c.drawTextWithShadow(client.textRenderer, label, tx, y + 5, color);
    }
    private static void renderArmor(MinecraftClient client, DrawContext c, int accent) {
        int x = 10;
        int y = client.getWindow().getScaledHeight() - 35;
        c.fill(x-4,y-40,x+132,y+13,HudLayout.panel(2,0xB00B0E16));
        int slot = 0;
        for (ItemStack stack : client.player.getInventory().armor) {
            if (stack.isEmpty()) { slot++; continue; }
            int remaining = stack.getMaxDamage() - stack.getDamage();
            int max = Math.max(1, stack.getMaxDamage());
            int color = remaining * 4 < max ? 0xFFFF7777 : accent;
            String label = stack.getName().getString();
            if (label.length() > 9) label = label.substring(0, 9);
            c.drawTextWithShadow(client.textRenderer, Text.literal(label + " " + Math.round(remaining * 100f / max) + "%"),
                    x, y - slot * 11, color);
            slot++;
        }
    }
}
