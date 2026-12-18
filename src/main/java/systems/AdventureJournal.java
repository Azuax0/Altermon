package systems;

import entities.Player;
import entities.altermon.SpeciesCatalog;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/** A field journal available from exploration, with no save or scene side effects. */
public final class AdventureJournal {
    private AdventureJournal() { }

    public static Scene create(Stage stage, Player player, Runnable close) {
        player.getAdventure().updateCollection(player);
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #102a35; -fx-font-family: 'Segoe UI';");
        root.setPadding(new Insets(24));
        Label title = label("CARNET DE VOYAGE", 28, "#fff2c4");
        Label subtitle = label("Les Échos du réseau  ·  " + player.getName(), 15, "#9acac3");
        Button back = new Button("Reprendre l'aventure  ·  J / Échap");
        back.setOnAction(e -> close.run());
        HBox head = new HBox(24, new VBox(4, title, subtitle), new Region(), back);
        HBox.setHgrow(head.getChildren().get(1), Priority.ALWAYS);
        head.setAlignment(Pos.CENTER_LEFT); head.setPadding(new Insets(0, 0, 20, 0));
        root.setTop(head);
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().addAll(new Tab("Aventure", scroll(quest(player))),
                new Tab("Carte de la région", scroll(region(player))),
                new Tab("Bestiaire des Échos", scroll(bestiary(player))));
        root.setCenter(tabs);
        Scene scene = new Scene(root, stage.getWidth(), stage.getHeight());
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.J || e.getCode() == KeyCode.ESCAPE) close.run();
        });
        return scene;
    }

    private static VBox quest(Player player) {
        VBox box = content();
        box.getChildren().addAll(label("Un chant oublié, trois fragments", 25, "#fff2c4"),
            label("Depuis que les archives de Clairval se sont tues, les Altermons suivent d'étranges lueurs. "
                + "Lise pense que les marées, les racines et les pierres ont conservé la mémoire du réseau. "
                + "Retrouve leurs gardiens et redonne aux habitants leur histoire commune.", 17, "#d4e7e4"),
            card("Prochaine étape", player.getAdventure().objective(), "#eac774"));
        String[] names = {"La carte de Lise", "L'Écho des Marées", "L'Écho des Racines", "Les archives de Clairval"};
        String[] descriptions = {"Rheine · Parle à la Cartographe, puis emprunte le passage vers Port Boucle.",
            "Port Boucle · Mira éprouve ta maîtrise des types. Récompense : 3 GitBalls et 2 Cafés.",
            "Bois de la Mémoire · Elio veille sur les anciens sentiers. Récompense : 3 GitBalls et 2 Cafés.",
            "Clairval · Nox protège le dernier Écho. Récompense : 8 GitBalls et 2 Cafés."};
        for (int i = 0; i < names.length; i++) {
            boolean done = player.getAdventure().chapter() > i;
            box.getChildren().add(card((done ? "✓  " : (i + 1) + "  ") + names[i], descriptions[i], done ? "#82d8af" : "#b7ced2"));
        }
        box.getChildren().add(card("Conseils de terrain", "Maj : courir · E / Entrée : parler · J : carnet · F5 : sauvegarder.\n"
            + "Marine et Lucien soignent gratuitement ton équipe et enregistrent ton point de retour. "
            + "En combat, Garde amortit le prochain coup et prépare une riposte. Affaiblis les Altermons sauvages avant de lancer une GitBall.", "#97c6ed"));
        return box;
    }

    private static VBox region(Player player) {
        VBox box = content();
        box.getChildren().add(label("Les chemins de la région", 25, "#fff2c4"));
        String[][] places = {
            {"Epitown", "Epitown", "Le village de départ : laboratoire, maisons et premiers compagnons."},
            {"RouteDuGit", "Route du Git", "Vers Rheine. Hautes herbes, Sylvram et Voltige · niveaux 3–6."},
            {"Rheine", "Rheine", "Arène et Cartographe Lise. Passage vers la côte à l'ouest."},
            {"PortBoucle", "Port Boucle", "Ville des marées. Mira, soins, ravitaillement · niveaux 6–9."},
            {"BoisMemoire", "Bois de la Mémoire", "Sentier vers Clairval. Elio, Pyrolink et Sylvram · niveaux 8–12."},
            {"Clairval", "Clairval", "Ville des archives. Nox, soins, Lumindice et Rocobus · niveaux 11–15."}
        };
        for (int i = 0; i < places.length; i++) {
            String[] p = places[i];
            boolean here = player.getCurrentMap() != null && player.getCurrentMap().equals("/maps/" + p[0] + ".json");
            box.getChildren().add(card((here ? "●  " : "○  ") + p[1] + (here ? "  — Tu es ici" : ""), p[2], here ? "#fff2a9" : "#82cdbf"));
            if (i < places.length - 1) box.getChildren().add(label("          ↕", 22, "#739f9f"));
        }
        box.getChildren().add(card("Détour : Chiapa Cave", "Une grotte reliée aux environs d'Epitown. Pyrolink et Rocobus y vivent à l'abri du soleil.", "#bdadd9"));
        return box;
    }

    private static VBox bestiary(Player player) {
        VBox box = content();
        long caught = SpeciesCatalog.entries().stream().filter(e -> player.getAdventure().hasCaught(e.name())).count();
        box.getChildren().add(label("Les six espèces des Échos  ·  " + caught + " / 6 capturées", 24, "#fff2c4"));
        for (var entry : SpeciesCatalog.entries()) {
            String state = player.getAdventure().hasCaught(entry.name()) ? "Capturé" : player.getAdventure().hasSeen(entry.name()) ? "Rencontré" : "À découvrir";
            VBox text = card(entry.name() + "  ·  " + entry.type() + "  ·  " + state,
                entry.habitat() + "\n" + entry.description(), "#a7dfc7");
            HBox row = new HBox(22); row.setAlignment(Pos.CENTER_LEFT);
            var resource = AdventureJournal.class.getResourceAsStream("/images/" + SpeciesCatalog.spriteBase(entry.name()) + "Front.png");
            if (resource != null) {
                ImageView sprite = new ImageView(new Image(resource));
                sprite.setFitWidth(112); sprite.setFitHeight(112); sprite.setPreserveRatio(true); sprite.setSmooth(false);
                row.getChildren().add(sprite);
            }
            HBox.setHgrow(text, Priority.ALWAYS); row.getChildren().add(text); box.getChildren().add(row);
        }
        return box;
    }

    private static VBox content() { VBox box = new VBox(14); box.setPadding(new Insets(24)); box.setStyle("-fx-background-color: #183642;"); return box; }
    private static ScrollPane scroll(VBox box) { ScrollPane pane = new ScrollPane(box); pane.setFitToWidth(true); pane.setStyle("-fx-background: #183642; -fx-background-color: #183642;"); return pane; }
    private static VBox card(String title, String detail, String color) {
        VBox box = new VBox(7, label(title, 19, color), label(detail, 16, "#d6e5e6"));
        box.setPadding(new Insets(16)); box.setStyle("-fx-background-color: #234754; -fx-background-radius: 10;"); return box;
    }
    private static Label label(String text, int size, String color) {
        Label label = new Label(text); label.setWrapText(true); label.setMaxWidth(Double.MAX_VALUE);
        label.setStyle("-fx-font-size: " + size + "; -fx-text-fill: " + color + ";"); return label;
    }
}
