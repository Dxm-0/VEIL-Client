package dev.veil.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

public final class VeilConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("veil");
    private static final Path FILE = DIR.resolve("default.json");
    private VeilConfig() {}

    public static void load(ModuleRegistry modules) {
        if (!Files.exists(FILE)) { save(modules); return; }
        try {
            Map<?, ?> root = GSON.fromJson(Files.readString(FILE), Map.class);
            Object raw = root == null ? null : root.get("modules");
            if (raw instanceof Map<?, ?> values) values.forEach((key, value) -> {
                if (key instanceof String name && value instanceof Boolean state) modules.setEnabled(name, state);
            });
            Object rawSettings = root == null ? null : root.get("settings");
            if (rawSettings instanceof Map<?, ?> values) values.forEach((key, value) -> {
                if (key instanceof String name && value instanceof Number number) modules.setSetting(name, number.intValue());
            });
        } catch (IOException | RuntimeException e) {
            System.err.println("[VEIL] Config load failed: " + e.getMessage());
        }
    }

    public static void save(ModuleRegistry modules) {
        try {
            Files.createDirectories(DIR);
            Files.writeString(FILE, GSON.toJson(Map.of(
                "schema", 2,
                "profile", "default",
                "modules", modules.states(),
                "settings", modules.settingStates()
            )));
        } catch (IOException e) {
            System.err.println("[VEIL] Config save failed: " + e.getMessage());
        }
    }
}
