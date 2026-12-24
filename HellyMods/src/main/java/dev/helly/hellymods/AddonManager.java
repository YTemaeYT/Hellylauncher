package dev.helly.hellymods;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public final class AddonManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final List<Addon> ADDONS = new ArrayList<>();
    private static Path directory;
    private static String status = "Готово";

    private AddonManager() {}

    public static void load() {
        directory = MinecraftClient.getInstance().runDirectory.toPath().resolve("config/hellymods/addons");
        try {
            Files.createDirectories(directory);
            Path example = directory.resolve("welcome.json");
            if (!Files.exists(example)) {
                JsonObject sample = new JsonObject();
                sample.addProperty("name", "Welcome HUD");
                sample.addProperty("description", "Пример перезагружаемого дополнения");
                sample.addProperty("gameVersion", "1.21.4");
                sample.addProperty("enabled", true);
                sample.addProperty("hudText", "HellyMods работает!");
                Files.writeString(example, GSON.toJson(sample), StandardCharsets.UTF_8);
            }
            reload();
        } catch (IOException e) {
            status = "Ошибка папки дополнений: " + e.getMessage();
        }
    }

    public static void reload() {
        ADDONS.clear();
        if (directory == null) return;
        try (Stream<Path> paths = Files.list(directory)) {
            paths.filter(p -> p.getFileName().toString().toLowerCase().endsWith(".json"))
                    .sorted(Comparator.comparing(p -> p.getFileName().toString()))
                    .forEach(AddonManager::readAddon);
            status = "Найдено дополнений: " + ADDONS.size();
        } catch (IOException e) {
            status = "Не удалось прочитать папку: " + e.getMessage();
        }
    }

    private static void readAddon(Path path) {
        try {
            JsonObject json = JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8)).getAsJsonObject();
            String name = getString(json, "name", path.getFileName().toString());
            String description = getString(json, "description", "Без описания");
            String version = getString(json, "gameVersion", "не указана");
            String hud = getString(json, "hudText", "");
            boolean enabled = json.has("enabled") && json.get("enabled").getAsBoolean();
            boolean compatible = version.equals("1.21.4") || version.equals("*");
            ADDONS.add(new Addon(path, name, description, version, hud, enabled, compatible, null));
        } catch (Exception e) {
            ADDONS.add(new Addon(path, path.getFileName().toString(), "Ошибка JSON: " + e.getMessage(), "?", "", false, false, e.getMessage()));
        }
    }

    private static String getString(JsonObject json, String key, String fallback) {
        return json.has(key) && !json.get(key).isJsonNull() ? json.get(key).getAsString() : fallback;
    }

    public static List<Addon> getAddons() { return List.copyOf(ADDONS); }
    public static String getStatus() { return status; }
    public static Path getDirectory() { return directory; }

    public static List<String> getHudLines() {
        List<String> lines = new ArrayList<>();
        for (Addon addon : ADDONS) if (addon.enabled && addon.compatible && !addon.hudText.isBlank()) lines.add(addon.hudText);
        return lines;
    }

    public static void toggle(Addon addon) {
        if (!addon.compatible || addon.error != null) return;
        try {
            JsonObject json = JsonParser.parseString(Files.readString(addon.path)).getAsJsonObject();
            json.addProperty("enabled", !addon.enabled);
            Files.writeString(addon.path, GSON.toJson(json), StandardCharsets.UTF_8);
            reload();
        } catch (Exception e) { status = "Не удалось изменить дополнение: " + e.getMessage(); }
    }

    public record Addon(Path path, String name, String description, String gameVersion,
                        String hudText, boolean enabled, boolean compatible, String error) {}
}
