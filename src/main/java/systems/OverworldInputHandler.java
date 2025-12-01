package systems;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.geometry.Point2D;

/**
 * Centralise la gestion des entrées de l'overworld (raccourcis & déplacements).
 */
public class OverworldInputHandler {

    public static void register(Scene scene,
                                Runnable onMenuToggle,
                                Runnable onQuickSave,
                                Runnable onBag,
                                Runnable onTeam,
                                Runnable onInteract) {
        scene.addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            KeyCode code = event.getCode();

            if (code == KeyBindings.get(KeyBindings.Action.MENU) || code == KeyCode.ESCAPE) {
                if (onMenuToggle != null) onMenuToggle.run();
                event.consume();
                return;
            }

            if (code == KeyBindings.get(KeyBindings.Action.QUICK_SAVE)) {
                if (onQuickSave != null) onQuickSave.run();
                event.consume();
                return;
            }

            if (code == KeyBindings.get(KeyBindings.Action.BAG)) {
                if (onBag != null) onBag.run();
                event.consume();
                return;
            }

            if (code == KeyBindings.get(KeyBindings.Action.TEAM)) {
                if (onTeam != null) onTeam.run();
                event.consume();
                return;
            }

            if (code == KeyBindings.get(KeyBindings.Action.INTERACT) || code == KeyCode.ENTER) {
                if (onInteract != null) onInteract.run();
                event.consume();
            }
        });
    }

    /** Lit la direction de déplacement selon les bindings. */
    public static Point2D readDirection() {
        if (InputManager.isPressed(KeyBindings.get(KeyBindings.Action.MOVE_UP)) || InputManager.isPressed(KeyCode.W) || InputManager.isPressed(KeyCode.UP)) {
            return new Point2D(0, -1);
        }
        if (InputManager.isPressed(KeyBindings.get(KeyBindings.Action.MOVE_DOWN)) || InputManager.isPressed(KeyCode.DOWN)) {
            return new Point2D(0, 1);
        }
        if (InputManager.isPressed(KeyBindings.get(KeyBindings.Action.MOVE_LEFT)) || InputManager.isPressed(KeyCode.A) || InputManager.isPressed(KeyCode.LEFT)) {
            return new Point2D(-1, 0);
        }
        if (InputManager.isPressed(KeyBindings.get(KeyBindings.Action.MOVE_RIGHT)) || InputManager.isPressed(KeyCode.RIGHT)) {
            return new Point2D(1, 0);
        }
        return null;
    }
}
