package systems;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import entities.*;

public class IntroUI {

    public static Scene createStarterScene(Stage stage, Player player) {
        // Boîte de dialogue Pr Antoine
        Label dialogue = new Label("Bonjour jeune développeur! Je suis Pr Antoine.\nBienvenue dans le monde d'Altermon !\nDans ce monde, trouver une alternance est devenu très compliqué ! \nTon objectif est de capturer un maximum d'Altermon. \nUn Altermon est une compétence technique de développeur, capture les et entraine les pour convaincre les RH de te faire signer un contrat d'alternance !");
        dialogue.setStyle("-fx-background-color: white; -fx-padding: 10; -fx-border-color: black;");

        ImageView prAntoine = new ImageView(new Image(
            IntroUI.class.getResourceAsStream("/images/pr_antoine.png")));
        prAntoine.setFitWidth(150);
        prAntoine.setFitHeight(150);
        prAntoine.setPreserveRatio(true);

        HBox dialogueBox = new HBox(10, prAntoine, dialogue);
        dialogueBox.setAlignment(Pos.CENTER);

        // Choix du sexe
        Label genderLabel = new Label("Choisis ton sexe :");
        ImageView maleSprite = new ImageView(new Image(
            IntroUI.class.getResourceAsStream("/images/Male.png")));
        ImageView femaleSprite = new ImageView(new Image(
            IntroUI.class.getResourceAsStream("/images/Female.png")));
        maleSprite.setFitWidth(80);
        maleSprite.setFitHeight(80);
        femaleSprite.setFitWidth(80);
        femaleSprite.setFitHeight(80);

        Button maleButton = new Button("Masculin", maleSprite);
        Button femaleButton = new Button("Féminin", femaleSprite);

        HBox sexeBox = new HBox(20, maleButton, femaleButton);
        sexeBox.setAlignment(Pos.CENTER);

        maleButton.setOnAction(e -> {
            player.setGender("Masculin");
            showStarterChoice(stage, player);
        });

        femaleButton.setOnAction(e -> {
            player.setGender("Féminin");
            showStarterChoice(stage, player);
        });

        VBox layout = new VBox(20, dialogueBox, genderLabel, sexeBox);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: linear-gradient(to bottom, #a0d8f1, #ffffff);");

        return new Scene(layout, 600, 400);
    }

    private static void showStarterChoice(Stage stage, Player player) {
        // Label de choix starter
        Label label = new Label("Choisis ton premier AlterMon :");

        // Boutons pour les starters
        AlterMonCreature reactix = new AlterMonCreature("Reactix", Type.FEU, 5, 50);
        AlterMonCreature springFlow = new AlterMonCreature("SpringFlow", Type.EAU, 5, 55);
        AlterMonCreature dockeroot = new AlterMonCreature("Dockeroot", Type.PLANTE, 5, 60);

        Button btnReactix = new Button("Reactix (Feu)");
        Button btnSpringFlow = new Button("SpringFlow (Eau)");
        Button btnDockeroot = new Button("Dockeroot (Plante)");

        btnReactix.setOnAction(e -> {
            player.setStarter(reactix);
            goToGame(stage, player);
        });

        btnSpringFlow.setOnAction(e -> {
            player.setStarter(springFlow);
            goToGame(stage, player);
        });

        btnDockeroot.setOnAction(e -> {
            player.setStarter(dockeroot);
            goToGame(stage, player);
        });

        VBox starterBox = new VBox(15, label, btnReactix, btnSpringFlow, btnDockeroot);
        starterBox.setAlignment(Pos.CENTER);

        StackPane root = new StackPane(starterBox);
        Scene scene = new Scene(root, 600, 400);
        stage.setScene(scene);
    }

    private static void goToGame(Stage stage, Player player) {
        // Transition vers le premier écran du jeu
        stage.setScene(GameUI.createPlayerScene(stage)); // Exemple
        System.out.println("Aventure démarrée pour " + player.getName() + ", sexe : " + player.getGender()
                + ", starter : " + player.getStarter().getName());
    
                AltermonState.setPlayer(player);
            }
}
