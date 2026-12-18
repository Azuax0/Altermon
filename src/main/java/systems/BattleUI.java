package systems;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Player;
import entities.TypeChart;
import entities.battle.AttackResult;
import entities.altermon.SpeciesCatalog;
import items.CaptureDevice;
import items.Item;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.util.Duration;
import systems.battle.*;

import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/** One narration queue owns input until its complete turn finishes. */
public class BattleUI extends BorderPane {
    private static final String CARD = "-fx-background-color: #f7fcf2; -fx-background-radius: 12; -fx-padding: 12; -fx-border-color: #d0dfc7; -fx-border-radius: 12;";
    private AlterMonCreature playerMon, enemyMon;
    private final Player player;
    private final BattleEngine engine;
    private final Consumer<BattleOutcome> onBattleEnd;
    private final boolean trainerBattle;
    private final AnchorPane arena = new AnchorPane();
    private final StackPane commandPanel = new StackPane();
    private final GridPane commands = new GridPane();
    private final Label narration = new Label(), prompt = new Label(), turnLabel = new Label();
    private final Label playerName = new Label(), enemyName = new Label();
    private final Label playerHealth = new Label(), enemyHealth = new Label();
    private final ProgressBar playerHp = new ProgressBar(), enemyHp = new ProgressBar(), playerXp = new ProgressBar();
    private final ImageView playerSprite = new ImageView(), enemySprite = new ImageView();
    private Animation playerIdle, enemyIdle, activeAnimation;
    private Timeline typewriter;
    private String fullMessage = "";
    private Runnable continueMessage;
    private boolean busy = true, animating, ended, forcedSwitch, typing;
    private int narrationGeneration;
    private int turn = 1;

    public BattleUI(AlterMonCreature playerMon, AlterMonCreature enemyMon) {
        this(playerMon, List.of(enemyMon), null, false, null);
    }
    public BattleUI(AlterMonCreature playerMon, AlterMonCreature enemyMon, Consumer<BattleOutcome> onBattleEnd) {
        this(playerMon, List.of(enemyMon), null, false, onBattleEnd);
    }
    public BattleUI(AlterMonCreature playerMon, AlterMonCreature enemyMon, Player player, Consumer<BattleOutcome> onBattleEnd) {
        this(playerMon, List.of(enemyMon), player, false, onBattleEnd);
    }
    public BattleUI(AlterMonCreature playerMon, List<AlterMonCreature> enemyTeam, Player player,
                    boolean trainerBattle, Consumer<BattleOutcome> onBattleEnd) {
        this.playerMon = Objects.requireNonNull(playerMon);
        this.player = player;
        this.trainerBattle = trainerBattle;
        this.onBattleEnd = onBattleEnd;
        engine = new BattleEngine(player, playerMon, enemyTeam, trainerBattle);
        enemyMon = engine.getEnemyMon();
        setId("battle-ui"); setMinSize(760, 480); setPrefSize(960, 540);
        setFocusTraversable(true);
        setStyle("-fx-font-family: 'Segoe UI'; -fx-background-color: #142d32; -fx-padding: 12;");
        setTop(buildHeader()); setCenter(buildArena()); setBottom(buildControls());
        refreshHud(false);
        playerIdle = BattleEffects.idle(playerSprite, true);
        enemyIdle = BattleEffects.idle(enemySprite, false);
        playerIdle.play(); enemyIdle.play();
        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) dispose();
            else javafx.application.Platform.runLater(this::requestFocus);
        });
        addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, event -> {
            if ((event.getCode() == KeyCode.SPACE || event.getCode() == KeyCode.ENTER) && busy) {
                advance(); event.consume();
            } else if (event.getCode() == KeyCode.ESCAPE && !busy && !forcedSwitch) {
                showCommands(); event.consume();
            }
        });
        process(engine.start());
    }

    private Node buildHeader() {
        Label title = new Label(trainerBattle ? "DUEL DE DRESSEURS" : "RENCONTRE SAUVAGE");
        title.setStyle("-fx-text-fill: #e5edbe; -fx-font-size: 13; -fx-font-weight: bold;");
        turnLabel.setStyle("-fx-text-fill: #b5d7d2; -fx-font-size: 12;");
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(12, title, spacer, turnLabel);
        header.setAlignment(Pos.CENTER_LEFT); header.setPadding(new Insets(0, 4, 10, 4));
        return header;
    }

    private Node buildArena() {
        arena.setId("battle-arena"); arena.setMinHeight(220);
        arena.setStyle("-fx-background-color: linear-gradient(to bottom, #91bdad, #c8d9a4 53%, #9cbd82 54%, #779869); -fx-background-radius: 14;");
        Ellipse far = new Ellipse(105, 24), near = new Ellipse(120, 28);
        far.setFill(Color.web("#48785b", .48)); near.setFill(Color.web("#426b52", .48));
        far.centerXProperty().bind(arena.widthProperty().multiply(.74));
        far.centerYProperty().bind(arena.heightProperty().multiply(.54));
        near.centerXProperty().bind(arena.widthProperty().multiply(.26));
        near.centerYProperty().bind(arena.heightProperty().multiply(.90));
        far.setManaged(false); near.setManaged(false); arena.getChildren().addAll(far, near);
        configureSprite(playerSprite, playerMon, true); configureSprite(enemySprite, enemyMon, false);
        playerSprite.setId("player-battle-sprite"); enemySprite.setId("enemy-battle-sprite");
        playerSprite.fitWidthProperty().bind(arena.heightProperty().multiply(.54));
        playerSprite.fitHeightProperty().bind(playerSprite.fitWidthProperty());
        enemySprite.fitWidthProperty().bind(arena.heightProperty().multiply(.46));
        enemySprite.fitHeightProperty().bind(enemySprite.fitWidthProperty());
        playerSprite.layoutXProperty().bind(arena.widthProperty().multiply(.26).subtract(playerSprite.fitWidthProperty().divide(2)));
        playerSprite.layoutYProperty().bind(arena.heightProperty().multiply(.94).subtract(playerSprite.fitHeightProperty()));
        enemySprite.layoutXProperty().bind(arena.widthProperty().multiply(.74).subtract(enemySprite.fitWidthProperty().divide(2)));
        enemySprite.layoutYProperty().bind(arena.heightProperty().multiply(.54).subtract(enemySprite.fitHeightProperty()));
        VBox enemyCard = healthCard(enemyName, enemyHp, enemyHealth, false);
        VBox playerCard = healthCard(playerName, playerHp, playerHealth, true);
        AnchorPane.setLeftAnchor(enemyCard, 18.0); AnchorPane.setTopAnchor(enemyCard, 15.0);
        AnchorPane.setRightAnchor(playerCard, 18.0); AnchorPane.setBottomAnchor(playerCard, 12.0);
        arena.getChildren().addAll(enemySprite, playerSprite, enemyCard, playerCard);
        arena.setOnMouseClicked(event -> { advance(); event.consume(); });
        return arena;
    }

    private VBox healthCard(Label name, ProgressBar health, Label hpText, boolean own) {
        name.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: #243f3c;");
        hpText.setStyle("-fx-font-size: 11; -fx-text-fill: #426158;");
        health.setMaxWidth(Double.MAX_VALUE); health.setPrefHeight(12);
        VBox box = new VBox(5, name, health, hpText);
        box.setStyle(CARD); box.setPrefWidth(252); box.setMaxWidth(252);
        if (own) {
            playerXp.setMaxWidth(Double.MAX_VALUE); playerXp.setPrefHeight(5);
            playerXp.setStyle("-fx-accent: #69accf;"); box.getChildren().add(playerXp);
        }
        return box;
    }

    private Node buildControls() {
        narration.setWrapText(true); narration.setMaxWidth(Double.MAX_VALUE);
        narration.setStyle("-fx-text-fill: #f1f7e6; -fx-font-size: 17;"); narration.setId("battle-narration");
        prompt.setStyle("-fx-text-fill: #a3c6b4; -fx-font-size: 11;"); prompt.setWrapText(true);
        Region breathingRoom = new Region(); VBox.setVgrow(breathingRoom, Priority.ALWAYS);
        VBox dialog = new VBox(10, narration, breathingRoom, prompt);
        dialog.setStyle("-fx-background-color: #203e41; -fx-background-radius: 12; -fx-padding: 16;");
        dialog.setOnMouseClicked(event -> { advance(); event.consume(); }); dialog.setMinWidth(250);
        commands.setHgap(7); commands.setVgap(7);
        for (int i = 0; i < 2; i++) {
            RowConstraints row = new RowConstraints(); row.setPercentHeight(50); commands.getRowConstraints().add(row);
        }
        for (int i = 0; i < 3; i++) {
            ColumnConstraints column = new ColumnConstraints(); column.setPercentWidth(100.0 / 3); commands.getColumnConstraints().add(column);
        }
        commands.add(command("ATTAQUE", "Choisir une capacité", "#d67d50", this::openMoves), 0, 0);
        commands.add(command("GARDE", "Protection + concentration", "#437f96", this::guard), 1, 0);
        commands.add(command("SAC", "Soin et capture", "#a18643", this::openBag), 2, 0);
        commands.add(command("ÉQUIPE", "Changer d'Altermon", "#577c4d", () -> openTeam(false)), 0, 1);
        commands.add(command("FUITE", "Quitter la rencontre", "#647c7b", () -> act(BattleAction.run())), 1, 1);
        commands.add(command("TYPES", "Lire les affinités", "#6f6b8d", this::openTypeHelp), 2, 1);
        commandPanel.getChildren().add(commands); commandPanel.setMinWidth(360); commandPanel.setPrefWidth(480);
        GridPane controls = new GridPane(); controls.setHgap(12); controls.setPadding(new Insets(12, 0, 0, 0));
        ColumnConstraints textColumn = new ColumnConstraints(); textColumn.setPercentWidth(46);
        ColumnConstraints menuColumn = new ColumnConstraints(); menuColumn.setPercentWidth(54);
        controls.getColumnConstraints().addAll(textColumn, menuColumn);
        RowConstraints fullHeight = new RowConstraints(); fullHeight.setPercentHeight(100); controls.getRowConstraints().add(fullHeight);
        controls.add(dialog, 0, 0); controls.add(commandPanel, 1, 0);
        controls.setPrefHeight(196); controls.setMinHeight(196); controls.setMaxHeight(196);
        return controls;
    }

    private Button command(String name, String subtitle, String color, Runnable action) {
        Button button = new Button(name + "\n" + subtitle);
        button.setId("battle-" + (name.equals("ATTAQUE") ? "attack" : name.equals("GARDE") ? "guard" : name.toLowerCase()));
        button.setWrapText(true); button.setMinWidth(0); button.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE); button.setPrefHeight(82);
        button.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 12; -fx-font-weight: bold; -fx-background-radius: 10; -fx-cursor: hand;");
        button.setOnAction(event -> { if (!busy && !ended) action.run(); }); return button;
    }

    private void showCommands() {
        commandPanel.getChildren().setAll(commands); commands.setDisable(busy || ended);
    }

    private void openMoves() {
        VBox list = new VBox(5);
        for (int index = 0; index < playerMon.getAttacks().size(); index++) {
            Attack move = playerMon.getAttacks().get(index);
            double affinity = TypeChart.multiplier(move.getType(), enemyMon.getType());
            String bonus = affinity > 1 ? " · efficace ×" + affinity : affinity < 1 ? " · résisté ×" + affinity : "";
            Button choice = choice(move.getName() + "  ·  " + move.getType() + bonus
                    + "\nPuissance " + move.getPower() + "  ·  Précision " + move.getAccuracy() + "%", BattleEffects.color(move.getType()));
            final int selected = index; choice.setId("battle-move-" + index);
            choice.setOnAction(event -> act(BattleAction.attack(selected))); list.getChildren().add(choice);
        }
        showChoices(list, true);
    }

    private void guard() {
        busy = true; commands.setDisable(true); animating = true;
        prompt.setText("Garde : prochain coup reçu ÷2. Prochaine attaque ×1,5. Non cumulable.");
        activeAnimation = BattleEffects.guard(arena, playerSprite, () -> { animating = false; act(BattleAction.guard()); });
        activeAnimation.play();
    }

    private void openBag() {
        VBox list = new VBox(5);
        if (player != null && player.getBag() != null) for (Item item : player.getBag()) {
            if (item == null || item.getQuantity() <= 0) continue;
            Button use = choice(item.getName() + " ×" + item.getQuantity() + "\n" + item.getDescription(), "#e6dca2");
            use.setDisable(trainerBattle && item instanceof CaptureDevice);
            use.setOnAction(event -> { busy = true; showCommands(); process(engine.useItem(item)); });
            list.getChildren().add(use);
        }
        if (list.getChildren().isEmpty()) list.getChildren().add(new Label("Le sac est vide."));
        showChoices(list, true);
    }

    private void openTeam(boolean forced) {
        forcedSwitch = forced;
        VBox list = new VBox(5);
        if (player != null) for (AlterMonCreature mon : player.getTeam()) {
            if (mon == null || mon == playerMon || mon.isKO()) continue;
            Button choose = choice(mon.getName() + "  ·  niv. " + mon.getLevel() + "\n" + mon.getCurrentHp() + "/" + mon.getMaxHp() + " PV  ·  " + mon.getType(), "#c4e5b6");
            choose.setOnAction(event -> {
                busy = true;
                BattleResolution resolution = engine.switchPlayerMon(mon);
                playerMon = engine.getPlayerMon(); configureSprite(playerSprite, playerMon, true); playerSprite.setOpacity(1);
                forcedSwitch = false; showCommands(); refreshHud(false); process(resolution);
            });
            list.getChildren().add(choose);
        }
        if (list.getChildren().isEmpty()) list.getChildren().add(new Label("Aucun équipier disponible."));
        showChoices(list, !forced);
    }

    private void openTypeHelp() {
        Label guide = new Label("Feu → Plante · Eau → Feu · Plante → Eau\nÉlectrique → Eau · Psy → Normal : ×1,5\nLégendaire : ×2. Les attaques affichent leurs affinités.\n\nGARDE : prochain coup reçu ÷2 ; prochaine attaque ×1,5.\nLa concentration ne se cumule pas et disparaît au changement.");
        guide.setWrapText(true); guide.setStyle("-fx-text-fill: #203e41; -fx-font-size: 12;");
        showChoices(new VBox(guide), true);
    }

    private Button choice(String text, String color) {
        Button button = new Button(text); button.setWrapText(true); button.setMaxWidth(Double.MAX_VALUE); button.setAlignment(Pos.CENTER_LEFT);
        button.setStyle("-fx-background-color: " + color + "; -fx-text-fill: #223834; -fx-font-size: 12; -fx-background-radius: 7; -fx-padding: 7 10; -fx-cursor: hand;");
        return button;
    }

    private void showChoices(VBox list, boolean backAllowed) {
        ScrollPane scroll = new ScrollPane(list); scroll.setFitToWidth(true); scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background: #f2f6e9; -fx-background-color: transparent;"); VBox.setVgrow(scroll, Priority.ALWAYS);
        VBox card = new VBox(5, scroll); card.setStyle("-fx-background-color: #f2f6e9; -fx-background-radius: 10; -fx-padding: 7;");
        if (backAllowed) {
            Button back = choice("← Retour · Échap", "#d5e1d3"); back.setOnAction(event -> showCommands()); card.getChildren().add(back);
        }
        commandPanel.getChildren().setAll(card);
    }

    private void act(BattleAction action) {
        busy = true; showCommands(); process(engine.handleAction(action));
    }

    private void process(BattleResolution resolution) {
        busy = true; commands.setDisable(true); continueMessage = null;
        requestFocus();
        playSteps(new ArrayDeque<>(resolution.steps()), resolution);
    }

    private void playSteps(Deque<BattleStep> steps, BattleResolution resolution) {
        if (steps.isEmpty()) { completeTurn(resolution); return; }
        BattleStep step = steps.removeFirst(); Runnable next = () -> playSteps(steps, resolution);
        if (step.type() == BattleStepType.ATTACK && step.result() != null) {
            animateAttack(step, () -> showMessage(step.message(), next));
        } else if (resolution.newEnemyMon() != null && step.message().startsWith("L'adversaire envoie")) {
            enemyMon = resolution.newEnemyMon(); configureSprite(enemySprite, enemyMon, false); enemySprite.setOpacity(1);
            refreshHud(false); showMessage(step.message(), next);
        } else if (step.message().contains("Tu lances")) {
            captureAnimation(() -> showMessage(step.message(), next));
        } else {
            refreshHud(true); showMessage(step.message(), next);
        }
    }

    private void animateAttack(BattleStep step, Runnable after) {
        animating = true; continueMessage = null; playerIdle.pause(); enemyIdle.pause();
        AttackResult result = step.result();
        narration.setText((step.fromPlayer() ? playerMon : enemyMon).getName() + " utilise "
                + (result.getMove() == null ? "une attaque" : result.getMove().getName()) + " !");
        prompt.setText("Résolution du tour…");
        ImageView attacker = step.fromPlayer() ? playerSprite : enemySprite;
        ImageView target = step.fromPlayer() ? enemySprite : playerSprite;
        activeAnimation = BattleEffects.attack(arena, attacker, target, result,
                () -> { result.apply(); refreshHud(true); }, () -> {
                    if (result.wouldKO()) target.setOpacity(.3);
                    animating = false; playerIdle.play(); enemyIdle.play(); after.run();
                });
        activeAnimation.play();
    }

    private void captureAnimation(Runnable after) {
        animating = true; continueMessage = null;
        Circle ball = new Circle(9, Color.web("#ffe28a")); ball.setStroke(Color.WHITE); ball.setStrokeWidth(3);
        ball.setManaged(false); ball.setMouseTransparent(true);
        ball.setTranslateX(arena.getWidth() * .25); ball.setTranslateY(arena.getHeight() * .7); arena.getChildren().add(ball);
        activeAnimation = new Timeline(
                new KeyFrame(Duration.millis(250), new KeyValue(ball.translateXProperty(), arena.getWidth() * .5), new KeyValue(ball.translateYProperty(), 8)),
                new KeyFrame(Duration.millis(500), new KeyValue(ball.translateXProperty(), arena.getWidth() * .74), new KeyValue(ball.translateYProperty(), arena.getHeight() * .3)),
                new KeyFrame(Duration.millis(750), new KeyValue(ball.scaleXProperty(), 2.8), new KeyValue(ball.scaleYProperty(), 2.8), new KeyValue(ball.opacityProperty(), 0)));
        activeAnimation.setOnFinished(event -> { arena.getChildren().remove(ball); animating = false; after.run(); }); activeAnimation.play();
    }

    private void completeTurn(BattleResolution resolution) {
        if (!resolution.isFinished() && resolution.steps().stream().anyMatch(step -> step.type() == BattleStepType.ATTACK)) turn++;
        refreshHud(true);
        if (resolution.isFinished()) {
            ended = true;
            String message = switch (resolution.outcome()) {
                case VICTORY -> "Victoire ! L'aventure continue.";
                case DEFEAT -> "L'équipe est épuisée… Retour au dernier centre de soin.";
                case ESCAPED -> "Tu as quitté le combat.";
                default -> "Combat terminé.";
            };
            showMessage(message, () -> { dispose(); if (onBattleEnd != null) onBattleEnd.accept(resolution.outcome()); });
        } else if (resolution.forcePlayerSwitch()) {
            busy = false; forcedSwitch = true; openTeam(true); prompt.setText("Choisis un équipier valide pour reprendre le combat.");
        } else {
            busy = false; showCommands(); narration.setText("Que doit faire " + playerMon.getName() + " ?");
            prompt.setText(engine.isFocused() ? "Concentration active : prochaine attaque ×1,5." : "Garde protège et prépare une riposte. Types affiche les affinités.");
        }
    }

    private void showMessage(String message, Runnable next) {
        int generation = ++narrationGeneration;
        typing = false;
        if (typewriter != null) typewriter.stop(); fullMessage = message; continueMessage = next;
        narration.setText(""); prompt.setText("Espace / Entrée / clic · afficher puis continuer ▸");
        typing = true;
        typewriter = new Timeline();
        for (int i = 1; i <= message.length(); i++) {
            final int length = i;
            typewriter.getKeyFrames().add(new KeyFrame(Duration.millis(i * 12), event -> {
                if (typing && generation == narrationGeneration) narration.setText(message.substring(0, length));
            }));
        }
        typewriter.setOnFinished(event -> { if (generation == narrationGeneration) typing = false; });
        typewriter.play();
    }

    private void advance() {
        if (animating || continueMessage == null) return;
        if (typing) {
            typing = false; if (typewriter != null) typewriter.stop(); narration.setText(fullMessage); return;
        }
        Runnable continuation = continueMessage; continueMessage = null; continuation.run();
    }

    private void refreshHud(boolean animate) {
        playerName.setText(playerMon.getName() + "   N." + playerMon.getLevel());
        enemyName.setText(enemyMon.getName() + "   N." + enemyMon.getLevel());
        updateHealth(playerMon, playerHp, playerHealth, animate); updateHealth(enemyMon, enemyHp, enemyHealth, animate);
        playerXp.setProgress(playerMon.getXpProgress());
        turnLabel.setText("TOUR " + turn + "  ·  " + (playerMon.getSpeed() >= enemyMon.getSpeed() ? "Tu as l'initiative" : "L'adversaire a l'initiative")
                + (engine.isFocused() ? "  ·  CONCENTRATION" : ""));
    }

    private void updateHealth(AlterMonCreature mon, ProgressBar bar, Label label, boolean animate) {
        double value = mon.getCurrentHp() / (double) mon.getMaxHp();
        if (animate) new Timeline(new KeyFrame(Duration.millis(320), new KeyValue(bar.progressProperty(), value, Interpolator.EASE_BOTH))).play();
        else bar.setProgress(value);
        bar.setStyle("-fx-accent: " + (value < .25 ? "#d66d5f" : value < .5 ? "#d5aa50" : "#609768") + ";");
        label.setText(mon.getType() + "  ·  " + mon.getCurrentHp() + " / " + mon.getMaxHp() + " PV");
    }

    private void configureSprite(ImageView view, AlterMonCreature mon, boolean back) {
        String base = SpeciesCatalog.spriteBase(mon.getName());
        String path = "/images/" + base + (back ? "Back.png" : "Front.png");
        try (InputStream stream = getClass().getResourceAsStream(path)) {
            if (stream != null) view.setImage(new Image(stream));
        } catch (Exception ignored) { }
        view.setPreserveRatio(true); view.setSmooth(false); view.setManaged(false);
        view.setAccessibleText(mon.getName() + ", type " + mon.getType());
    }

    private void dispose() {
        typing = false; narrationGeneration++;
        if (playerIdle != null) playerIdle.stop(); if (enemyIdle != null) enemyIdle.stop();
        if (activeAnimation != null) activeAnimation.stop(); if (typewriter != null) typewriter.stop();
    }
}
