package systems;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.battle.AttackResult;
import entities.Player;
import javafx.animation.*;
import javafx.beans.binding.Bindings;
import javafx.event.Event;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ContentDisplay;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import systems.battle.BattleAction;
import systems.battle.BattleActionType;
import systems.battle.BattleEngine;
import systems.battle.BattleOutcome;
import systems.battle.BattleResolution;
import systems.battle.BattleStep;
import systems.battle.BattleStepType;
import items.Item;
import items.CaptureDevice;

public class BattleUI extends BorderPane {
    private static final double DIALOG_WIDTH = 520;
    private static final double DIALOG_HEIGHT = 150;

    /* ---------- Modèle ---------- */
    private AlterMonCreature playerMon;
    private AlterMonCreature enemyMon;
    private final BattleEngine battleEngine;
    private final Consumer<BattleOutcome> onBattleEnd;
    private final List<Item> bagItems;
    private final Player player;
    private final boolean trainerBattle;

    /* ---------- Sprites ---------- */
    private ImageView playerSprite, enemySprite;
    private AnchorPane arenaPane;

    /* ---------- HUD ---------- */
    private ProgressBar playerHpBar, enemyHpBar, playerXpBar;
    private Label playerHpLabel, enemyHpLabel, playerXpLabel, playerNameLabel, enemyNameLabel, dialogText;

    /* ---------- Bas de l’écran ---------- */
    private GridPane rootBottom;   // grille 2 colonnes
    private GridPane menuGrid;     // 4 boutons
    private StackPane rightCell;   // cellule droite FIXE (menu + overlay)
    private VBox attackChoicePane; // overlay des attaques
    private VBox bagPane;          // overlay du sac
    private VBox switchPane;       // overlay changement

    /* ---------- Messages (typewriter + file) ---------- */
    private final Deque<String> messageQueue = new ArrayDeque<>();
    private Timeline typeTimeline;
    private boolean typing = false;
    private String typingFull = "";
    private Runnable onMessagesEmpty;

    /* ---------- Flèche "▶" ---------- */
    private StackPane dialogBox;      // conteneur talk box
    private Node nextArrow;           // flèche clignotante

    /* ---------- Anim state ---------- */
    private boolean battleEnded = false;
    private boolean forceSwitchRequired = false;
    private SequentialTransition playerAttackAnim, enemyAttackAnim;

    public BattleUI(AlterMonCreature playerMon, AlterMonCreature enemyMon) {
        this(playerMon, List.of(enemyMon), null, false, (Consumer<BattleOutcome>) null);
    }

    public BattleUI(AlterMonCreature playerMon, AlterMonCreature enemyMon, Consumer<BattleOutcome> onBattleEnd) {
        this(playerMon, List.of(enemyMon), null, false, onBattleEnd);
    }

    public BattleUI(AlterMonCreature playerMon, AlterMonCreature enemyMon, Player player, Consumer<BattleOutcome> onBattleEnd) {
        this(playerMon, List.of(enemyMon), player, false, onBattleEnd);
    }

    public BattleUI(AlterMonCreature playerMon, List<AlterMonCreature> enemyTeam, Player player, boolean trainerBattle, Consumer<BattleOutcome> onBattleEnd) {
        this.playerMon = Objects.requireNonNull(playerMon);
        AlterMonCreature firstEnemy = enemyTeam == null || enemyTeam.isEmpty() ? enemyMonFallback(enemyTeam) : enemyTeam.stream().filter(Objects::nonNull).findFirst().orElse(null);
        this.enemyMon  = Objects.requireNonNull(firstEnemy);
        this.player = player;
        this.trainerBattle = trainerBattle;
        this.onBattleEnd = onBattleEnd;
        this.battleEngine = new BattleEngine(this.player, this.playerMon, enemyTeam, trainerBattle);
        this.bagItems = initBag(player);

        // PV plein (best effort) uniquement pour l'ennemi fraîchement généré
        fullHealSafe(this.enemyMon);

        setPrefSize(960, 540);
        setMinSize(800, 450);

        // Style (charge battle.css si dispo)
        try {
            var css = getClass().getResource("/images/battle.css");
            if (css != null) getStylesheets().add(css.toExternalForm());
        } catch (Exception ignored) {}
        getStyleClass().add("battle-root");

        // Layout
        setTop(buildEnemyPlate());
        setCenter(buildArena());
        setBottom(buildBottom());

        // Interactions avance dialogue
        setupAdvanceInteractions();

        // Reset défensif de l’HUD (anti-glissade)
        resetHudTransforms();

        // Démarrage du combat orchestré par BattleEngine
        processResolution(battleEngine.start());
        refreshHpBars();

        // Clic gauche partout (hors zone menu/overlay) pour avancer
        setOnMouseClicked(e -> {
            if (e.getButton() != MouseButton.PRIMARY) return;
            if (battleEnded) return;
            Node target = (Node) e.getTarget();
            if (isInsideRightInteractive(target)) return; // ne pas consommer les clics des boutons
            advanceMessages();
        });
    }

    /* =========================================================================
     *  TOP : plaque ennemi
     * ========================================================================= */
    private StackPane buildEnemyPlate() {
        StackPane plate = new StackPane();
        plate.setPadding(new Insets(10, 18, 6, 18));

        Rectangle bg = new Rectangle(360, 90, Color.WHITE);
        bg.setArcWidth(18); bg.setArcHeight(18);
        bg.setStroke(Color.rgb(0,0,0,0.14));

        enemyNameLabel = new Label(enemyMon.getName() + "  Lv." + enemyMon.getLevel());
        enemyNameLabel.getStyleClass().add("name");

        enemyHpBar = new ProgressBar(1.0);
        enemyHpBar.setPrefWidth(260);
        enemyHpBar.getStyleClass().add("hpbar");

        enemyHpLabel = new Label();
        enemyHpLabel.getStyleClass().add("hptext");

        VBox.setMargin(enemyHpBar, new Insets(0, 0, 0, 8));
        VBox v = new VBox(6, enemyNameLabel, enemyHpBar, enemyHpLabel);
        v.setAlignment(Pos.CENTER_LEFT);

        paneSize(plate, 360, 92);
        plate.getChildren().addAll(bg, v);
        StackPane.setAlignment(v, Pos.CENTER_LEFT);
        BorderPane.setAlignment(plate, Pos.TOP_RIGHT);
        return plate;
    }

    /* =========================================================================
     *  ARENA (sprites)
     * ========================================================================= */
    private AnchorPane buildArena() {
        arenaPane = new AnchorPane();
        AnchorPane arena = arenaPane;
        arenaPane.setMinHeight(260);
        arenaPane.setPrefHeight(340);

        Rectangle enemyShadow = new Rectangle(240, 44, Color.rgb(0,0,0,0.18));
        enemyShadow.setArcWidth(22); enemyShadow.setArcHeight(22);
        Rectangle playerShadow = new Rectangle(280, 56, Color.rgb(0,0,0,0.16));
        playerShadow.setArcWidth(22); playerShadow.setArcHeight(22);

        playerSprite = loadMonSprite(playerMon, true);
        enemySprite  = loadMonSprite(enemyMon, false);

        AnchorPane.setTopAnchor(enemyShadow, 132.0);      AnchorPane.setRightAnchor(enemyShadow, 120.0);
        AnchorPane.setBottomAnchor(playerShadow, 88.0);   AnchorPane.setLeftAnchor(playerShadow, 120.0);
        AnchorPane.setTopAnchor(enemySprite, 22.0);       AnchorPane.setRightAnchor(enemySprite, 145.0);
        AnchorPane.setBottomAnchor(playerSprite, 6.0);    AnchorPane.setLeftAnchor(playerSprite, 150.0);

        // Taille sprites responsive (limites)
        enemySprite.fitWidthProperty().bind(Bindings.createDoubleBinding(
                () -> Math.max(180, Math.min(260, arena.getWidth() * 0.22)), arena.widthProperty()));
        enemySprite.fitHeightProperty().bind(enemySprite.fitWidthProperty());
        playerSprite.fitWidthProperty().bind(Bindings.createDoubleBinding(
                () -> Math.max(200, Math.min(280, arena.getWidth() * 0.24)), arena.widthProperty()));
        playerSprite.fitHeightProperty().bind(playerSprite.fitWidthProperty());

        arena.getChildren().addAll(enemyShadow, playerShadow, enemySprite, playerSprite);
        return arena;
    }

    private ImageView loadMonSprite(AlterMonCreature mon, boolean back) {
        String base = mon.getName().replaceAll("[^A-Za-z0-9]", "");
        String path = "/images/" + base + (back ? "Back.png" : "Front.png");
        ImageView iv = loadSprite(path, 220, 220);
        if (iv == null) iv = loadSprite(back ? "/images/player_back.png" : "/images/enemy_front.png", 220, 220);
        if (iv == null) {
            Rectangle ph = new Rectangle(160, 160, back ? Color.CORNFLOWERBLUE : Color.SALMON);
            ph.setArcWidth(20); ph.setArcHeight(20);
            StackPane sp = new StackPane(ph);
            iv = new ImageView(sp.snapshot(null, null));
        }
        iv.setPreserveRatio(true);
        return iv;
    }
    private ImageView loadSprite(String path, double w, double h) {
        try (InputStream in = getClass().getResourceAsStream(path)) {
            if (in == null) return null;
            Image img = new Image(in);
            if (img.isError()) return null;
            ImageView iv = new ImageView(img);
            iv.setPreserveRatio(true);
            iv.setFitWidth(w); iv.setFitHeight(h);
            return iv;
        } catch (Exception e) { return null; }
    }

    /* =========================================================================
     *  BOTTOM (colonne gauche = plaque + talk box ; colonne droite = menu/overlay)
     * ========================================================================= */
    private Pane buildBottom() {
        rootBottom = new GridPane();
        rootBottom.setPadding(new Insets(14));
        rootBottom.setHgap(14);
        rootBottom.setVgap(12);
        rootBottom.setMaxHeight(260);

        // Colonne gauche extensible, colonne droite FIXE
        ColumnConstraints c0 = new ColumnConstraints();
        c0.setHgrow(Priority.ALWAYS);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setMinWidth(380);
        c1.setPrefWidth(380);
        c1.setMaxWidth(380);
        rootBottom.getColumnConstraints().setAll(c0, c1);

        // Gauche : plaque + talk box
        VBox left = new VBox(8);
        StackPane talkBox = buildDialogBox();
        left.getChildren().addAll(buildPlayerPlate(), talkBox);
        VBox.setVgrow(talkBox, Priority.NEVER);
        GridPane.setConstraints(left, 0, 0);
        GridPane.setRowSpan(left, 2);
        GridPane.setHgrow(left, Priority.ALWAYS);
        GridPane.setFillWidth(left, true);

        // Droite : StackPane fixe (menu + overlay)
        menuGrid = buildMenuGrid();
        rightCell = new StackPane(menuGrid);
        rightCell.setAlignment(Pos.CENTER);
        rightCell.setMinSize(380, Region.USE_COMPUTED_SIZE);
        rightCell.setPrefWidth(380);
        rightCell.setMaxWidth(380);
        guardAgainstSlide(rightCell);
        GridPane.setConstraints(rightCell, 1, 0);
        GridPane.setRowSpan(rightCell, 2);
        GridPane.setHalignment(rightCell, HPos.RIGHT);

        rootBottom.getChildren().addAll(left, rightCell);
        guardAgainstSlide(rootBottom);
        return rootBottom;
    }

    private VBox buildPlayerPlate() {
        VBox box = new VBox();
        StackPane card = new StackPane();
        Rectangle bg = new Rectangle(420, 116, Color.WHITE);
        bg.setArcWidth(18); bg.setArcHeight(18);
        bg.setStroke(Color.rgb(0,0,0,0.14));

        playerNameLabel = new Label(playerMon.getName() + "  Lv." + playerMon.getLevel());
        playerNameLabel.getStyleClass().add("name");

        playerHpBar = new ProgressBar(1.0);
        playerHpBar.setPrefWidth(300);
        playerHpBar.getStyleClass().add("hpbar");

        playerHpLabel = new Label();
        playerHpLabel.getStyleClass().add("hptext");

        playerXpBar = new ProgressBar(0);
        playerXpBar.setPrefWidth(300);
        playerXpBar.getStyleClass().add("xpbar");

        playerXpLabel = new Label();
        playerXpLabel.getStyleClass().add("xptext");

        VBox xpBox = new VBox(2, playerXpBar, playerXpLabel);
        xpBox.setFillWidth(true);

        VBox v = new VBox(6, playerNameLabel, playerHpBar, playerHpLabel, xpBox);
        v.setAlignment(Pos.CENTER_LEFT);

        paneSize(card, 420, 116);
        card.getChildren().addAll(bg, v);
        box.getChildren().add(card);
        return box;
    }

    private StackPane buildDialogBox() {
        dialogBox = new StackPane();

        Rectangle bg = new Rectangle(0, 0, Color.WHITE);
        bg.widthProperty().bind(dialogBox.widthProperty());
        bg.heightProperty().bind(dialogBox.heightProperty());
        bg.setArcWidth(18); bg.setArcHeight(18);
        bg.setStroke(Color.rgb(0,0,0,0.12));

        dialogText = new Label();
        dialogText.setWrapText(true);
        dialogText.setStyle("-fx-font-size: 18px; -fx-text-fill: #222;");
        dialogText.setPadding(new Insets(14, 14, 16, 14));
        dialogText.setCursor(Cursor.HAND);
        dialogText.setPrefWidth(DIALOG_WIDTH - 24);
        dialogText.setMaxWidth(DIALOG_WIDTH - 24);

        // Flèche ▶ clignotante
        nextArrow = buildNextArrow();
        nextArrow.setVisible(false);
        StackPane.setAlignment(nextArrow, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(nextArrow, new Insets(0, 10, 8, 0));

        dialogBox.setMinHeight(DIALOG_HEIGHT);
        dialogBox.setPrefHeight(DIALOG_HEIGHT);
        dialogBox.setMaxHeight(DIALOG_HEIGHT);
        dialogBox.setMinWidth(DIALOG_WIDTH);
        dialogBox.setPrefWidth(DIALOG_WIDTH);
        dialogBox.setMaxWidth(DIALOG_WIDTH);

        dialogBox.getChildren().addAll(bg, dialogText, nextArrow);
        dialogBox.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY) advanceMessages();
        });
        guardAgainstSlide(dialogBox);
        return dialogBox;
    }

    private Node buildNextArrow() {
        Polygon tri = new Polygon(0,0, 14,7, 0,14);
        tri.setFill(Color.web("#222"));
        FadeTransition ft = new FadeTransition(Duration.millis(800), tri);
        ft.setFromValue(1.0);
        ft.setToValue(0.2);
        ft.setAutoReverse(true);
        ft.setCycleCount(Animation.INDEFINITE);
        ft.play();
        return tri;
    }

    private GridPane buildMenuGrid() {
        GridPane g = new GridPane();
        g.setHgap(10); g.setVgap(10);
        g.setAlignment(Pos.CENTER);
        g.setPrefWidth(360);
        g.setMaxWidth(360);

        Button fight = bigButton("ATTAQUE", "#f25a5a");
        Button bag   = bigButton("SAC",      "#f1b04f");
        Button mons  = bigButton("ALTERMONS","#58c96e");
        Button run   = bigButton("FUITE",    "#7f8fa6");

        fight.setOnAction(e -> openAttackChoice());
        bag.setOnAction(e   -> openBagPane());
        mons.setOnAction(e  -> openSwitchPane(false));
        run.setOnAction(e   -> processResolution(battleEngine.handleAction(BattleAction.run())));

        g.add(fight, 0, 0); g.add(bag,  1, 0);
        g.add(mons,  0, 1); g.add(run,  1, 1);
        guardAgainstSlide(g);
        return g;
    }

    private Button bigButton(String text, String color) {
        Button b = new Button(text);
        b.setPrefSize(170, 64);
        b.setStyle("""
            -fx-font-size: 18px;
            -fx-font-weight: bold;
            -fx-text-fill: white;
            -fx-background-radius: 14;
            -fx-border-radius: 14;
        """.replaceAll("\\s+$","") + " -fx-background-color: " + color + ";");
        return b;
    }

    /* =========================================================================
     *  Messages / Typewriter / Avancement
     * ========================================================================= */
    private void setupAdvanceInteractions() {
        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.setOnKeyPressed(e -> {
                    if (e.getCode() == KeyCode.SPACE || e.getCode() == KeyCode.ENTER) {
                        advanceMessages();
                    }
                });
            }
        });
    }

    private void queueMessages(List<String> msgs, Runnable onEmpty) {
        if (msgs != null) messageQueue.addAll(msgs);
        this.onMessagesEmpty = onEmpty;
        if (!typing && dialogText.getText().isEmpty()) advanceMessages();
        disableMenu(true);
        showArrow(false);
    }

    private void advanceMessages() {
        if (typing) {
            if (typeTimeline != null) typeTimeline.stop();
            dialogText.setText(typingFull);
            typing = false;
            showArrow(true);
            return;
        }
        if (messageQueue.isEmpty()) {
            disableMenu(false);
            showArrow(true);
            if (onMessagesEmpty != null) {
                Runnable r = onMessagesEmpty; onMessagesEmpty = null; r.run();
            }
            return;
        }
        String next = messageQueue.poll();
        typewrite(next, () -> showArrow(true));
    }

    private void typewrite(String full, Runnable whenDone) {
        if (full == null) full = "";
        typingFull = full;
        dialogText.setText("");
        typing = true;

        int len = full.length();
        int total = Math.max(400, Math.min(1500, len * 22));
        List<KeyFrame> frames = new ArrayList<>(len);
        final String s = full;

        for (int i = 0; i < len; i++) {
            final int idx = i;
            frames.add(new KeyFrame(
                Duration.millis((long)((idx + 1) * (total / (double) len))),
                e -> dialogText.setText(s.substring(0, idx + 1))
            ));
        }
        typeTimeline = new Timeline(frames.toArray(new KeyFrame[0]));
        typeTimeline.setOnFinished(e -> {
            typing = false;
            if (whenDone != null) whenDone.run();
        });
        typeTimeline.play();
    }

    private void showArrow(boolean visible) {
        if (nextArrow != null) nextArrow.setVisible(visible);
    }

    /* =========================================================================
     *  Résolution moteur / Tours
     * ========================================================================= */
    private void processResolution(BattleResolution resolution) {
        if (resolution == null) {
            enablePlayerTurn();
            return;
        }
        if (resolution.newEnemyMon() != null) {
            enemyMon = resolution.newEnemyMon();
            refreshEnemySpriteImage();
            refreshEnemyName();
        }
        refreshHpBars();
        Deque<BattleStep> steps = new ArrayDeque<>(resolution.steps());
        playBattleSteps(steps, () -> handlePostResolution(resolution));
    }

    private void playBattleSteps(Deque<BattleStep> steps, Runnable onDone) {
        if (steps == null || steps.isEmpty()) {
            if (onDone != null) onDone.run();
            return;
        }
        BattleStep step = steps.poll();
        Runnable next = () -> playBattleSteps(steps, onDone);

        Runnable showMessage = () -> {
            disableMenu(true);
            showArrow(false);
            dialogText.setText("");
            messageQueue.clear();
            queueMessages(List.of(step.message()), next);
        };

        if (step.type() == BattleStepType.ATTACK) {
            playAttackAnimation(step.fromPlayer(), () -> {
                applyAttackResult(step);
                refreshHpBars();
                showMessage.run();
            });
        } else if (step.type() == BattleStepType.MESSAGE && isCaptureThrowMessage(step.message())) {
            playCaptureIntoBall(() -> showMessage.run());
        } else if (step.type() == BattleStepType.MESSAGE && isCaptureEscapeMessage(step.message())) {
            playEscapeFromBall(() -> showMessage.run());
        } else {
            showMessage.run();
        }
    }

    private void handlePostResolution(BattleResolution res) {
        if (res == null) {
            enablePlayerTurn();
            return;
        }
        if (res.forcePlayerSwitch()) {
            forceSwitchRequired = true;
            openSwitchPane(true);
            return;
        }
        BattleOutcome outcome = res.outcome();
        if (outcome == BattleOutcome.IN_PROGRESS) {
            if (res.nextPhase() == BattlePhase.ACTION_SELECT) {
                enablePlayerTurn();
            }
            return;
        }
        String finalMsg = switch (outcome) {
            case VICTORY -> "Victoire !";
            case DEFEAT  -> "Défaite…";
            case ESCAPED -> "Tu prends la fuite !";
            default -> "Combat terminé.";
        };
        endBattle(finalMsg, outcome);
    }

    private void enablePlayerTurn() {
        if (battleEnded) return;
        if (forceSwitchRequired) {
            openSwitchPane(true);
            return;
        }
        disableMenu(false);
    }
    private void disableMenu(boolean disable) {
        if (menuGrid != null) menuGrid.setDisable(disable);
    }

    /* =========================================================================
     *  Attaques (ouverture overlay)
     * ========================================================================= */
    private void openAttackChoice() {
        closeAttackChoicePane();
        if (battleEnded) return;
        disableMenu(true);

        List<Attack> attacks = playerMon.getAttacks();

        VBox card = new VBox(10);
        card.setPadding(new Insets(14));
        card.setStyle("-fx-background-color: rgba(255,255,255,0.98); -fx-background-radius: 16; -fx-border-radius: 16; -fx-border-color: rgba(0,0,0,0.10);");
        card.setMaxWidth(360);

        Label title = new Label("Choisis une attaque :");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        VBox list = new VBox(8);
        for (int i = 0; i < attacks.size(); i++) {
            Attack a = attacks.get(i);
            Button btn = new Button(a.getName() + " [" + a.getType() + "] Pow " + a.getPower() + " Acc " + a.getAccuracy() + "%");
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setStyle("""
                -fx-font-size: 15px;
                -fx-background-radius: 12;
                -fx-border-radius: 12;
                -fx-background-color: linear-gradient(to bottom, #ffffff, #f3f3f3);
                -fx-border-color: rgba(0,0,0,0.12);
            """);
            final int idx = i;
            btn.setOnAction(e -> {
                closeAttackChoicePane();
                processResolution(battleEngine.handleAction(BattleAction.attack(idx)));
            });
            list.getChildren().add(btn);
        }
        Button back = new Button("Retour");
        back.setMaxWidth(Double.MAX_VALUE);
        back.setStyle("""
            -fx-background-radius: 10;
            -fx-border-radius: 10;
            -fx-background-color: #eceff4;
            -fx-text-fill: #222;
        """);
        back.setOnAction(e -> closeAttackChoicePane());

        card.getChildren().addAll(title, list, back);

        attackChoicePane = new VBox(card);
        attackChoicePane.setAlignment(Pos.CENTER);
        attackChoicePane.setStyle("-fx-background-color: rgba(0,0,0,0.05);");
        attackChoicePane.setOnMouseClicked(e -> {
            e.consume();
            closeAttackChoicePane();
        });
        card.setOnMouseClicked(Event::consume);
        rightCell.getChildren().add(attackChoicePane);
        StackPane.setAlignment(attackChoicePane, Pos.CENTER);
    }

    private void closeAttackChoicePane() {
        if (attackChoicePane != null) {
            rightCell.getChildren().remove(attackChoicePane);
            attackChoicePane = null;
            if (!battleEnded && messageQueue.isEmpty() && !typing) {
                disableMenu(false);
            }
        }
    }

    /* =========================================================================
     *  Sac (objets)
     * ========================================================================= */
    private void openBagPane() {
        if (battleEnded) return;
        closeBagPane();
        disableMenu(true);

        VBox card = new VBox(10);
        card.setPadding(new Insets(14));
        card.setStyle("-fx-background-color: rgba(255,255,255,0.98); -fx-background-radius: 16; -fx-border-radius: 16; -fx-border-color: rgba(0,0,0,0.10);");
        card.setMaxWidth(360);

        Label title = new Label("Objets disponibles :");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        VBox list = new VBox(8);
        boolean hasItem = false;
        for (int i = 0; i < bagItems.size(); i++) {
            Item item = bagItems.get(i);
            if (item == null || item.getQuantity() <= 0) continue;
            hasItem = true;
            Button btn = new Button(item.getName() + " x" + item.getQuantity() + " — " + item.getDescription());
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setWrapText(true);
            btn.setStyle("""
                -fx-font-size: 14px;
                -fx-background-radius: 12;
                -fx-border-radius: 12;
                -fx-background-color: linear-gradient(to bottom, #ffffff, #f3f3f3);
                -fx-border-color: rgba(0,0,0,0.12);
            """);
            final Item toUse = item;
            btn.setOnAction(e -> {
                handleBagItem(toUse);
            });
            list.getChildren().add(btn);
        }

        if (!hasItem) {
            Label empty = new Label("Tu n'as aucun objet utilisable.");
            empty.setStyle("-fx-text-fill: #444;");
            list.getChildren().add(empty);
        }

        Button back = new Button("Retour");
        back.setMaxWidth(Double.MAX_VALUE);
        back.setStyle("""
            -fx-background-radius: 10;
            -fx-border-radius: 10;
            -fx-background-color: #eceff4;
            -fx-text-fill: #222;
        """);
        back.setOnAction(e -> closeBagPane());

        card.getChildren().addAll(title, list, back);

        bagPane = new VBox(card);
        bagPane.setAlignment(Pos.CENTER);
        bagPane.setStyle("-fx-background-color: rgba(0,0,0,0.05);");
        bagPane.setOnMouseClicked(e -> {
            e.consume();
            closeBagPane();
        });
        card.setOnMouseClicked(Event::consume);
        rightCell.getChildren().add(bagPane);
        StackPane.setAlignment(bagPane, Pos.CENTER);
    }

    private void closeBagPane() {
        if (bagPane != null) {
            rightCell.getChildren().remove(bagPane);
            bagPane = null;
            if (!battleEnded && messageQueue.isEmpty() && !typing) {
                disableMenu(false);
            }
        }
    }

    private void handleBagItem(Item toUse) {
        closeBagPane();
        if (toUse == null) {
            processResolution(battleEngine.handleAction(BattleAction.bag()));
            return;
        }
        if (!toUse.consumeOne()) {
            processResolution(battleEngine.handleAction(BattleAction.bag()));
            return;
        }
        if (toUse instanceof CaptureDevice) {
            playGitBallAnimation(() -> processResolution(battleEngine.useItem(toUse)));
        } else {
            processResolution(battleEngine.useItem(toUse));
        }
    }

    private void switchActiveMon(AlterMonCreature newMon) {
        closeSwitchPane();
        if (newMon == null || newMon == playerMon || newMon.isKO()) {
            processResolution(battleEngine.handleAction(BattleAction.switchMon()));
            return;
        }
        playerMon = newMon;
        refreshHpBars();
        refreshPlayerSpriteImage();
        processResolution(battleEngine.switchPlayerMon(newMon));
        forceSwitchRequired = false;
    }

    /* =========================================================================
     *  Changement d'Altermon
     * ========================================================================= */
    private void openSwitchPane(boolean forced) {
        if (battleEnded) return;
        closeSwitchPane();
        forceSwitchRequired = forceSwitchRequired || forced;
        disableMenu(true);
        VBox card = new VBox(10);
        card.setPadding(new Insets(14));
        card.setStyle("-fx-background-color: rgba(255,255,255,0.98); -fx-background-radius: 16; -fx-border-radius: 16; -fx-border-color: rgba(0,0,0,0.10);");
        card.setMaxWidth(360);

        Label title = new Label("Choisis un Altermon :");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        VBox list = new VBox(8);

        boolean hasChoice = false;
        if (player != null && player.getTeam() != null) {
            List<AlterMonCreature> team = player.getTeam();
            for (int i = 0; i < team.size(); i++) {
                AlterMonCreature mon = team.get(i);
                if (mon == null || mon == playerMon || mon.isKO()) continue;
                hasChoice = true;
                Button btn = new Button(mon.getName() + "  Lv." + mon.getLevel() + "  PV " + mon.getCurrentHp() + "/" + mon.getMaxHp());
                ImageView icon = loadMonIcon(mon);
                btn.setGraphic(icon);
                btn.setContentDisplay(ContentDisplay.LEFT);
                btn.setMaxWidth(Double.MAX_VALUE);
                btn.setStyle("""
                    -fx-font-size: 14px;
                    -fx-background-radius: 12;
                    -fx-border-radius: 12;
                    -fx-background-color: linear-gradient(to bottom, #ffffff, #f3f3f3);
                    -fx-border-color: rgba(0,0,0,0.12);
                """);
                final AlterMonCreature choice = mon;
                btn.setOnAction(e -> switchActiveMon(choice));
                list.getChildren().add(btn);
            }
        }
        if (!hasChoice) {
            Label empty = new Label("Aucun Altermon disponible.");
            empty.setStyle("-fx-text-fill: #444;");
            list.getChildren().add(empty);
        }

        Button back = new Button("Retour");
        back.setMaxWidth(Double.MAX_VALUE);
        back.setStyle("""
            -fx-background-radius: 10;
            -fx-border-radius: 10;
            -fx-background-color: #eceff4;
            -fx-text-fill: #222;
        """);
        back.setOnAction(e -> {
            if (!forceSwitchRequired) closeSwitchPane();
        });

        card.getChildren().addAll(title, list, back);

        switchPane = new VBox(card);
        switchPane.setAlignment(Pos.CENTER);
        switchPane.setStyle("-fx-background-color: rgba(0,0,0,0.05);");
        switchPane.setOnMouseClicked(e -> {
            e.consume();
            if (!forceSwitchRequired) closeSwitchPane();
        });
        card.setOnMouseClicked(Event::consume);

        rightCell.getChildren().add(switchPane);
        StackPane.setAlignment(switchPane, Pos.CENTER);
    }

    private void closeSwitchPane() {
        if (switchPane != null) {
            rightCell.getChildren().remove(switchPane);
            switchPane = null;
            if (!battleEnded && messageQueue.isEmpty() && !typing && !forceSwitchRequired) {
                disableMenu(false);
            }
        }
    }

    /* =========================================================================
     *  HP bars
     * ========================================================================= */
    private void refreshHpBars() {
        updateHp(playerMon, playerHpBar, playerHpLabel);
        updateHp(enemyMon,  enemyHpBar,  enemyHpLabel);
        refreshXpBar();
        refreshPlayerName();
    }

    private void applyAttackResult(BattleStep step) {
        if (step == null || step.result() == null) return;
        AttackResult res = step.result();
        res.apply();
    }
    private void updateHp(AlterMonCreature m, ProgressBar bar, Label lbl) {
        if (bar == null) return;
        double p = Math.max(0, Math.min(1, m.getCurrentHp() / (double) m.getMaxHp()));
        Timeline t = new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(bar.progressProperty(), bar.getProgress())),
            new KeyFrame(Duration.millis(300), new KeyValue(bar.progressProperty(), p, Interpolator.EASE_BOTH))
        );
        t.play();
        bar.setStyle("-fx-accent: " + (p < 0.25 ? "#d9534f" : (p < 0.5 ? "#f0ad4e" : "#49c25a")) + ";");
        if (lbl != null) lbl.setText(m.getCurrentHp() + " / " + m.getMaxHp() + " PV");
    }

    private void refreshXpBar() {
        if (playerXpBar == null || playerMon == null) return;
        if (playerXpBar.getProgress() < 0) {
            playerXpBar.setProgress(0);
        }
        double p = playerMon.getXpProgress();
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(playerXpBar.progressProperty(), playerXpBar.getProgress())),
                new KeyFrame(Duration.millis(350), new KeyValue(playerXpBar.progressProperty(), p, Interpolator.EASE_BOTH))
        );
        t.play();
        if (playerXpLabel != null) {
            if (playerMon.isMaxLevel()) {
                playerXpLabel.setText("Niveau MAX");
            } else {
                playerXpLabel.setText("XP " + playerMon.getXpIntoCurrentLevel() + " / " + playerMon.getXpNeededForNextLevel());
            }
        }
    }

    private void refreshPlayerName() {
        if (playerNameLabel == null || playerMon == null) return;
        playerNameLabel.setText(playerMon.getName() + "  Lv." + playerMon.getLevel());
    }

    private void refreshEnemyName() {
        if (enemyNameLabel == null || enemyMon == null) return;
        enemyNameLabel.setText(enemyMon.getName() + "  Lv." + enemyMon.getLevel());
    }

    private void refreshPlayerSpriteImage() {
        if (playerSprite == null || playerMon == null) return;
        ImageView fresh = loadMonSprite(playerMon, true);
        if (fresh != null && fresh.getImage() != null) {
            playerSprite.setImage(fresh.getImage());
        }
    }

    private void refreshEnemySpriteImage() {
        if (enemySprite == null || enemyMon == null) return;
        ImageView fresh = loadMonSprite(enemyMon, false);
        if (fresh != null && fresh.getImage() != null) {
            enemySprite.setImage(fresh.getImage());
        }
        resetEnemySpriteVisual();
    }

    private AlterMonCreature enemyMonFallback(List<AlterMonCreature> team) {
        if (team == null || team.isEmpty()) return null;
        return team.stream().filter(Objects::nonNull).findFirst().orElse(null);
    }

    private ImageView loadMonIcon(AlterMonCreature mon) {
        String base = mon.getName().replaceAll("[^A-Za-z0-9]", "");
        String path = "/images/" + base + "Front.png";
        ImageView iv = loadSprite(path, 64, 64);
        if (iv == null) iv = loadSprite("/images/enemy_front.png", 64, 64);
        if (iv != null) iv.setPreserveRatio(true);
        return iv != null ? iv : new ImageView();
    }

    /* =========================================================================
     *  Animations (sprites uniquement) + garde-fou anti-glissade
     * ========================================================================= */
    private void playAttackAnimation(boolean fromPlayer, Runnable onFinished) {
        // Toujours remettre l’HUD à zéro avant une anim (anti-glissade défensive)
        resetHudTransforms();

        ImageView attacker = fromPlayer ? playerSprite : enemySprite;
        if (attacker == null) { if (onFinished != null) onFinished.run(); return; }

        // Stop l’anim précédente du même côté
        SequentialTransition prev = fromPlayer ? playerAttackAnim : enemyAttackAnim;
        if (prev != null) prev.stop();
        attacker.setTranslateX(0);

        double dir = fromPlayer ? +1 : -1;
        TranslateTransition forward = new TranslateTransition(Duration.millis(150), attacker);
        forward.setByX(28 * dir);
        forward.setInterpolator(Interpolator.EASE_OUT);

        TranslateTransition backward = new TranslateTransition(Duration.millis(180), attacker);
        backward.setByX(-28 * dir);
        backward.setInterpolator(Interpolator.EASE_IN);

        SequentialTransition seq = new SequentialTransition(forward, backward);
        if (fromPlayer) playerAttackAnim = seq; else enemyAttackAnim = seq;
        seq.setOnFinished(e -> {
            attacker.setTranslateX(0);
            resetHudTransforms(); // 🔒 remet à zéro toute translation de l’UI après anim
            if (onFinished != null) onFinished.run();
        });
        seq.play();
    }

    /** Petite animation de lancer de GitBall depuis le joueur vers l'ennemi. */
    private void playGitBallAnimation(Runnable onFinished) {
        if (arenaPane == null) {
            if (onFinished != null) onFinished.run();
            return;
        }
        Circle ball = new Circle(8, Color.ORANGE);
        ball.setStroke(Color.WHITE);
        ball.setStrokeWidth(2);
        double startX = arenaPane.getWidth() * 0.25;
        double startY = arenaPane.getHeight() * 0.70;
        ball.setTranslateX(startX);
        ball.setTranslateY(startY);
        arenaPane.getChildren().add(ball);

        TranslateTransition move = new TranslateTransition(Duration.millis(420), ball);
        move.setToX(arenaPane.getWidth() * 0.70);
        move.setToY(arenaPane.getHeight() * 0.32);
        move.setInterpolator(Interpolator.EASE_BOTH);

        ScaleTransition pulse = new ScaleTransition(Duration.millis(420), ball);
        pulse.setToX(0.7); pulse.setToY(0.7);

        ParallelTransition anim = new ParallelTransition(move, pulse);
        anim.setOnFinished(e -> {
            arenaPane.getChildren().remove(ball);
            if (onFinished != null) onFinished.run();
        });
        anim.play();
    }

    /** Réinitialise toute transform potentielle de l’HUD (anti-glissade). */
    private void resetHudTransforms() {
        if (rootBottom != null) { rootBottom.setTranslateX(0); rootBottom.setTranslateY(0); }
        if (menuGrid  != null) { menuGrid.setTranslateX(0);  menuGrid.setTranslateY(0); }
        if (rightCell != null) { rightCell.setTranslateX(0); rightCell.setTranslateY(0); }
        if (dialogBox != null) { dialogBox.setTranslateX(0); dialogBox.setTranslateY(0); }
    }

    private void resetEnemySpriteVisual() {
        if (enemySprite == null) return;
        enemySprite.setVisible(true);
        enemySprite.setOpacity(1.0);
        enemySprite.setScaleX(1.0);
        enemySprite.setScaleY(1.0);
    }

    private boolean isCaptureThrowMessage(String msg) {
        if (msg == null) return false;
        String lower = msg.toLowerCase();
        return lower.contains("lances") && (lower.contains("ball") || lower.contains("gitball"));
    }

    private boolean isCaptureEscapeMessage(String msg) {
        if (msg == null) return false;
        String lower = msg.toLowerCase();
        return lower.contains("s'échappe") || lower.contains("sechappe");
    }

    /** Disparition de l'ennemi dans la balle. */
    private void playCaptureIntoBall(Runnable onFinished) {
        resetEnemySpriteVisual();
        if (enemySprite == null) {
            if (onFinished != null) onFinished.run();
            return;
        }
        ScaleTransition shrink = new ScaleTransition(Duration.millis(320), enemySprite);
        shrink.setToX(0.0);
        shrink.setToY(0.0);
        FadeTransition fade = new FadeTransition(Duration.millis(320), enemySprite);
        fade.setToValue(0.0);
        ParallelTransition pt = new ParallelTransition(shrink, fade);
        pt.setOnFinished(e -> {
            enemySprite.setVisible(false);
            if (onFinished != null) onFinished.run();
        });
        pt.play();
    }

    /** Réapparition de l'ennemi quand la capture échoue. */
    private void playEscapeFromBall(Runnable onFinished) {
        if (enemySprite == null) {
            if (onFinished != null) onFinished.run();
            return;
        }
        enemySprite.setVisible(true);
        enemySprite.setScaleX(0.0);
        enemySprite.setScaleY(0.0);
        enemySprite.setOpacity(0.0);

        ScaleTransition grow = new ScaleTransition(Duration.millis(320), enemySprite);
        grow.setToX(1.0);
        grow.setToY(1.0);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(320), enemySprite);
        fadeIn.setToValue(1.0);
        ParallelTransition pt = new ParallelTransition(grow, fadeIn);
        pt.setOnFinished(e -> {
            resetEnemySpriteVisual();
            if (onFinished != null) onFinished.run();
        });
        pt.play();
    }

    /* =========================================================================
     *  Fin de combat / utilitaires layout
     * ========================================================================= */
    private void endBattle(String finalMsg, BattleOutcome outcome) {
        battleEnded = true;
        stopAttackAnimations();
        queueMessages(List.of(finalMsg), () -> {
            disableMenu(true);
            showArrow(true);
            if (onBattleEnd != null) {
                onBattleEnd.accept(outcome);
            }
        });
    }

    private void stopAttackAnimations() {
        if (playerAttackAnim != null) { playerAttackAnim.stop(); playerAttackAnim = null; }
        if (enemyAttackAnim != null)  { enemyAttackAnim.stop();  enemyAttackAnim = null;  }
        if (playerSprite != null) playerSprite.setTranslateX(0);
        if (enemySprite  != null) enemySprite.setTranslateX(0);
        resetHudTransforms();
        closeAttackChoicePane();
        closeBagPane();
        closeSwitchPane();
    }

    /* =========================================================================
     *  Utils
     * ========================================================================= */
    private static void paneSize(Region r, double w, double h) { r.setMinSize(w,h); r.setPrefSize(w,h); r.setMaxSize(w,h); }

    private static void fullHealSafe(AlterMonCreature m) {
        try {
            try { AlterMonCreature.class.getMethod("setHp", int.class).invoke(m, m.getMaxHp()); return; }
            catch (NoSuchMethodException ignored) {}
            try { AlterMonCreature.class.getMethod("setCurrentHp", int.class).invoke(m, m.getMaxHp()); return; }
            catch (NoSuchMethodException ignored) {}
            try { var f = AlterMonCreature.class.getDeclaredField("currentHp"); f.setAccessible(true); f.setInt(m, m.getMaxHp()); }
            catch (Exception ignored) {}
        } catch (Exception ignored) {}
    }

    private List<Item> initBag(Player player) {
        List<Item> list = new ArrayList<>();
        if (player != null && player.getBag() != null) {
            list.addAll(player.getBag());
        }
        return list;
    }

    private boolean isInsideRightInteractive(Node n) {
        while (n != null) {
            if (n == rightCell || n == menuGrid || n == attackChoicePane || n == bagPane || n == switchPane) return true;
            n = n.getParent();
        }
        return false;
    }

    private void guardAgainstSlide(Node node) {
        if (node == null) return;
        node.setTranslateX(0);
        node.setTranslateY(0);
        node.translateXProperty().addListener((obs, ov, nv) -> {
            if (Math.abs(nv.doubleValue()) > 0.01) node.setTranslateX(0);
        });
        node.translateYProperty().addListener((obs, ov, nv) -> {
            if (Math.abs(nv.doubleValue()) > 0.01) node.setTranslateY(0);
        });
    }
}
