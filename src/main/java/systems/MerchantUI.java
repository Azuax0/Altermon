package systems;

import entities.Player;
import items.Cafe;
import items.GitBall;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Petite fenêtre pour récupérer des objets auprès d'un marchand.
 */
public class MerchantUI {

    public static void open(Player player, String merchantName) {
        Stage stage = new Stage();
        stage.setTitle("Boutique de " + (merchantName == null ? "marchand" : merchantName));
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setResizable(false);

        VBox root = new VBox(12);
        root.setPadding(new Insets(16));
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: #0f1b33;");

        Label title = new Label("Que souhaites-tu récupérer ?");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");

        Label qtyLabel = new Label("Quantité :");
        qtyLabel.setStyle("-fx-text-fill: #dce3f0; -fx-font-size: 14px;");

        Spinner<Integer> qtySpinner = new Spinner<>();
        qtySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 99, 1));
        qtySpinner.setEditable(true);
        qtySpinner.setMaxWidth(Double.MAX_VALUE);

        Label status = new Label("");
        status.setStyle("-fx-text-fill: #c8e6c9; -fx-font-size: 14px;");

        Button gitBall = new Button("Prendre une GitBall");
        gitBall.setMaxWidth(Double.MAX_VALUE);
        gitBall.setStyle(buttonStyle());
        gitBall.setOnAction(e -> {
            if (player != null) {
                int qty = safeQty(qtySpinner);
                GitBall gb = new GitBall();
                gb.setQuantity(qty);
                player.addItem(gb);
                status.setText("Tu obtiens " + qty + " GitBall" + (qty > 1 ? "s" : "") + " !");
            } else {
                status.setText("Aucun joueur pour recevoir l'objet.");
            }
        });

        Button cafe = new Button("Prendre un Café");
        cafe.setMaxWidth(Double.MAX_VALUE);
        cafe.setStyle(buttonStyle());
        cafe.setOnAction(e -> {
            if (player != null) {
                int qty = safeQty(qtySpinner);
                Cafe c = new Cafe();
                c.setQuantity(qty);
                player.addItem(c);
                status.setText("Tu obtiens " + qty + " Café" + (qty > 1 ? "s" : "") + " !");
            } else {
                status.setText("Aucun joueur pour recevoir l'objet.");
            }
        });

        Button close = new Button("Fermer");
        close.setMaxWidth(Double.MAX_VALUE);
        close.setStyle("-fx-background-color: #23395d; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8;");
        close.setOnAction(e -> stage.close());

        root.getChildren().addAll(title, qtyLabel, qtySpinner, gitBall, cafe, status, close);

        Scene scene = new Scene(root, 360, 260);
        stage.setScene(scene);
        stage.show();
    }

    private static String buttonStyle() {
        return "-fx-font-size: 16px; -fx-text-fill: #0f1b33; "
             + "-fx-background-radius: 10; -fx-background-color: #f1b04f;";
    }

    private static int safeQty(Spinner<Integer> spinner) {
        try {
            return Math.max(1, Math.min(99, spinner.getValue()));
        } catch (Exception e) {
            return 1;
        }
    }
}
