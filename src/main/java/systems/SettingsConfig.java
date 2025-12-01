package systems;

/**
 * Simple configuration holder for settings (fullscreen + volumes).
 * In-memory only for now; can be wired to persistence later.
 */
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import javafx.scene.input.KeyCode;

import java.io.FileReader;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

public class SettingsConfig {
    private static final String SETTINGS_FILE = "settings.json";
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private static boolean fullscreen = true;
    private static double masterVolume = 0.7;
    private static double musicVolume = 0.7;
    private static double sfxVolume = 0.7;
    private static final Map<KeyBindings.Action, KeyCode> keymap = new EnumMap<>(KeyBindings.Action.class);

    static {
        load();
    }

    public static boolean isFullscreen() { return fullscreen; }
    public static void setFullscreen(boolean value) { fullscreen = value; save(); }

    public static double getMasterVolume() { return masterVolume; }
    public static void setMasterVolume(double v) { masterVolume = clamp01(v); save(); }

    public static double getMusicVolume() { return musicVolume; }
    public static void setMusicVolume(double v) { musicVolume = clamp01(v); save(); }

    public static double getSfxVolume() { return sfxVolume; }
    public static void setSfxVolume(double v) { sfxVolume = clamp01(v); save(); }

    public static Map<KeyBindings.Action, KeyCode> getSavedKeymap() {
        return Map.copyOf(keymap);
    }

    public static void saveKeymap(Map<KeyBindings.Action, KeyCode> bindings) {
        keymap.clear();
        if (bindings != null) keymap.putAll(bindings);
        save();
    }

    private static double clamp01(double v) { return Math.max(0.0, Math.min(1.0, v)); }

    private static void load() {
        try {
            if (!Files.exists(Path.of(SETTINGS_FILE))) return;
            try (FileReader reader = new FileReader(SETTINGS_FILE)) {
                SettingsData data = gson.fromJson(reader, SettingsData.class);
                if (data != null) {
                    fullscreen = data.fullscreen;
                    masterVolume = clamp01(data.masterVolume);
                    musicVolume = clamp01(data.musicVolume);
                    sfxVolume = clamp01(data.sfxVolume);
                    if (data.keys != null) {
                        keymap.clear();
                        data.keys.forEach((k, v) -> {
                            try {
                                KeyBindings.Action action = KeyBindings.Action.valueOf(k);
                                KeyCode code = KeyCode.valueOf(v);
                                keymap.put(action, code);
                            } catch (Exception ignored) {}
                        });
                    }
                }
            }
        } catch (Exception ignored) {}
    }

    private static void save() {
        try {
            SettingsData data = new SettingsData();
            data.fullscreen = fullscreen;
            data.masterVolume = masterVolume;
            data.musicVolume = musicVolume;
            data.sfxVolume = sfxVolume;
            data.keys = new java.util.HashMap<>();
            for (Map.Entry<KeyBindings.Action, KeyCode> e : keymap.entrySet()) {
                data.keys.put(e.getKey().name(), e.getValue().name());
            }
            try (FileWriter writer = new FileWriter(SETTINGS_FILE)) {
                gson.toJson(data, writer);
            }
        } catch (Exception ignored) {}
    }

    private static class SettingsData {
        boolean fullscreen = true;
        double masterVolume = 0.7;
        double musicVolume = 0.7;
        double sfxVolume = 0.7;
        Map<String, String> keys;
    }
}
