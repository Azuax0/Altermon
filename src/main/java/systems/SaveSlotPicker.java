package systems;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

/**
 * Fenêtre modale simple pour choisir un slot de sauvegarde.
 */
public class SaveSlotPicker {

    public static void open(Stage owner, Consumer<Integer> onSelect) {
        open(owner, "Sélectionne un slot", null, onSelect);
    }

    public static void open(Stage owner, String titleText, String subtitle, Consumer<Integer> onSelect) {
        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Choisir une sauvegarde");
        stage.setResizable(false);

        VBox root = new VBox(10);
        root.setPadding(new Insets(12));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #0f1b33;");

        Label title = new Label(titleText == null ? "Sélectionne un slot" : titleText);
        title.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");

        Label sub = null;
        if (subtitle != null && !subtitle.isBlank()) {
            sub = new Label(subtitle);
            sub.setStyle("-fx-text-fill: #dce3f0; -fx-font-size: 13px;");
            sub.setWrapText(true);
        }

        VBox slotsBox = new VBox(8);
        slotsBox.setAlignment(Pos.CENTER);

        for (int i = 1; i <= SaveSystem.maxSlots(); i++) {
            SaveSystem.SlotSummary info = SaveSystem.getSlotSummary(i);
            Button b = new Button(slotLabel(info));
            b.setMaxWidth(Double.MAX_VALUE);
            b.setStyle("-fx-background-radius: 8; -fx-padding: 10; -fx-font-size: 14px; -fx-text-alignment: left;");
            final int slot = i;
            b.setOnAction(e -> {
                if (onSelect != null) onSelect.accept(slot);
                stage.close();
            });
            slotsBox.getChildren().add(b);
        }

        Button cancel = new Button("Annuler");
        cancel.setOnAction(e -> stage.close());

        HBox actions = new HBox(10, cancel);
        actions.setAlignment(Pos.CENTER_RIGHT);

        if (sub != null) {
            root.getChildren().addAll(title, sub, slotsBox, actions);
        } else {
            root.getChildren().addAll(title, slotsBox, actions);
        }

        Scene scene = new Scene(root, 380, 260);
        stage.setScene(scene);
        stage.showAndWait();
    }

    private static String slotLabel(SaveSystem.SlotSummary info) {
        StringBuilder sb = new StringBuilder();
        sb.append("Slot ").append(info.slot()).append(" — ");
        if (!info.exists()) {
            sb.append("Vide");
        } else {
            sb.append(info.playerName());
            if (info.savedAt() > 0) {
                String date = DateTimeFormatter.ofPattern("dd/MM HH:mm")
                        .withZone(ZoneId.systemDefault())
                        .format(Instant.ofEpochMilli(info.savedAt()));
                sb.append(" (dernière sauvegarde ").append(date).append(")");
            }
        }
        return sb.toString();
    }
}
