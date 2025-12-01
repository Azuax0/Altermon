package systems;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import entities.*;
import factory.StarterFactory;

public class StarterSelectionUI {

    public static Scene createStarterSelectionScene(Stage stage, Player player) {
        return createStarterSelectionScene(stage, player, null);
    }

    public static Scene createStarterSelectionScene(Stage stage, Player player, Runnable onSelectionDone) {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #2a2a4a, #1b1b2e);");
        root.setPrefSize(700, 500);

        Label title = new Label("Choisis ton premier AlterMon !");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");

        Label infoLabel = new Label("Clique sur ton AlterMon préféré !");
        infoLabel.setStyle("-fx-text-fill: #ccc; -fx-font-size: 14px;");

        ImageView selectedSprite = new ImageView();
        selectedSprite.setFitWidth(150);
        selectedSprite.setPreserveRatio(true);

        Label selectedLabel = new Label("Aucun starter sélectionné");
        selectedLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16px;");

        // Sprites
        Image imgReactix    = loadSafe("/images/ReactixFront.png");
        Image imgWaterFlow  = loadSafe("/images/WaterFlowFront.png");
        Image imgDockeroots = loadSafe("/images/DockerootsFront.png");

        ImageView reactixImg    = makeThumb(imgReactix);
        ImageView waterFlowImg  = makeThumb(imgWaterFlow);
        ImageView dockerootsImg = makeThumb(imgDockeroots);

        // Effet sélection
        DropShadow highlight = new DropShadow(30, Color.GOLD);
        highlight.setSpread(0.4);

        // Sélection via Factory (starters complets)
        reactixImg.setOnMouseClicked(e -> {
            AlterMonCreature starter = handleStarterChoice("fire");
            player.setStarter(starter);
            selectedSprite.setImage(imgReactix);
            selectedLabel.setText("Starter choisi : Reactix");
            clearEffects(reactixImg, waterFlowImg, dockerootsImg);
            reactixImg.setEffect(highlight);
        });

        waterFlowImg.setOnMouseClicked(e -> {
            AlterMonCreature starter = handleStarterChoice("water");
            player.setStarter(starter);
            selectedSprite.setImage(imgWaterFlow);
            selectedLabel.setText("Starter choisi : WaterFlow");
            clearEffects(reactixImg, waterFlowImg, dockerootsImg);
            waterFlowImg.setEffect(highlight);
        });

        dockerootsImg.setOnMouseClicked(e -> {
            AlterMonCreature starter = handleStarterChoice("plant");
            player.setStarter(starter);
            selectedSprite.setImage(imgDockeroots);
            selectedLabel.setText("Starter choisi : Dockeroots");
            clearEffects(reactixImg, waterFlowImg, dockerootsImg);
            dockerootsImg.setEffect(highlight);
        });

        HBox startersBox = new HBox(30, reactixImg, waterFlowImg, dockerootsImg);
        startersBox.setAlignment(Pos.CENTER);

        Button nextButton = new Button("Valider mon choix");
        nextButton.setStyle("-fx-font-size: 14px; -fx-background-color: #4CAF50; -fx-text-fill: white; -fx-padding: 8 16; -fx-background-radius: 10;");
        nextButton.setOnAction(e -> {
            if (player.getStarter() == null) {
                selectedLabel.setText("Choisis d’abord ton AlterMon !");
            } else {
                System.out.println("Starter choisi : " + player.getStarter().getName());
                
                // On stocke le joueur et son starter dans l'état global du jeu
                AltermonState.setPlayer(player);

                Alert info = new Alert(Alert.AlertType.INFORMATION);
                info.setHeaderText("Pr. Antoine");
                info.setContentText("Va entraîner ton Altermon dans la grotte au-dessus de la maison de Matteo.\nVoici 5 Gitball et 2 Cafés pour démarrer !");
                info.showAndWait();

                AltermonState.setPlayer(player);
                if (onSelectionDone != null) {
                    onSelectionDone.run();
                } else {
                    Scene overworld = new OverworldScene(stage, player);
                    stage.setScene(overworld);
                    stage.setResizable(true);
                    stage.setMinWidth(960);
                    stage.setMinHeight(540);
                    stage.setMaximized(true);   // ou fullScreen
                    stage.show();
                }
            }
        });
        root.getChildren().addAll(title, infoLabel, selectedSprite, selectedLabel, startersBox, nextButton);
        return new Scene(root);
    }

    /** Fabrique un starter via la Factory (fire|water|plant) */
    private static AlterMonCreature handleStarterChoice(String key) {
        return StarterFactory.createStarter(key);
    }

    /** Sélectionne un ennemi selon le type du starter */
    private static AlterMonCreature pickEnemyFor(AlterMonCreature starter) {
        Type t = starter.getType();
        if (t == Type.FEU)    return StarterFactory.createStarter("plant");
        if (t == Type.EAU)    return StarterFactory.createStarter("fire");
        if (t == Type.PLANTE) return StarterFactory.createStarter("water");
        return StarterFactory.createStarter("fire");
    }

    /** Charge une image depuis /resources et log si absente */
    private static Image loadSafe(String path) {
        try {
            java.io.InputStream is = StarterSelectionUI.class.getResourceAsStream(path);
            if (is == null) {
                System.err.println("Image introuvable : " + path);
                return null;
            }
            return new Image(is);
        } catch (Exception ex) {
            System.err.println("Erreur chargement image : " + path + " (" + ex.getMessage() + ")");
            return null;
        }
    }

    /** Crée une miniature avec style commun */
    private static ImageView makeThumb(Image img) {
        ImageView iv = new ImageView();
        if (img != null) iv.setImage(img);
        iv.setFitWidth(120);
        iv.setPreserveRatio(true);
        iv.setStyle("-fx-cursor: hand;");
        return iv;
    }

    /** Retire les effets de sélection */
    private static void clearEffects(ImageView... views) {
        for (ImageView v : views) v.setEffect(null);
    }

    /* =========================================================================
     *  Menu post-sélection (combat, map, retour)
     * ========================================================================= */
    private static void openPostSelectionMenu(Stage stage, Player player) {
        Scene menuScene = buildPostSelectionScene(stage, player);
        stage.setScene(menuScene);
        stage.setFullScreen(true);
        stage.setResizable(false);
        stage.setMinWidth(700);
        stage.setMinHeight(500);
        stage.sizeToScene();
        stage.centerOnScreen();
        stage.show();
    }

    private static Scene buildPostSelectionScene(Stage stage, Player player) {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #1d1d2d, #131321);");
        root.setPrefSize(700, 500);

        AlterMonCreature starter = player.getStarter();
        String starterName = starter == null ? "???" : starter.getName();

        Label title = new Label("Tu es prêt pour l'aventure !");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");

        Label subtitle = new Label("Starter sélectionné : " + starterName);
        subtitle.setStyle("-fx-text-fill: #cdd9ff; -fx-font-size: 16px;");

        Button battleBtn = new Button("Lancer un combat d'entraînement");
        battleBtn.setStyle(mainMenuButtonStyle("#f25a5a"));
        battleBtn.setOnAction(e -> startStarterBattle(stage, player));

        Button mapBtn = new Button("Explorer la map");
        mapBtn.setStyle(mainMenuButtonStyle("#58c96e"));
        mapBtn.setOnAction(e -> goToGameScene(stage, player));

        Button changeBtn = new Button("Changer d'AlterMon");
        changeBtn.setStyle(mainMenuButtonStyle("#7f8fa6"));
        changeBtn.setOnAction(e -> stage.setScene(createStarterSelectionScene(stage, player)));

        root.getChildren().addAll(title, subtitle, battleBtn, mapBtn, changeBtn);
        return new Scene(root);
    }

    private static String mainMenuButtonStyle(String color) {
        return "-fx-font-size: 16px; -fx-text-fill: white; -fx-font-weight: bold; "
                + "-fx-background-color: " + color + "; -fx-padding: 10 24; -fx-background-radius: 18;";
    }

    private static void startStarterBattle(Stage stage, Player player) {
        AlterMonCreature starterMon = player.getStarter();
        if (starterMon == null) return;
        AlterMonCreature enemy = pickEnemyFor(starterMon);

        try { starterMon.setCurrentHp(starterMon.getMaxHp()); } catch (Throwable ignored) {}
        try { enemy.setCurrentHp(enemy.getMaxHp()); } catch (Throwable ignored) {}

        Runnable backToMenu = () -> Platform.runLater(() -> openPostSelectionMenu(stage, player));

        Platform.runLater(() -> {
            BattleScene scene = new BattleScene(backToMenu, starterMon, enemy);
            stage.setScene(scene);
            stage.setFullScreen(true);
            stage.setResizable(true);
            stage.setMinWidth(960);
            stage.setMinHeight(560);
            stage.sizeToScene();
            stage.centerOnScreen();
            stage.show();
        });
    }

    private static void goToGameScene(Stage stage, Player player) {
        Scene overworld = new OverworldScene(stage, player);
        stage.setScene(overworld);
        stage.setFullScreen(true);
        stage.setResizable(true);
        stage.setMinWidth(960);
        stage.setMinHeight(540);
        stage.sizeToScene();
        stage.centerOnScreen();
        stage.show();
    }
}
