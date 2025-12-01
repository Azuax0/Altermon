package systems;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import entities.*;

public class GameUI {

    // === MENU DU JOUEUR AVANT LE JEU ===
    public static Scene createPlayerScene(Stage stage) {
        Player player = AltermonState.getPlayer();

        // --- Arrière-plan ---
        ImageView background = new ImageView();
        try {
            Image img = new Image(GameUI.class.getResourceAsStream("/images/game_background.png"));
            background.setImage(img);
            background.setFitWidth(600);
            background.setFitHeight(400);
            background.setPreserveRatio(true);
        } catch (Exception e) {
            System.out.println("Image de fond introuvable !");
        }

        // --- Sprite du starter ---
        ImageView starterSprite = new ImageView();
        if (player.getStarter() != null) {
            try {
                String spritePath = "/images/starters/" + player.getStarter().getName().toLowerCase() + ".png";
                Image sprite = new Image(GameUI.class.getResourceAsStream(spritePath));
                starterSprite.setImage(sprite);
                starterSprite.setFitWidth(120);
                starterSprite.setFitHeight(120);
                starterSprite.setPreserveRatio(true);
            } catch (Exception e) {
                System.out.println("Sprite du starter introuvable !");
            }
        }

        // --- Infos joueur ---
        Label playerInfo = new Label();
        playerInfo.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");
        updateInfoPlayer(player, playerInfo);

        // --- Boutons ---
        Button teamButton = new Button("Afficher mon équipe");
        teamButton.setOnAction(e -> updateInfoPlayer(player, playerInfo));

        Button startButton = new Button("Commencer l'aventure");
        startButton.setOnAction(e -> {
            System.out.println("➡️ Début de l'aventure !");
            Scene gameScene = createGameScene(stage, player);
            stage.setScene(gameScene);
            
        });

        Button leaveButton = new Button("Quitter");
        leaveButton.setOnAction(e -> stage.close());

        VBox menuBox = new VBox(15, starterSprite, playerInfo, teamButton, startButton, leaveButton);
        menuBox.setAlignment(Pos.CENTER);
        menuBox.setStyle("-fx-background-color: rgba(0,0,0,0.4); -fx-padding: 10; -fx-background-radius: 10;");

        StackPane root = new StackPane(background, menuBox);
        root.setAlignment(Pos.CENTER);

        return new Scene(root, 600, 400);
    }

    // === INFOS JOUEUR ===
    private static void updateInfoPlayer(Player player, Label label) {
        StringBuilder sb = new StringBuilder();
        sb.append("Nom : ").append(player.getName()).append("\n");
        sb.append("Sexe : ").append(player.getGender()).append("\n");
        if (player.getStarter() != null) {
            sb.append("Starter : ").append(player.getStarter().getName()).append("\n");
        }
        sb.append("Équipe :\n");
        for (AlterMonCreature a : player.getTeam()) {
            sb.append("- ").append(a.getName()).append(" (Type: ").append(a.getType()).append(")\n");
        }
        label.setText(sb.toString());
    }

    // === SCÈNE DE JEU ===
    public static Scene createGameScene(Stage stage, Player player) {
        System.out.println("➡️ Chargement de la scène d'overworld (JSON)...");
        return new OverworldScene(stage, player);
    }
}
