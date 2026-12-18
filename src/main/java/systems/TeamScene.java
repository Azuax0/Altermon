package systems;

import entities.AlterMonCreature;
import entities.Player;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.io.InputStream;
import items.Cafe;
import items.Item;

public class TeamScene extends Scene {

    private final Player player;
    private final Runnable onClose;
    private final StackPane root;
    private final List<HBox> rows = new ArrayList<>();
    private int selectedIndex = 0;
    private int swapIndex = -1;
    private Label statusLabel;

    public TeamScene(Stage stage, Player player, Runnable onClose) {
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
        background.setFill(Color.rgb(10, 20, 40, 0.95));

        VBox mainBox = new VBox(20);
        mainBox.setAlignment(Pos.TOP_CENTER);
        mainBox.setPadding(new Insets(40, 40, 40, 40));

        Label title = new Label("Équipe de " + (player != null ? player.getName() : ""));
        title.setTextFill(Color.WHITE);
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");

        VBox listBox = new VBox(10);
        listBox.setAlignment(Pos.TOP_CENTER);
        listBox.setId("listBox"); // utilisé plus tard pour le refresh

        if (player == null || player.getTeam() == null || player.getTeam().isEmpty()) {
            Label empty = new Label("Aucun AlterMon dans l'équipe.");
            empty.setTextFill(Color.LIGHTGRAY);
            empty.setStyle("-fx-font-size: 18px;");
            listBox.getChildren().add(empty);
        } else {
            for (int i = 0; i < player.getTeam().size(); i++) {
                AlterMonCreature mon = player.getTeam().get(i);
                if (mon == null) continue;

                HBox row = buildRow(i, mon);
                rows.add(row);
                listBox.getChildren().add(row);
            }
        }

        Label hint = new Label("↑/↓ ou Z/S pour naviguer • Entrée pour échanger • E/Échap pour quitter");
        hint.setTextFill(Color.LIGHTGRAY);
        hint.setStyle("-fx-font-size: 14px;");
        hint.setPadding(new Insets(20, 0, 0, 0));

        HBox actions = new HBox(12);
        actions.setAlignment(Pos.CENTER);
        Button useCafe = new Button("Utiliser un Café");
        useCafe.setOnAction(e -> useCafeOnSelected());
        actions.getChildren().add(useCafe);

        statusLabel = new Label("");
        statusLabel.setTextFill(Color.LIGHTGOLDENRODYELLOW);
        statusLabel.setStyle("-fx-font-size: 13px;");

        mainBox.getChildren().addAll(title, listBox, actions, statusLabel, hint);
        root.getChildren().addAll(background, mainBox);

        updateSelection();
    }

    private HBox buildRow(int index, AlterMonCreature mon) {
        HBox row = new HBox(15);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 16, 8, 16));

        Label slotLabel = new Label(String.valueOf(index + 1));
        slotLabel.setTextFill(Color.WHITE);
        slotLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        ImageView icon = loadMonIcon(mon);

        Label nameLabel = new Label(mon.getName());
        nameLabel.setTextFill(Color.WHITE);
        nameLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label typeLabel = new Label("Type : " + mon.getType());
        typeLabel.setTextFill(Color.LIGHTGRAY);
        typeLabel.setStyle("-fx-font-size: 16px;");

        Label hpLabel = new Label("PV : " + mon.getCurrentHp() + " / " + mon.getMaxHp());
        hpLabel.setTextFill(Color.LIGHTGRAY);
        hpLabel.setStyle("-fx-font-size: 16px;");

        Label levelLabel = new Label("Niv : " + mon.getLevel());
        levelLabel.setTextFill(Color.LIGHTGOLDENRODYELLOW);
        levelLabel.setStyle("-fx-font-size: 16px");

        row.getChildren().addAll(slotLabel, icon, nameLabel, typeLabel, hpLabel, levelLabel);
        return row;
    }

    private ImageView loadMonIcon(AlterMonCreature mon) {
        String base = entities.altermon.SpeciesCatalog.spriteBase(mon.getName());
        String path = "/images/" + base + "Front.png";
        ImageView iv = loadSprite(path, 72, 72);
        if (iv == null) iv = loadSprite("/images/enemy_front.png", 72, 72);
        if (iv != null) iv.setPreserveRatio(true);
        return iv != null ? iv : new ImageView();
    }

    private ImageView loadSprite(String path, double w, double h) {
        try (InputStream in = getClass().getResourceAsStream(path)) {
            if (in == null) return null;
            Image img = new Image(in);
            if (img.isError()) return null;
            ImageView iv = new ImageView(img);
            iv.setFitWidth(w);
            iv.setFitHeight(h);
            iv.setPreserveRatio(true);
            return iv;
        } catch (Exception e) {
            return null;
        }
    }

    private void setupInput() {
        addEventHandler(KeyEvent.KEY_PRESSED, e -> {
            KeyCode code = e.getCode();

            if (code == KeyCode.UP || code == KeyCode.Z || code == KeyCode.W) {
                moveSelection(-1);
                e.consume();
                return;
            }

            if (code == KeyCode.DOWN || code == KeyCode.S) {
                moveSelection(1);
                e.consume();
                return;
            }

            // ---- Swap ----
            if (code == KeyCode.ENTER) {
                handleSwap();
                e.consume();
                return;
            }

            // ---- Quitte ----
            if (code == KeyCode.ESCAPE || code == KeyCode.E || code == KeyCode.BACK_SPACE) {
                if (onClose != null) onClose.run();
                e.consume();
            }
        });
    }

    private void moveSelection(int delta) {
        if (rows.isEmpty()) return;

        selectedIndex += delta;
        if (selectedIndex < 0) selectedIndex = rows.size() - 1;
        if (selectedIndex >= rows.size()) selectedIndex = 0;

        updateSelection();
    }

    private void updateSelection() {
        for (int i = 0; i < rows.size(); i++) {
            HBox row = rows.get(i);

            if (i == swapIndex) {
                row.setStyle(
                    "-fx-background-color: rgba(135,206,250,0.35);"
                    + "-fx-background-radius: 8;"
                    + "-fx-border-color: rgb(135,206,250);"
                    + "-fx-border-width: 2;"
                    + "-fx-border-radius: 8;"
                );
            }
            else if (i == selectedIndex) {
                row.setStyle(
                    "-fx-background-color: rgba(255,255,255,0.20);"
                    + "-fx-background-radius: 8;"
                    + "-fx-border-color: white;"
                    + "-fx-border-radius: 8;"
                    + "-fx-border-width: 2;"
                );
            } else {
                row.setStyle("-fx-background-color: transparent;");
            }
        }
    }

    private void handleSwap() {
        if (rows.isEmpty()) return;

        if (swapIndex == -1) {
            swapIndex = selectedIndex;
        } else {
            var team = player.getTeam();

            AlterMonCreature temp = team.get(swapIndex);
            team.set(swapIndex, team.get(selectedIndex));
            team.set(selectedIndex, temp);

            swapIndex = -1;

            rebuildRows();
        }

        updateSelection();
    }

    private void rebuildRows() {
        VBox listBox = (VBox) ((VBox) root.getChildren().get(1)).getChildren().get(1);

        rows.clear();
        listBox.getChildren().clear();

        for (int i = 0; i < player.getTeam().size(); i++) {
            AlterMonCreature mon = player.getTeam().get(i);
            HBox row = buildRow(i, mon);
            rows.add(row);
            listBox.getChildren().add(row);
        }
    }

    private void useCafeOnSelected() {
        if (player == null || player.getTeam() == null || player.getTeam().isEmpty()) {
            setStatus("Équipe vide.");
            return;
        }
        if (selectedIndex < 0 || selectedIndex >= player.getTeam().size()) {
            setStatus("Aucun Altermon sélectionné.");
            return;
        }
        AlterMonCreature mon = player.getTeam().get(selectedIndex);
        if (mon == null) {
            setStatus("Altermon invalide.");
            return;
        }
        if (mon.isKO()) {
            setStatus(mon.getName() + " est KO, utilise un soin en combat.");
            return;
        }
        if (mon.getCurrentHp() >= mon.getMaxHp()) {
            setStatus(mon.getName() + " est déjà au maximum.");
            return;
        }
        Cafe cafe = findCafe();
        if (cafe == null) {
            setStatus("Aucun Café dans le sac.");
            return;
        }
        int before = mon.getCurrentHp();
        cafe.use(mon);
        cafe.consumeOne();
        if (cafe.getQuantity() <= 0) {
            player.getBag().remove(cafe);
        }
        int heal = mon.getCurrentHp() - before;
        setStatus("Café utilisé sur " + mon.getName() + " (+" + heal + " PV).");
        rebuildRows();
        updateSelection();
    }

    private Cafe findCafe() {
        if (player == null || player.getBag() == null) return null;
        for (Item it : player.getBag()) {
            if (it instanceof Cafe cafe && cafe.getQuantity() > 0) {
                return cafe;
            }
        }
        return null;
    }

    private void setStatus(String msg) {
        if (statusLabel != null) statusLabel.setText(msg == null ? "" : msg);
    }
}
