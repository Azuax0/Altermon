package dialogues;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import entities.Player;

public class DialogueUI {

    public static Scene createIntroDialogue(Stage stage, Player player) {
        
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #88c, #446);"); // fond simple

        
        ImageView prAntoineSprite = new ImageView();
        try {
            Image sprite = new Image(DialogueUI.class.getResourceAsStream("/images/pr_antoine.png"));
            prAntoineSprite.setImage(sprite);
            prAntoineSprite.setFitWidth(150);
            prAntoineSprite.setPreserveRatio(true);
        } catch (Exception e) {
            System.out.println("⚠️ Sprite Pr Antoine introuvable !");
        }

       
        VBox dialogueBox = new VBox();
        dialogueBox.setStyle("-fx-background-color: rgba(0,0,0,0.7); -fx-padding: 15; -fx-border-color: white; -fx-border-width: 2;");
        dialogueBox.setPrefHeight(120);

        Label dialogueLabel = new Label();
        dialogueLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16px;");
        dialogueLabel.setWrapText(true);

        dialogueBox.getChildren().add(dialogueLabel);

        HBox content = new HBox(10, prAntoineSprite, dialogueBox);
        content.setPadding(new Insets(20));
        content.setAlignment(Pos.BOTTOM_LEFT);

        root.setCenter(content);

       
        String texte = "Bonjour ! Bienvenue dans le monde d'Altermon !\n" +
                       "Je suis le Professeur Antoine, et je vais te donner ton premier Altermon.";

        
        final int[] index = {0};
        Timeline timeline = new Timeline();
        timeline.setCycleCount(Timeline.INDEFINITE);
        KeyFrame keyFrame = new KeyFrame(Duration.millis(30), event -> {
            if (index[0] < texte.length()) {
                dialogueLabel.setText(texte.substring(0, index[0] + 1));
                index[0]++;
            } else {
                timeline.stop();
            }
        });
        timeline.getKeyFrames().add(keyFrame);
        timeline.play();

        return new Scene(root, 600, 300);
    }
}
