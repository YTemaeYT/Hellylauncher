package ru.helly.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Fully custom, touch-friendly HellyVisuals interface. */
public final class HellyVisualsScreen extends Screen {
    private int x, y, w, h;
    private int page = 0;
    private int interfaceScroll = 0;
    private static final String[] PAGES = {"VISUALS", "INTERFACE", "STYLE", "FX", "WORLD", "ITEMS", "ATMOS", "MOTION", "SETTINGS", "COSMETICS"};
    private static final int BG = 0xF20B0D14;
    private static final int PANEL = 0xFF131722;
    private static final int MUTED = 0xFF8993A8;
    private static final int WHITE = 0xFFF0F3FA;

    public HellyVisualsScreen() { super(Text.literal("HellyVisuals")); }

    @Override protected void init() {
        w = Math.min(520, Math.max(300, width - 18));
        h = Math.min(310, Math.max(230, height - 18));
        x = (width - w) / 2;
        y = (height - h) / 2;
    }

    private int accent() {
        return HellyVisualsClient.THEMES[Math.floorMod(HellyVisualsClient.theme, HellyVisualsClient.THEMES.length)];
    }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        renderBackground(c, mx, my, delta);
        int a = accent();
        c.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF303849);
        c.fill(x, y, x + w, y + h, BG);
        c.fill(x, y, x + w, y + 3, a);
        c.fill(x, y + 3, x + 112, y + h, 0xFF10141E);
        c.fill(x + 112, y + 3, x + w, y + 45, 0xFF171D2A);
        c.drawTextWithShadow(textRenderer, "HELLY", x + 13, y + 14, a);
        c.drawTextWithShadow(textRenderer, "VISUALS  /  CLIENT INTERFACE", x + 51, y + 14, WHITE);
        c.drawTextWithShadow(textRenderer, "1.21.4  •  FABRIC", x + 13, y + 31, MUTED);

        for (int i = 0; i < PAGES.length; i++) {
            int by = y + 49 + i * 25;
            boolean selected = page == i;
            c.fill(x + 8, by - 5, x + 104, by + 19, selected ? 0xFF252D40 : 0x00101010);
            if (selected) c.fill(x + 8, by - 5, x + 11, by + 19, a);
            c.drawTextWithShadow(textRenderer, PAGES[i], x + 19, by + 3, selected ? WHITE : MUTED);
        }

        int cx = x + 128;
        c.drawTextWithShadow(textRenderer, PAGES[page], cx, y + 60, a);
        c.drawTextWithShadow(textRenderer, "PERSONAL CLIENT CONFIGURATION", cx, y + 73, MUTED);

        if (page == 0) {
            int rowY = y + 100;
            row(c, cx, rowY, "BETTER NEAR", "Player names and distance within 300 blocks", HellyVisualsClient.betterNearEnabled, mx, my);
            row(c, cx, rowY + 43, "FREELOOK", "Move camera without turning your player  [G]", HellyVisualsClient.freelookEnabled, mx, my);
            row(c, cx, rowY + 86, "SMOOTH ZOOM", "Hold C for smooth optical zoom", HellyVisualsClient.zoomEnabled, mx, my);
            row(c, cx, rowY + 129, "FULLBRIGHT", "Override lightmap brightness to maximum", HellyVisualsClient.fullbrightEnabled, mx, my);
        } else if (page == 1) {
            String[] labels = {"HUD PANEL  [RMB: SETTINGS]", "COORDINATES", "COMPASS", "ARMOR HUD", "SATURATION", "PING HUD", "BIOME HUD", "KEYSTROKES", "WORLD CLOCK", "SPEEDOMETER", "DAY COUNTER", "HUD DESIGNER", "CUSTOM HAND", "POTION HUD", "HELD ITEM HUD", "TARGET HUD", "HEALTH HUD", "FOOD HUD", "EXPERIENCE HUD", "TOTEM COUNTER", "PEARL COUNTER", "GOLDEN APPLE COUNTER", "DIMENSION HUD", "FPS GRAPH"};
            String[] hints = {"FPS and player information", "Show or hide XYZ coordinates", "Facing direction indicator", "Armor durability on screen", "Food saturation value", "Network latency in milliseconds", "Current biome identifier", "Live WASD, Space and Shift display", "In-game time", "Horizontal movement speed", "Current Minecraft world day", "Drag and position HUD elements on screen", "Edit first-person item position, scale and rotation", "Active potion effects and remaining time", "Main and offhand item durability", "Health panel for the entity under your crosshair", "Health value and live bar", "Hunger and saturation bar", "Experience level and progress", "Totems in inventory", "Ender pearls in inventory", "Golden apples in inventory", "Current dimension identifier", "Live FPS history graph"};
            boolean[] enabled = {HellyVisualsClient.hudEnabled, HellyVisualsClient.coordinatesEnabled, HellyVisualsClient.compassEnabled, HellyVisualsClient.armorHudEnabled, HellyVisualsClient.saturationEnabled, HellyVisualsClient.pingHudEnabled, HellyVisualsClient.biomeHudEnabled, HellyVisualsClient.keystrokesEnabled, HellyVisualsClient.worldClockEnabled, HellyVisualsClient.speedometerEnabled, HellyVisualsClient.dayCounterEnabled, true, HellyVisualsClient.customHandEnabled, HellyVisualsClient.potionHudEnabled, HellyVisualsClient.heldItemHudEnabled, HellyVisualsClient.targetHudEnabled, HellyVisualsClient.healthHudEnabled, HellyVisualsClient.foodHudEnabled, HellyVisualsClient.experienceHudEnabled, HellyVisualsClient.totemCounterEnabled, HellyVisualsClient.pearlCounterEnabled, HellyVisualsClient.goldenAppleCounterEnabled, HellyVisualsClient.dimensionHudEnabled, HellyVisualsClient.fpsGraphEnabled};
            int top = y + 96, bottom = y + h - 36;
            c.enableScissor(cx, top, x + w - 9, bottom);
            for (int i = 0; i < labels.length; i++) row(c, cx, top + i * 34 - interfaceScroll, labels[i], hints[i], enabled[i], mx, my);
            c.disableScissor();
            c.drawTextWithShadow(textRenderer, "SCROLL TO SEE ALL INTERFACE OPTIONS", cx, y + h - 30, MUTED);
        } else if (page == 2) {
            c.drawTextWithShadow(textRenderer, "ACCENT COLOR", cx, y + 106, WHITE);
            c.drawTextWithShadow(textRenderer, "RADIUS: 300 BLOCKS  |  K: TOGGLE PLAYER LIST", cx, y + 205, MUTED);
            c.drawTextWithShadow(textRenderer, "HUD PRESETS", cx, y + 224, WHITE);
            String[] presets = {"COMPACT", "PVP", "MINIMAL"};
            for (int i = 0; i < presets.length; i++) {
                int bx = cx + i * 94;
                c.fill(bx, y + 242, bx + 86, y + 270, HellyVisualsClient.hudPreset == i ? 0xFF34445A : PANEL);
                c.drawTextWithShadow(textRenderer, presets[i], bx + 9, y + 252,
                        HellyVisualsClient.hudPreset == i ? a : WHITE);
            }
            String[] names = {"VIOLET", "ICE", "AMBER", "MINT"};
            for (int i = 0; i < names.length; i++) {
                int bx = cx + (i % 2) * 142;
                int by = y + 130 + (i / 2) * 42;
                boolean active = HellyVisualsClient.theme == i;
                c.fill(bx, by, bx + 128, by + 30, active ? 0xFF293247 : PANEL);
                c.fill(bx, by, bx + 4, by + 30, HellyVisualsClient.THEMES[i]);
                c.drawTextWithShadow(textRenderer, names[i] + (active ? "  ✓" : ""), bx + 12, by + 11, WHITE);
            }
        } else if (page == 3) {
            int rowY = y + 100;
            row(c, cx, rowY, "TRAIL FX", "Soul flame and end-rod trail while moving", HellyVisualsClient.trailFxEnabled, mx, my);
            row(c, cx, rowY + 36, "ORBIT CRYSTALS", "Four animated particle orbits around you", HellyVisualsClient.orbitCrystalsEnabled, mx, my);
            row(c, cx, rowY + 72, "WINGS FX", "Particle wings following your movement", HellyVisualsClient.wingsFxEnabled, mx, my);
            row(c, cx, rowY + 108, "HALO FX", "Animated ring above your character", HellyVisualsClient.haloFxEnabled, mx, my);
            row(c, cx, rowY + 144, "3D PET", "Animated cubic companion floating beside you", HellyVisualsClient.petCompanionEnabled, mx, my);
        } else if (page == 4) {
            int rowY = y + 100;
            row(c, cx, rowY, "WORLD PARTICLES", "Ambient particles around the player", HellyVisualsClient.worldParticlesEnabled, mx, my);
            row(c, cx, rowY + 43, "STARFALL", "Falling star trails around you", HellyVisualsClient.starfallEnabled, mx, my);
            row(c, cx, rowY + 72, "PORTAL FX", "Rotating portal particle ring", HellyVisualsClient.portalFxEnabled, mx, my);
        } else if (page == 5) {
            int rowY = y + 100;
            row(c, cx, rowY, "TOTEM FX", "Totem particle pulse around you", HellyVisualsClient.totemFxEnabled, mx, my);
            row(c, cx, rowY + 36, "ENCHANT FX", "Orbiting enchantment particles", HellyVisualsClient.enchantFxEnabled, mx, my);
            row(c, cx, rowY + 72, "CRYSTAL HELD", "Animated aura while holding an end crystal", HellyVisualsClient.crystalHeldEnabled, mx, my);
            row(c, cx, rowY + 108, "DROP FX", "Particles around dropped items nearby", HellyVisualsClient.dropFxEnabled, mx, my);
            row(c, cx, rowY + 144, "RARE ITEM GLOW", "Extra particles for enchanted held items", HellyVisualsClient.rareItemGlowEnabled, mx, my);
        } else if (page == 6) {
            int rowY = y + 100;
            row(c, cx, rowY, "AURORA", "Moving aurora-like particle ribbons overhead", HellyVisualsClient.auroraEnabled, mx, my);
            row(c, cx, rowY + 36, "MAGIC ATMOSPHERE", "Floating magical motes around the player", HellyVisualsClient.magicAtmosphereEnabled, mx, my);
            row(c, cx, rowY + 72, "RAIN FX", "Extra rain drops while the world is raining", HellyVisualsClient.rainFxEnabled, mx, my);
            row(c, cx, rowY + 108, "SKY STARS", "Subtle floating star particles above you", HellyVisualsClient.skyStarsEnabled, mx, my);
        } else if (page == 7) {
            int rowY = y + 100;
            row(c, cx, rowY, "LANDING FX", "Dust ring when you land after a jump or fall", HellyVisualsClient.landingFxEnabled, mx, my);
            row(c, cx, rowY + 36, "WATER FX", "Bubbles and splashes while moving underwater", HellyVisualsClient.waterFxEnabled, mx, my);
            row(c, cx, rowY + 72, "MOVEMENT DUST", "Subtle ground dust while walking", HellyVisualsClient.movementDustEnabled, mx, my);
            row(c, cx, rowY + 108, "ITEM ANIMATION", "Left click: toggle · Right click: cycle " + new String[]{"SOFT", "SPIN", "WAVE"}[Math.floorMod(HellyVisualsClient.itemAnimationMode, 3)], HellyVisualsClient.itemAnimationEnabled, mx, my);
        } else if (page == 8) {
            c.drawTextWithShadow(textRenderer, "CONFIG PROFILES", cx, y + 105, WHITE);
            c.drawTextWithShadow(textRenderer, "Tap a slot to load; right-click to save current settings", cx, y + 122, MUTED);
            String[] profileNames = {"PROFILE 1", "PROFILE 2", "PROFILE 3"};
            for (int i = 0; i < profileNames.length; i++) {
                int bx = cx + i * 96;
                c.fill(bx, y + 150, bx + 88, y + 180, PANEL);
                c.drawTextWithShadow(textRenderer, profileNames[i], bx + 8, y + 161, a);
            }
            c.drawTextWithShadow(textRenderer, "Stored locally in config/hellyvisuals-profiles", cx, y + 202, MUTED);
            c.drawTextWithShadow(textRenderer, "Right Shift  /  Open and close", cx, y + 224, a);
        } else if (page == 9) {
            int rowY = y + 100;
            row(c, cx, rowY, "3D WINGS", "Layered animated feather meshes", HellyVisualsClient.wingsFxEnabled, mx, my);
            row(c, cx, rowY + 43, "3D HALO", "Rotating segmented halo above your head", HellyVisualsClient.haloFxEnabled, mx, my);
            row(c, cx, rowY + 86, "3D PET", "Floating animated companion model", HellyVisualsClient.petCompanionEnabled, mx, my);
            row(c, cx, rowY + 129, "3D ORBIT SHARDS", "Four animated crystal meshes", HellyVisualsClient.orbitCrystalsEnabled, mx, my);
            c.drawTextWithShadow(textRenderer, "Cosmetic color follows the selected theme", cx, y + 224, MUTED);
        }

        c.fill(x + 112, y + h - 29, x + w, y + h, 0xFF111722);
        c.drawTextWithShadow(textRenderer, "HELLYVISUALS", x + 126, y + h - 18, MUTED);
        c.drawTextWithShadow(textRenderer, "ESC  /  CLOSE", x + w - 86, y + h - 18, a);
    }

    private void row(DrawContext c, int rx, int ry, String title, String subtitle, boolean enabled, int mx, int my) {
        int rw = x + w - 18 - rx;
        boolean hover = mx >= rx && mx <= rx + rw && my >= ry && my <= ry + 35;
        c.fill(rx, ry, rx + rw, ry + 35, hover ? 0xFF202838 : PANEL);
        c.drawTextWithShadow(textRenderer, title, rx + 10, ry + 7, WHITE);
        c.drawTextWithShadow(textRenderer, subtitle, rx + 10, ry + 20, MUTED);
        int sx = rx + rw - 42;
        c.fill(sx, ry + 9, sx + 31, ry + 25, enabled ? 0xFF285C50 : 0xFF343B49);
        c.fill(enabled ? sx + 17 : sx + 2, ry + 11, enabled ? sx + 29 : sx + 14, ry + 23, enabled ? 0xFF7DE0B5 : 0xFFADB5C3);
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (page == 8 && button == 1) {
            int profileX = x + 128, profileY = y + 150;
            for (int i = 0; i < 3; i++) {
                int bx = profileX + i * 96;
                if (mx >= bx && mx <= bx + 88 && my >= profileY && my <= profileY + 30) {
                    ProfileManager.save(i);
                    return true;
                }
            }
        }
        if (button == 1 && page == 0) {
            int ry = y + 100;
            if (insideRow(mx,my,x+128,ry)) { net.minecraft.client.MinecraftClient.getInstance().setScreen(new HudDesignerScreen(this,1,true)); return true; }
            return true;
        }
        if (button == 1 && page == 1) {
            int top = y + 96, bottom = y + h - 36;
            if (mx >= x + 128 && mx <= x + w - 9 && my >= top && my <= bottom) {
                int index = (int) ((my - top + interfaceScroll) / 34);
                if (index >= 0 && index < 24) {
                    if (index == 11) net.minecraft.client.MinecraftClient.getInstance().setScreen(new HudDesignerScreen(this));
                    else if (index == 12) net.minecraft.client.MinecraftClient.getInstance().setScreen(new HandSettingsScreen(this));
                    else {
                        int widget = switch(index) { case 0,1,2 -> 0; case 3 -> 2; case 4 -> 12; case 5 -> 3; case 6 -> 4; case 7 -> 5; case 8 -> 6; case 9 -> 7; case 10 -> 8; case 13 -> 9; case 14 -> 10; case 15 -> 11; case 16 -> 13; case 17 -> 14; case 18 -> 15; case 19 -> 16; case 20 -> 17; case 21 -> 18; case 22 -> 19; case 23 -> 20; default -> 0; };
                        net.minecraft.client.MinecraftClient.getInstance().setScreen(new HudDesignerScreen(this, widget, true));
                    }
                    return true;
                }
            }
            return true;
        }
        if (button != 0) return super.mouseClicked(mx, my, button);
        for (int i = 0; i < PAGES.length; i++) {
            int by = y + 44 + i * 25;
            if (mx >= x + 8 && mx <= x + 104 && my >= by && my <= by + 24) { page = i; return true; }
        }
        int cx = x + 128;
        if (page == 0) {
            int ry = y + 100;
            if (insideRow(mx, my, cx, ry)) HellyVisualsClient.betterNearEnabled = !HellyVisualsClient.betterNearEnabled;
            else if (insideRow(mx, my, cx, ry + 43)) HellyVisualsClient.toggleFreelook(net.minecraft.client.MinecraftClient.getInstance());
            else if (insideRow(mx, my, cx, ry + 86)) HellyVisualsClient.zoomEnabled = !HellyVisualsClient.zoomEnabled;
            else if (insideRow(mx, my, cx, ry + 129)) HellyVisualsClient.fullbrightEnabled = !HellyVisualsClient.fullbrightEnabled;
            else return super.mouseClicked(mx, my, button);
            HellyVisualsClient.saveConfig();
            return true;
        }
        if (page == 1) {
            int top = y + 96, bottom = y + h - 36;
            if (mx < cx || mx > x + w - 9 || my < top || my > bottom) return super.mouseClicked(mx, my, button);
            int index = (int) ((my - top + interfaceScroll) / 34);
            switch (index) {
                case 0 -> HellyVisualsClient.hudEnabled = !HellyVisualsClient.hudEnabled;
                case 1 -> HellyVisualsClient.coordinatesEnabled = !HellyVisualsClient.coordinatesEnabled;
                case 2 -> HellyVisualsClient.compassEnabled = !HellyVisualsClient.compassEnabled;
                case 3 -> HellyVisualsClient.armorHudEnabled = !HellyVisualsClient.armorHudEnabled;
                case 4 -> HellyVisualsClient.saturationEnabled = !HellyVisualsClient.saturationEnabled;
                case 5 -> HellyVisualsClient.pingHudEnabled = !HellyVisualsClient.pingHudEnabled;
                case 6 -> HellyVisualsClient.biomeHudEnabled = !HellyVisualsClient.biomeHudEnabled;
                case 7 -> HellyVisualsClient.keystrokesEnabled = !HellyVisualsClient.keystrokesEnabled;
                case 8 -> HellyVisualsClient.worldClockEnabled = !HellyVisualsClient.worldClockEnabled;
                case 9 -> HellyVisualsClient.speedometerEnabled = !HellyVisualsClient.speedometerEnabled;
                case 10 -> HellyVisualsClient.dayCounterEnabled = !HellyVisualsClient.dayCounterEnabled;
                case 11 -> { net.minecraft.client.MinecraftClient.getInstance().setScreen(new HudDesignerScreen(this)); return true; }
                case 12 -> { net.minecraft.client.MinecraftClient.getInstance().setScreen(new HandSettingsScreen(this)); return true; }
                case 13 -> HellyVisualsClient.potionHudEnabled = !HellyVisualsClient.potionHudEnabled;
                case 14 -> HellyVisualsClient.heldItemHudEnabled = !HellyVisualsClient.heldItemHudEnabled;
                case 15 -> HellyVisualsClient.targetHudEnabled = !HellyVisualsClient.targetHudEnabled;
                case 16 -> HellyVisualsClient.healthHudEnabled = !HellyVisualsClient.healthHudEnabled;
                case 17 -> HellyVisualsClient.foodHudEnabled = !HellyVisualsClient.foodHudEnabled;
                case 18 -> HellyVisualsClient.experienceHudEnabled = !HellyVisualsClient.experienceHudEnabled;
                case 19 -> HellyVisualsClient.totemCounterEnabled = !HellyVisualsClient.totemCounterEnabled;
                case 20 -> HellyVisualsClient.pearlCounterEnabled = !HellyVisualsClient.pearlCounterEnabled;
                case 21 -> HellyVisualsClient.goldenAppleCounterEnabled = !HellyVisualsClient.goldenAppleCounterEnabled;
                case 22 -> HellyVisualsClient.dimensionHudEnabled = !HellyVisualsClient.dimensionHudEnabled;
                case 23 -> HellyVisualsClient.fpsGraphEnabled = !HellyVisualsClient.fpsGraphEnabled;
                default -> { return super.mouseClicked(mx, my, button); }
            }
            HellyVisualsClient.saveConfig();
            return true;
        }
        if (page == 2) {
            for (int i = 0; i < 3; i++) {
                int bx = cx + i * 94, by = y + 242;
                if (mx >= bx && mx <= bx + 86 && my >= by && my <= by + 28) {
                    HellyVisualsClient.applyHudPreset(i);
                    return true;
                }
            }
            for (int i = 0; i < 4; i++) {
                int bx = cx + (i % 2) * 142, by = y + 130 + (i / 2) * 42;
                if (mx >= bx && mx <= bx + 128 && my >= by && my <= by + 30) {
                    HellyVisualsClient.theme = i; HellyVisualsClient.saveConfig(); return true;
                }
            }
        }
        int ry = y + 100;
        if (page == 3) {
            if (insideRow(mx,my,cx,ry)) HellyVisualsClient.trailFxEnabled = !HellyVisualsClient.trailFxEnabled;
            else return super.mouseClicked(mx,my,button);
        } else if (page == 4) {
            if (insideRow(mx,my,cx,ry)) HellyVisualsClient.worldParticlesEnabled = !HellyVisualsClient.worldParticlesEnabled;
            else if (insideRow(mx,my,cx,ry+43)) HellyVisualsClient.starfallEnabled = !HellyVisualsClient.starfallEnabled;
            else if (insideRow(mx,my,cx,ry+72)) HellyVisualsClient.portalFxEnabled = !HellyVisualsClient.portalFxEnabled;
            else return super.mouseClicked(mx,my,button);
        } else if (page == 5) {
            if (insideRow(mx,my,cx,ry)) HellyVisualsClient.totemFxEnabled = !HellyVisualsClient.totemFxEnabled;
            else if (insideRow(mx,my,cx,ry+36)) HellyVisualsClient.enchantFxEnabled = !HellyVisualsClient.enchantFxEnabled;
            else if (insideRow(mx,my,cx,ry+72)) HellyVisualsClient.crystalHeldEnabled = !HellyVisualsClient.crystalHeldEnabled;
            else if (insideRow(mx,my,cx,ry+108)) HellyVisualsClient.dropFxEnabled = !HellyVisualsClient.dropFxEnabled;
            else if (insideRow(mx,my,cx,ry+144)) HellyVisualsClient.rareItemGlowEnabled = !HellyVisualsClient.rareItemGlowEnabled;
            else return super.mouseClicked(mx,my,button);
        } else if (page == 6) {
            if (insideRow(mx,my,cx,ry)) HellyVisualsClient.auroraEnabled = !HellyVisualsClient.auroraEnabled;
            else if (insideRow(mx,my,cx,ry+36)) HellyVisualsClient.magicAtmosphereEnabled = !HellyVisualsClient.magicAtmosphereEnabled;
            else if (insideRow(mx,my,cx,ry+72)) HellyVisualsClient.rainFxEnabled = !HellyVisualsClient.rainFxEnabled;
            else if (insideRow(mx,my,cx,ry+108)) HellyVisualsClient.skyStarsEnabled = !HellyVisualsClient.skyStarsEnabled;
            else return super.mouseClicked(mx,my,button);
        } else if (page == 7) {
            if (insideRow(mx,my,cx,ry)) HellyVisualsClient.landingFxEnabled = !HellyVisualsClient.landingFxEnabled;
            else if (insideRow(mx,my,cx,ry+36)) HellyVisualsClient.waterFxEnabled = !HellyVisualsClient.waterFxEnabled;
            else if (insideRow(mx,my,cx,ry+72)) HellyVisualsClient.movementDustEnabled = !HellyVisualsClient.movementDustEnabled;
            else if (insideRow(mx,my,cx,ry+108)) HellyVisualsClient.itemAnimationEnabled = !HellyVisualsClient.itemAnimationEnabled;
            else return super.mouseClicked(mx,my,button);
        } else if (page == 8) {
            int profileY = y + 150;
            for (int i = 0; i < 3; i++) {
                int bx = cx + i * 96;
                if (mx >= bx && mx <= bx + 88 && my >= profileY && my <= profileY + 30) {
                    ProfileManager.load(i);
                    return true;
                }
            }
            return super.mouseClicked(mx,my,button);
        } else if (page == 9) {
            if (insideRow(mx,my,cx,ry)) HellyVisualsClient.wingsFxEnabled = !HellyVisualsClient.wingsFxEnabled;
            else if (insideRow(mx,my,cx,ry+43)) HellyVisualsClient.haloFxEnabled = !HellyVisualsClient.haloFxEnabled;
            else if (insideRow(mx,my,cx,ry+86)) HellyVisualsClient.petCompanionEnabled = !HellyVisualsClient.petCompanionEnabled;
            else if (insideRow(mx,my,cx,ry+129)) HellyVisualsClient.orbitCrystalsEnabled = !HellyVisualsClient.orbitCrystalsEnabled;
            else return super.mouseClicked(mx,my,button);
        } else return super.mouseClicked(mx,my,button);
        HellyVisualsClient.saveConfig();
        return true;
    }

    private boolean insideRow(double mx, double my, int rx, int ry) {
        return mx >= rx && mx <= x + w - 18 && my >= ry && my <= ry + 35;
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (page == 1 && mouseX >= x + 112 && mouseY >= y + 90 && mouseY <= y + h - 30) {
            interfaceScroll = Math.max(0, Math.min(24 * 34 - (h - 132), interfaceScroll - (int) (verticalAmount * 28)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) { close(); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override public boolean shouldPause() { return false; }
}
