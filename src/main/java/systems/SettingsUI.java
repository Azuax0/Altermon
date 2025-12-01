package systems;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Fenêtre modale pour gérer quelques paramètres simples :
 * - Plein écran
 * - Volumes (master, musique, SFX)
 * Placeholders pour les raccourcis (à implémenter plus tard).
 */
public class SettingsUI {

    public static void open(Stage owner) {
        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Paramètres");
        stage.setResizable(true);

        VBox root = new VBox(14);
        root.setPadding(new Insets(16));
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: #0f1b33;");

        Label title = new Label("Paramètres");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");

        // Fullscreen toggle
        CheckBox fullscreen = new CheckBox("Mode plein écran");
        fullscreen.setSelected(SettingsConfig.isFullscreen());
        fullscreen.setStyle("-fx-text-fill: #dce3f0; -fx-font-size: 14px;");
        fullscreen.setOnAction(e -> {
            boolean fs = fullscreen.isSelected();
            SettingsConfig.setFullscreen(fs);
            if (owner != null) owner.setFullScreen(fs);
        });

        // Volume sliders
        GridPane volumes = new GridPane();
        volumes.setHgap(10);
        volumes.setVgap(8);
        volumes.add(rowLabel("Volume global"), 0, 0);
        volumes.add(volumeSlider(SettingsConfig.getMasterVolume(), SettingsConfig::setMasterVolume), 1, 0);
        volumes.add(rowLabel("Musique"), 0, 1);
        volumes.add(volumeSlider(SettingsConfig.getMusicVolume(), SettingsConfig::setMusicVolume), 1, 1);
        volumes.add(rowLabel("Effets"), 0, 2);
        volumes.add(volumeSlider(SettingsConfig.getSfxVolume(), SettingsConfig::setSfxVolume), 1, 2);

        VBox keybindBox = buildKeybindSection(stage);

        Button close = new Button("Fermer");
        close.setOnAction(e -> stage.close());
        HBox actions = new HBox(10, close);
        actions.setAlignment(Pos.CENTER_RIGHT);

        root.getChildren().addAll(title, fullscreen, volumes, keybindBox, actions);

        Scene scene = new Scene(root, 520, 420);
        stage.setScene(scene);
        stage.setMinWidth(520);
        stage.setMinHeight(420);
        stage.sizeToScene();
        stage.showAndWait();
    }

    private static Label rowLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: #dce3f0; -fx-font-size: 14px;");
        return l;
    }

    private static Slider volumeSlider(double initial, java.util.function.DoubleConsumer onChange) {
        Slider s = new Slider(0, 1, initial);
        s.setShowTickMarks(true);
        s.setShowTickLabels(true);
        s.setMajorTickUnit(0.25);
        s.valueProperty().addListener((obs, oldV, newV) -> onChange.accept(newV.doubleValue()));
        return s;
    }

    private static VBox buildKeybindSection(Stage stage) {
        VBox box = new VBox(6);
        box.setAlignment(Pos.TOP_LEFT);
        Label title = new Label("Raccourcis :");
        title.setStyle("-fx-text-fill: #dce3f0; -fx-font-size: 14px; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(6);
        int row = 0;
        row = addBindRow(grid, row, "Interaction", KeyBindings.Action.INTERACT, stage);
        row = addBindRow(grid, row, "Sac", KeyBindings.Action.BAG, stage);
        row = addBindRow(grid, row, "Menu Pause", KeyBindings.Action.MENU, stage);
        row = addBindRow(grid, row, "Sauvegarde rapide", KeyBindings.Action.QUICK_SAVE, stage);
        row = addBindRow(grid, row, "Équipe", KeyBindings.Action.TEAM, stage);
        row = addBindRow(grid, row, "Haut", KeyBindings.Action.MOVE_UP, stage);
        row = addBindRow(grid, row, "Bas", KeyBindings.Action.MOVE_DOWN, stage);
        row = addBindRow(grid, row, "Gauche", KeyBindings.Action.MOVE_LEFT, stage);
        row = addBindRow(grid, row, "Droite", KeyBindings.Action.MOVE_RIGHT, stage);

        box.getChildren().addAll(title, grid);
        return box;
    }

    private static int addBindRow(GridPane grid, int row, String label, KeyBindings.Action action, Stage stage) {
        Label l = rowLabel(label);
        Button b = new Button(KeyBindings.get(action).getName());
        b.setOnAction(e -> {
            b.setText("Press a key...");
            b.requestFocus();
            b.setOnKeyPressed(ev -> {
                KeyBindings.set(action, ev.getCode());
                b.setText(ev.getCode().getName());
                ev.consume();
                // reset handler to allow rebind on click
                b.setOnKeyPressed(null);
            });
        });
        b.setFocusTraversable(false);
        b.setStyle("-fx-background-radius: 8; -fx-padding: 6 10; -fx-font-size: 13px;");

        grid.add(l, 0, row);
        grid.add(b, 1, row);
        return row + 1;
    }
}
