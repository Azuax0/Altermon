package systems;

import entities.Player;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;
import systems.GameUI;

public class CharacterCreationUI {

    public static Scene createCharacterCreationScene(Stage stage, Player player) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #2b2d42, #1a1c2e);");
        root.setPadding(new Insets(20));

        
        Label title = new Label("Création de ton AlterDresseur");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");

        
        Label nameLabel = new Label("Entre ton nom :");
        nameLabel.setStyle("-fx-text-fill: #ddd;");
        TextField nameField = new TextField();
        nameField.setPromptText("Ton pseudo d'alternant...");
        nameField.setMaxWidth(300);
        nameField.setStyle("-fx-background-radius: 8; -fx-padding: 6; -fx-background-color: #fff; -fx-font-size: 14px;");

        
        Label errorLabel = new Label("");
        errorLabel.setStyle("-fx-text-fill: transparent; -fx-font-size: 13px;");

        
        Label genderLabel = new Label("Choisis ton avatar :");
        genderLabel.setStyle("-fx-text-fill: #ddd;");

        ImageView maleSprite = createSprite("/images/Male.png");
        ImageView femaleSprite = createSprite("/images/Female.png");

        Button maleButton = new Button("", maleSprite);
        Button femaleButton = new Button("", femaleSprite);
        maleButton.setStyle("-fx-background-color: transparent;");
        femaleButton.setStyle("-fx-background-color: transparent;");

        HBox genderBox = new HBox(20, maleButton, femaleButton);
        genderBox.setAlignment(Pos.CENTER);

        final String[] selectedGender = {null};

        
        DropShadow selectionShadow = new DropShadow(20, Color.GOLD);
        selectionShadow.setSpread(0.4);

        maleButton.setOnAction(e -> {
            selectedGender[0] = "Homme";
            maleButton.setEffect(selectionShadow);
            femaleButton.setEffect(null);
            errorLabel.setText("");
            errorLabel.setStyle("-fx-text-fill: transparent;");
            updateValidateState(nameField, selectedGender[0], validateButtonRef);
        });

        femaleButton.setOnAction(e -> {
            selectedGender[0] = "Femme";
            femaleButton.setEffect(selectionShadow);
            maleButton.setEffect(null);
            errorLabel.setText("");
            errorLabel.setStyle("-fx-text-fill: transparent;");
            updateValidateState(nameField, selectedGender[0], validateButtonRef);
        });

        
        Button validateButton = new Button("Valider");
        validateButton.setStyle("""
                -fx-background-color: #4caf50;
                -fx-text-fill: white;
                -fx-font-weight: bold;
                -fx-background-radius: 10;
                -fx-padding: 8 20;
                """);
        
        validateButton.setDisable(true);

        
        validateButtonRef = validateButton; 

        
        nameField.textProperty().addListener((obs, oldText, newText) -> {
            updateValidateState(nameField, selectedGender[0], validateButtonRef);
           
            if (!newText.trim().isEmpty()) {
                errorLabel.setText("");
                errorLabel.setStyle("-fx-text-fill: transparent;");
            }
        });

        
        nameField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER && !validateButtonRef.isDisabled()) {
                validateButtonRef.fire();
            }
        });

        validateButton.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty() || selectedGender[0] == null) {
                errorLabel.setText("⚠️ Choisis un nom et un avatar !");
                errorLabel.setStyle("-fx-text-fill: #ff6666; -fx-font-weight: bold;");
                return;
            }

            
            player.setName(name);
            player.setGender(selectedGender[0]);

            
            // Positionne le joueur à la maison et lance directement l'overworld
            player.setCurrentMap(systems.TeleportConfig.MAP_PLAYER_HOUSE);
            player.setTilePosition(4, 8);

            Scene next = GameUI.createGameScene(stage, player);
            FadeTransition ft = new FadeTransition(Duration.millis(400), root);
            ft.setFromValue(1.0);
            ft.setToValue(0.0);
            ft.setOnFinished(ev -> {
                stage.setScene(next);
               
                FadeTransition fin = new FadeTransition(Duration.millis(400), next.getRoot());
                fin.setFromValue(0.0);
                fin.setToValue(1.0);
                fin.play();
            });
            ft.play();
        });

        VBox centerBox = new VBox(12, title, nameLabel, nameField, errorLabel, genderLabel, genderBox, validateButton);
        centerBox.setAlignment(Pos.CENTER);

        root.setCenter(centerBox);

        
        FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.9), root);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();

        return new Scene(root, 600, 400);
    }

    
    private static ImageView createSprite(String path) {
        ImageView sprite = new ImageView();
        try {
            Image img = new Image(CharacterCreationUI.class.getResourceAsStream(path));
            sprite.setImage(img);
            sprite.setFitWidth(120);
            sprite.setPreserveRatio(true);
        } catch (Exception e) {
            System.out.println("⚠️ Sprite introuvable : " + path);
        }
        return sprite;
    }

    
    private static Button validateButtonRef;

    private static void updateValidateState(TextField nameField, String selectedGender, Button validateBtn) {
        if (validateBtn == null) return;
        boolean nameOk = nameField.getText() != null && !nameField.getText().trim().isEmpty();
        boolean genderOk = selectedGender != null;
        validateBtn.setDisable(!(nameOk && genderOk));
    }
}
