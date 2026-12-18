package systems;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class GameMenuUI {


    //ATTRIBUTES
    private final StackPane root;
    private boolean visible = false;
    private final VBox menuBox;
    private final Rectangle background;

    //CONSTRUCTOR
    public GameMenuUI(StackPane root, Runnable onSave, Runnable onQuit, Runnable onReturnMainMenu, Runnable onSettings, Runnable onShowAltermons, Runnable onShowBag) {
        this.root = root;

        // Fond semi transparent
        background = new Rectangle(1920, 1080, Color.rgb(0, 0, 0, 0.65));
        background.widthProperty().bind(root.widthProperty());
        background.heightProperty().bind(root.heightProperty());

        // Création des boutons
        Button btnResume = new Button("Reprendre");
        Button btnAltermons = new Button("Mes Altermons");
        Button btnBag = new Button("Mon Sac");
        Button btnSave = new Button("Sauvegarder");
        Button btnSettings = new Button("Paramètres");
        Button btnMain = new Button("Menu principal");
        Button btnQuit = new Button("Quitter le jeu");

        // Callbacks
        btnResume.setOnAction(e -> hide());
        btnAltermons.setOnAction(e -> onShowAltermons.run());
        btnBag.setOnAction(e -> onShowBag.run());
        btnSave.setOnAction(e -> onSave.run());
        btnSettings.setOnAction(e -> onSettings.run());
        btnMain.setOnAction(e -> onReturnMainMenu.run());
        btnQuit.setOnAction(e -> onQuit.run());

        // Style
        for (Button b : new Button[]{btnResume, btnAltermons, btnBag, btnSettings, btnSave, btnMain, btnQuit}) {
            b.setPrefWidth(300);
        }

        menuBox = new VBox(20, btnResume, btnAltermons, btnBag, btnSave, btnSettings, btnMain, btnQuit);
        menuBox.setAlignment(Pos.CENTER);
        menuBox.setMaxSize(380, 540);
        menuBox.setStyle("-fx-background-color: #142e3e; -fx-background-radius: 18; -fx-padding: 24;");

        StackPane.setAlignment(menuBox, Pos.CENTER);

        menuBox.setVisible(false);
        background.setVisible(false);

        root.getChildren().addAll(background, menuBox);
    }

    //METHODS
    public void toggle() {
        if (visible) hide(); else show();
    }

    public void show() {
        visible = true;
        background.toFront();
        menuBox.toFront();
        background.setVisible(true);
        menuBox.setVisible(true);
    }

    public void hide() {
        visible = false;
        background.setVisible(false);
        menuBox.setVisible(false);
    }

    public boolean isVisible() {
        return visible;
    }
}

