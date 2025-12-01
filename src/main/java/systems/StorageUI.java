package systems;

import entities.AlterMonCreature;
import entities.Player;
import entities.Type;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.Arrays;
import java.util.Locale;
import java.util.function.Predicate;

/**
 * Interface de gestion du stockage : filtrer, récupérer ou échanger des Altermon.
 */
public class StorageUI {

    public static void open(Player player) {
        Stage stage = new Stage();
        stage.setTitle("PC de Stockage - Altermon");
        stage.initModality(Modality.NONE);
        stage.setResizable(false);

        ObservableList<AlterMonCreature> storedData = FXCollections.observableArrayList(StorageSystem.getStored());
        FilteredList<AlterMonCreature> filteredStored = new FilteredList<>(storedData, m -> true);
        ObservableList<AlterMonCreature> teamData = FXCollections.observableArrayList(
                player != null && player.getTeam() != null ? player.getTeam() : FXCollections.observableArrayList()
        );

        // Filtres
        TextField search = new TextField();
        search.setPromptText("Filtrer par nom...");

        ComboBox<Type> typeFilter = new ComboBox<>();
        typeFilter.getItems().add(null); // "Tous"
        typeFilter.getItems().addAll(Arrays.asList(Type.values()));
        typeFilter.setPromptText("Type (tous)");

        Spinner<Integer> minLevel = new Spinner<>();
        minLevel.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1));
        minLevel.setEditable(true);

        Runnable applyFilter = () -> {
            String nameQuery = search.getText() == null ? "" : search.getText().trim().toLowerCase(Locale.ROOT);
            Type selectedType = typeFilter.getValue();
            int minLvl = Math.max(1, minLevel.getValue());

            Predicate<AlterMonCreature> pred = mon -> {
                if (mon == null) return false;
                if (!nameQuery.isEmpty() && !mon.getName().toLowerCase(Locale.ROOT).contains(nameQuery)) return false;
                if (selectedType != null && mon.getType() != selectedType) return false;
                if (mon.getLevel() < minLvl) return false;
                return true;
            };
            filteredStored.setPredicate(pred);
        };

        Button resetFilters = new Button("Réinitialiser");
        resetFilters.setOnAction(e -> {
            search.clear();
            typeFilter.setValue(null);
            minLevel.getValueFactory().setValue(1);
            applyFilter.run();
        });

        search.textProperty().addListener((obs, old, val) -> applyFilter.run());
        typeFilter.valueProperty().addListener((obs, old, val) -> applyFilter.run());
        minLevel.valueProperty().addListener((obs, old, val) -> applyFilter.run());
        applyFilter.run();

        // Listes
        ListView<AlterMonCreature> storedList = new ListView<>(filteredStored);
        storedList.setCellFactory(v -> new SimpleMonCell());
        storedList.setPrefHeight(320);

        ListView<AlterMonCreature> teamList = new ListView<>(teamData);
        teamList.setCellFactory(v -> new SimpleMonCell());
        teamList.setPrefHeight(320);

        Label status = new Label("Sélectionne un Altermon stocké puis un Altermon d'équipe pour échanger.");
        status.setStyle("-fx-text-fill: #1d3557;");

        // Actions
        Button btnSwap = new Button("Échanger (stock ↔ équipe)");
        btnSwap.setOnAction(e -> {
            AlterMonCreature storedSel = storedList.getSelectionModel().getSelectedItem();
            AlterMonCreature teamSel = teamList.getSelectionModel().getSelectedItem();
            if (storedSel == null || teamSel == null) {
                status.setText("Sélectionne un Altermon stocké et un Altermon d'équipe.");
                return;
            }
            if (StorageSystem.swapWithTeam(player, storedSel, teamSel)) {
                refreshLists(storedData, teamData, player);
                status.setText("Échange effectué : " + storedSel.getName() + " ↔ " + teamSel.getName());
            } else {
                status.setText("Échange impossible (sélections invalides ?).");
            }
        });

        Button btnTake = new Button("Prendre (si place en équipe)");
        btnTake.setOnAction(e -> {
            AlterMonCreature storedSel = storedList.getSelectionModel().getSelectedItem();
            if (storedSel == null) {
                status.setText("Choisis un Altermon stocké à prendre.");
                return;
            }
            if (player == null || player.getTeam() == null) {
                status.setText("Aucun joueur détecté.");
                return;
            }
            if (player.getTeam().size() >= 6) {
                status.setText("Équipe pleine (6). Échange requis.");
                return;
            }
            if (StorageSystem.moveFromStorageToTeam(player, storedSel)) {
                refreshLists(storedData, teamData, player);
                status.setText("Ajouté à l'équipe : " + storedSel.getName());
            } else {
                status.setText("Impossible d'ajouter (déjà pris ?).");
            }
        });

        Button btnStore = new Button("Envoyer au stockage");
        btnStore.setOnAction(e -> {
            AlterMonCreature teamSel = teamList.getSelectionModel().getSelectedItem();
            if (teamSel == null) {
                status.setText("Choisis un Altermon de l'équipe à stocker.");
                return;
            }
            if (StorageSystem.sendTeamMonToStorage(player, teamSel)) {
                refreshLists(storedData, teamData, player);
                status.setText("Envoyé au stockage : " + teamSel.getName());
            } else {
                status.setText("Impossible d'envoyer au stockage.");
            }
        });

        HBox actions = new HBox(10, btnSwap, btnTake, btnStore);
        actions.setAlignment(Pos.CENTER);
        actions.setPadding(new Insets(10, 0, 0, 0));

        // Layout filtres
        GridPane filters = new GridPane();
        filters.setHgap(10);
        filters.setVgap(6);
        filters.add(new Label("Nom :"), 0, 0);
        filters.add(search, 1, 0);
        filters.add(new Label("Type :"), 2, 0);
        filters.add(typeFilter, 3, 0);
        filters.add(new Label("Niveau min :"), 4, 0);
        filters.add(minLevel, 5, 0);
        filters.add(resetFilters, 6, 0);
        for (int i = 0; i < 7; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            if (i == 1) cc.setHgrow(Priority.ALWAYS);
            filters.getColumnConstraints().add(cc);
        }

        Label title = new Label("Gestion du stockage");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        HBox lists = new HBox(14);
        VBox leftBox = new VBox(6, new Label("Stockage"), storedList);
        VBox rightBox = new VBox(6, new Label("Équipe"), teamList);
        leftBox.setPrefWidth(340);
        rightBox.setPrefWidth(340);
        lists.getChildren().addAll(leftBox, rightBox);

        Button close = new Button("Fermer");
        close.setOnAction(e -> stage.close());

        VBox root = new VBox(12, title, filters, lists, actions, status, close);
        root.setPadding(new Insets(14));
        root.setStyle("-fx-background-color: #f7f9fc;");

        Scene scene = new Scene(root, 760, 560);
        stage.setScene(scene);
        stage.show();
    }

    private static void refreshLists(ObservableList<AlterMonCreature> storedData,
                                     ObservableList<AlterMonCreature> teamData,
                                     Player player) {
        storedData.setAll(StorageSystem.getStored());
        if (player != null && player.getTeam() != null) {
            teamData.setAll(player.getTeam());
        } else {
            teamData.clear();
        }
    }

    private static class SimpleMonCell extends ListCell<AlterMonCreature> {
        @Override
        protected void updateItem(AlterMonCreature item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setText(null);
            } else {
                String label = item.getName()
                        + " — NIV " + item.getLevel()
                        + " — " + item.getType()
                        + " — PV " + item.getCurrentHp() + "/" + item.getMaxHp();
                setText(label);
            }
        }
    }
}
