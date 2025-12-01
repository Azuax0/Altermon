package systems;

import entities.Player;
import items.Item;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

/**
 * Simple inventaire plein écran pour consulter le sac du joueur.
 */
public class BagScene extends Scene {

    private final Player player;
    private final Runnable onClose;
    private final StackPane root;

    public BagScene(Stage stage, Player player, Runnable onClose) {
        super(new StackPane(), stage.getWidth(), stage.getHeight());
        this.player = player;
        this.onClose = onClose;
        this.root = (StackPane) getRoot();

        buildUI();
        setupInput();

        root.setOnMouseClicked(e -> root.requestFocus());
        root.requestFocus();
    }

    private void buildUI() {
        Rectangle background = new Rectangle();
        background.widthProperty().bind(root.widthProperty());
        background.heightProperty().bind(root.heightProperty());
        background.setFill(Color.rgb(8, 12, 26, 0.94));

        VBox card = new VBox(16);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(28));
        card.setMaxWidth(720);
        card.setStyle(
            "-fx-background-color: rgba(255,255,255,0.06);"
            + "-fx-background-radius: 18;"
            + "-fx-border-color: rgba(255,255,255,0.18);"
            + "-fx-border-radius: 18;"
        );

        Label title = new Label("Sac de " + (player != null ? player.getName() : ""));
        title.setTextFill(Color.WHITE);
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");

        VBox list = new VBox(10);
        list.setAlignment(Pos.TOP_CENTER);

        List<Item> items = new ArrayList<>();
        if (player != null && player.getBag() != null) {
            for (Item it : player.getBag()) {
                if (it != null && it.getQuantity() > 0) {
                    items.add(it);
                }
            }
        }

        if (items.isEmpty()) {
            Label empty = new Label("Ton sac est vide pour l'instant.");
            empty.setTextFill(Color.LIGHTGRAY);
            empty.setStyle("-fx-font-size: 18px;");
            empty.setWrapText(true);
            list.getChildren().add(empty);
        } else {
            for (Item item : items) {
                list.getChildren().add(buildItemRow(item));
            }
        }

        ScrollPane scroll = new ScrollPane(list);
        scroll.setFitToWidth(true);
        scroll.setPrefViewportHeight(420);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        Label hint = new Label("Échap / E pour revenir • Consultation uniquement hors combat");
        hint.setTextFill(Color.LIGHTGRAY);
        hint.setStyle("-fx-font-size: 14px;");
        hint.setWrapText(true);

        card.getChildren().addAll(title, scroll, hint);

        root.getChildren().addAll(background, card);
    }

    private HBox buildItemRow(Item item) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10, 14, 10, 14));
        row.setStyle(
            "-fx-background-color: linear-gradient(to right, rgba(255,255,255,0.08), rgba(255,255,255,0.02));"
            + "-fx-background-radius: 12;"
            + "-fx-border-color: rgba(255,255,255,0.16);"
            + "-fx-border-radius: 12;"
        );

        Label name = new Label(item.getName() + " x" + item.getQuantity());
        name.setTextFill(Color.WHITE);
        name.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label desc = new Label(item.getDescription());
        desc.setTextFill(Color.LIGHTGRAY);
        desc.setStyle("-fx-font-size: 14px;");
        desc.setWrapText(true);
        desc.setMaxWidth(380);

        row.getChildren().addAll(name, desc);
        return row;
    }

    private void setupInput() {
        addEventHandler(KeyEvent.KEY_PRESSED, e -> {
            KeyCode code = e.getCode();
            if (code == KeyCode.ESCAPE || code == KeyCode.E || code == KeyCode.BACK_SPACE) {
                if (onClose != null) onClose.run();
                e.consume();
            }
        });
    }
}
