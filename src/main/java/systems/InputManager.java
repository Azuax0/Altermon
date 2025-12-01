package systems;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import java.util.HashSet;
import java.util.Set;

public class InputManager {

    private static final Set<KeyCode> keys = new HashSet<>();
    private static Runnable escCallback;
    private static Runnable menuCallback;

    public static void registerScene(Scene scene) {
        scene.setOnKeyPressed(e -> {
            keys.add(e.getCode());
            if (escCallback != null && e.getCode() == KeyCode.ESCAPE) {
                escCallback.run();
            }
            if (menuCallback != null && e.getCode() == KeyBindings.get(KeyBindings.Action.MENU)) {
                menuCallback.run();
            }
        });

        scene.setOnKeyReleased(e -> keys.remove(e.getCode()));
    }

    public static boolean isPressed(KeyCode code) {
        return keys.contains(code);
    }

    public static void onEscape(Runnable r) {
        escCallback = r;
    }

    public static void onMenu(Runnable r) { menuCallback = r; }

    public static void clear() {
        clearKeys();
        escCallback = null;
        menuCallback = null;
    }

    public static void clearKeys() {
        keys.clear();
    }
}
