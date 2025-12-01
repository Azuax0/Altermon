package systems;

import javafx.scene.input.KeyCode;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Simple configurable keybinding registry (in-memory).
 * Default layout covers overworld controls; can be extended as needed.
 */
public class KeyBindings {

    public enum Action {
        MOVE_UP, MOVE_DOWN, MOVE_LEFT, MOVE_RIGHT,
        INTERACT, BAG, MENU, QUICK_SAVE, TEAM
    }

    private static final Map<Action, KeyCode> bindings = new EnumMap<>(Action.class);
    private static Consumer<Action> onChange;

    static {
        // Defaults (ZQSD + flèches, E interact, I sac, Esc menu, F5 save)
        bindings.put(Action.MOVE_UP, KeyCode.Z);
        bindings.put(Action.MOVE_DOWN, KeyCode.S);
        bindings.put(Action.MOVE_LEFT, KeyCode.Q);
        bindings.put(Action.MOVE_RIGHT, KeyCode.D);
        bindings.put(Action.INTERACT, KeyCode.E);
        bindings.put(Action.BAG, KeyCode.I);
        bindings.put(Action.MENU, KeyCode.ESCAPE);
        bindings.put(Action.QUICK_SAVE, KeyCode.F5);
        bindings.put(Action.TEAM, KeyCode.T);

        // Applique les bindings sauvegardés
        applySaved();
    }

    public static KeyCode get(Action action) {
        return bindings.get(action);
    }

    public static void set(Action action, KeyCode key) {
        if (action == null || key == null) return;
        bindings.put(action, key);
        SettingsConfig.saveKeymap(bindings);
        if (onChange != null) onChange.accept(action);
    }

    public static Map<Action, KeyCode> snapshot() {
        return Map.copyOf(bindings);
    }

    public static void onChange(Consumer<Action> cb) {
        onChange = cb;
    }

    private static void applySaved() {
        var saved = SettingsConfig.getSavedKeymap();
        if (saved == null || saved.isEmpty()) return;
        bindings.putAll(saved);
    }
}
