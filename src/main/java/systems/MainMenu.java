package systems;

import entities.*;
import systems.SaveSlotPicker;
import javafx.animation.FadeTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

public class MainMenu {

    public static Scene createMainMenu(Stage stage) {

        // Racine
        StackPane root = new StackPane();
        root.prefWidthProperty().bind(stage.widthProperty());
        root.prefHeightProperty().bind(stage.heightProperty());

        // Image de fond responsive
        ImageView background = new ImageView();
        try {
            Image img = new Image(MainMenu.class.getResourceAsStream("/images/title.png"));
            background.setImage(img);

            // RENDU RESPONSIVE — ESSENTIEL
            background.fitWidthProperty().bind(stage.widthProperty());
            background.fitHeightProperty().bind(stage.heightProperty());
            background.setPreserveRatio(false); // On veut couvrir tout l'écran

        } catch (Exception e) {
            System.out.println("⚠️ Image de fond introuvable !");
        }

        // Boutons
        Button newGame = new Button("Nouvelle Partie");
        Button loadGame = new Button("Charger Partie");
        Button options = new Button("Options");
        Button quit = new Button("Quitter");

        newGame.setOnAction(e -> {
            int slotLibre = SaveSystem.firstAvailableSlot();
            if (slotLibre > 0) {
                SaveSystem.setCurrentSlot(slotLibre);
                Player player = new Player();
                StorageSystem.setStored(java.util.List.of());
                stage.setScene(CharacterIntroUI.createIntroScene(stage, player));
                stage.setFullScreen(true);
                stage.centerOnScreen();
            } else {
                SaveSlotPicker.open(stage, "Tous les slots sont pleins", "Choisis un slot à écraser pour démarrer une nouvelle partie.", slot -> {
                    SaveSystem.setCurrentSlot(slot);
                    Player player = new Player();
                    StorageSystem.setStored(java.util.List.of());
                    stage.setScene(CharacterIntroUI.createIntroScene(stage, player));
                    stage.setFullScreen(true);
                    stage.centerOnScreen();
                });
            }
        });

        loadGame.setOnAction(e -> {
            SaveSlotPicker.open(stage, slot -> {
                SaveSystem.setCurrentSlot(slot);
                System.out.println("Tentative de chargement du slot " + slot + "...");
                boolean ok = SaveSystem.loadGame(slot);

                if (ok) {
                    Player loaded = AltermonState.getPlayer();
                    System.out.println("Partie chargée : " + loaded.getName());

                    Scene gameScene = GameUI.createGameScene(stage, loaded);
                    stage.setScene(gameScene);
                    stage.setResizable(true);
                    stage.setFullScreen(true);
                    stage.centerOnScreen();

                } else {
                    System.out.println("Aucune sauvegarde trouvée pour ce slot.");
                }
            });
        });

        options.setOnAction(e -> SettingsUI.open(stage));
        quit.setOnAction(e -> stage.close());

        VBox menuBox = new VBox(15, newGame, loadGame, options, quit);
        menuBox.setAlignment(Pos.CENTER);

        // Ajouter l’image + boutons
        root.getChildren().addAll(background, menuBox);

        // Animation fade-in
        FadeTransition fadeIn = new FadeTransition(Duration.seconds(1.0), root);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();

        // SCENE RESPONSIVE
        Scene scene = new Scene(root);
        return scene;
    }
}
