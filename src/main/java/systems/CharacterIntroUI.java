package systems;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import entities.Player;

public class CharacterIntroUI {

    public static Scene createIntroScene(Stage stage, Player player) {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #223, #446);");

        
        ImageView profImage = new ImageView();
        try {
            Image img = new Image(CharacterIntroUI.class.getResourceAsStream("/images/pr_antoine.png"));
            profImage.setImage(img);
            profImage.setFitWidth(150);
            profImage.setPreserveRatio(true);
        } catch (Exception e) {
            System.out.println("⚠️ Sprite du Pr Antoine introuvable !");
        }

        
        VBox dialogueBox = new VBox(10);
        dialogueBox.setStyle("-fx-background-color: rgba(0,0,0,0.6); -fx-padding: 10; -fx-border-color: white; -fx-border-width: 2;");
        dialogueBox.setAlignment(Pos.CENTER_LEFT);

        Label dialogue = new Label("");
        dialogue.setStyle("-fx-text-fill: white; -fx-font-size: 16px;");

        dialogueBox.getChildren().add(dialogue);

        
        String text = "Bonjour jeune développeur! Je suis Pr Antoine.\nBienvenue dans le monde d'Altermon !\nDans ce monde, trouver une alternance est devenu très compliqué ! \nTon objectif est de capturer un maximum d'Altermon. \nUn Altermon est une compétence technique de développeur, capture les et entraine les pour convaincre les RH de te faire signer un contrat d'alternance !";
        Timeline timeline = new Timeline();
        for (int i = 0; i <= text.length(); i++) {
            final int j = i;
            timeline.getKeyFrames().add(new KeyFrame(Duration.millis(50 * i), e -> dialogue.setText(text.substring(0, j))));
        }
        timeline.play();

        
        Button nextButton = new Button("Suivant");
        nextButton.setOnAction(e -> stage.setScene(CharacterCreationUI.createCharacterCreationScene(stage, player)));

        VBox container = new VBox(20, profImage, dialogueBox, nextButton);
        container.setAlignment(Pos.CENTER);

        root.getChildren().add(container);

        return new Scene(root, 600, 400);
    }
}
