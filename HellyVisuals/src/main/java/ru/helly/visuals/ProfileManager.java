package ru.helly.visuals;

import net.minecraft.client.MinecraftClient;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Three local snapshots of the complete HellyVisuals properties configuration. */
public final class ProfileManager {
    private ProfileManager() {}

    private static Path config() {
        return MinecraftClient.getInstance().runDirectory.toPath().resolve("config").resolve("hellyvisuals.properties");
    }

    private static Path slot(int index) {
        int safe = Math.max(0, Math.min(2, index));
        return MinecraftClient.getInstance().runDirectory.toPath().resolve("config")
                .resolve("hellyvisuals-profiles").resolve("profile-" + (safe + 1) + ".properties");
    }

    public static boolean save(int index) {
        try {
            Path source = config();
            if (!Files.isRegularFile(source)) HellyVisualsClient.saveConfig();
            Files.createDirectories(slot(index).getParent());
            Files.copy(source, slot(index), StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException ignored) {
            return false;
        }
    }

    public static boolean load(int index) {
        try {
            Path source = slot(index);
            if (!Files.isRegularFile(source)) return false;
            Files.copy(source, config(), StandardCopyOption.REPLACE_EXISTING);
            HellyVisualsClient.loadConfig();
            HudLayout.load();
            return true;
        } catch (IOException ignored) {
            return false;
        }
    }
}
