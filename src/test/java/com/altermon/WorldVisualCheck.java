package com.altermon;

import entities.AltermonState;
import entities.PNJ;
import entities.Player;
import entities.altermon.Sylvram;
import factory.PNJFactory;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.Event;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TabPane;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;
import systems.*;
import systems.battle.BattleOutcome;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

/**
 * Optional desktop integration check; excluded from normal headless Maven tests.
 * Uses real scene input, transitions, NPCs and isolated saves. Reflection is limited
 * to fixture placement, observations, rendering, and injected battle outcomes;
 * BattleVisualCheck separately exercises the actual combat sequence.
 */
public final class WorldVisualCheck {
    private static final String RHEINE = "/maps/Rheine.json";
    private static final String PORT = "/maps/PortBoucle.json";
    private static final String BOIS = "/maps/BoisMemoire.json";
    private static final String CLAIR = "/maps/Clairval.json";
    private final Path output = Path.of("target", "visual-check");
    private final CountDownLatch done = new CountDownLatch(1);
    private Path saves;
    private Throwable failure;
    private Stage stage;
    private CheckWorld world;
    private Player player;
    private int routeIndex;
    private record Route(String source, int x, int y, String destination) { }
    private final List<Route> routes = List.of(
        new Route(RHEINE, 0, 28, PORT), new Route(PORT, 39, 14, RHEINE),
        new Route(RHEINE, 0, 28, PORT), new Route(PORT, 20, 0, BOIS),
        new Route(BOIS, 20, 35, PORT), new Route(PORT, 20, 0, BOIS),
        new Route(BOIS, 20, 0, CLAIR), new Route(CLAIR, 20, 31, BOIS),
        new Route(BOIS, 20, 0, CLAIR));

    public static void main(String[] args) throws Exception {
        WorldVisualCheck check = new WorldVisualCheck();
        Platform.startup(() -> check.runSafely(check::start));
        if (!check.done.await(120, TimeUnit.SECONDS)) {
            Platform.exit(); throw new AssertionError("World visual check timed out");
        }
        if (check.failure != null) throw new AssertionError("World visual check failed", check.failure);
        System.out.println("World visual check passed: Lise, journal, menu, six directed map links, "
            + "NPC sprites, story order, healing, battle return, quest rewards and save reload.");
    }

    private void start() {
        try {
            Files.createDirectories(output);
            saves = Files.createTempDirectory(output, "world-saves-");
        } catch (Exception e) { throw new RuntimeException(e); }
        System.setProperty("altermon.saveDir", saves.toString());
        SaveSystem.setCurrentSlot(1);
        StorageSystem.setStored(List.of());
        player = new Player("Élodie — contrôle", 13, 30);
        player.setCurrentMap(RHEINE); player.setRivalIntroDone(true);
        Sylvram starter = new Sylvram(); starter.setLevelForEncounter(15); player.setStarter(starter);
        stage = new Stage(); stage.setWidth(1120); stage.setHeight(800);
        stage.setTitle("Altermon — vérification de l'exploration");
        world = new CheckWorld(stage, player); stage.setScene(world);
        viewport(); stage.show(); stage.requestFocus();
        after(300, () -> {
            verifyNpcs(); verifyGating("Mira"); verifyGating("Elio"); verifyGating("Archiviste Nox");
            face(npc("Cartographe Lise")); key(KeyBindings.get(KeyBindings.Action.INTERACT));
            require(player.getAdventure().chapter() == 1, "Talking to Lise must start the quest");
            require(SaveSystem.hasSave(1), "Lise must autosave the quest");
            require(world.message().contains("Lise"), "Lise's dialogue must be visible");
            snapshot("world-lise.png"); closeDialogue(); verifyMenus();
        });
    }

    private void verifyNpcs() {
        for (String name : List.of("Cartographe Lise", "Mira", "Elio", "Archiviste Nox")) {
            PNJ npc = npc(name);
            require(npc.getSprite() != null && !npc.getSprite().isError(), "NPC sprite must load: " + name);
            require(npc.getDialogues() != null && !npc.getDialogues().isEmpty(), "NPC needs dialogue: " + name);
            if (AdventureProgress.isEchoTrainer(name)) {
                require(npc.getTeam() != null && npc.getTeam().size() >= 2, "Story trainers need a team: " + name);
                npc.getTeam().forEach(mon -> require(mon != null && !mon.getAttacks().isEmpty(), "Trainer move kit must load"));
            }
        }
    }

    private void verifyGating(String name) {
        face(npc(name)); key(KeyBindings.get(KeyBindings.Action.INTERACT));
        require(stage.getScene() == world, "Locked trainer cannot start a battle: " + name);
        require(world.message().contains("Chaque Écho"), "Locked trainer must explain the next objective: " + name);
        closeDialogue();
    }

    private void verifyMenus() {
        key(KeyCode.ESCAPE);
        require(menu().isVisible(), "One Escape must open the menu"); snapshot("world-menu.png");
        key(KeyCode.ESCAPE); require(!menu().isVisible(), "Second Escape must close the menu");
        key(KeyCode.J); require(stage.getScene() != world, "J must open the journal");
        snapshot("world-journal-quest.png");
        TabPane tabs = (TabPane) stage.getScene().lookup(".tab-pane");
        require(tabs != null && tabs.getTabs().size() == 3, "Journal needs quest, map and bestiary");
        tabs.getSelectionModel().select(1); snapshot("world-journal-map.png");
        tabs.getSelectionModel().select(2); snapshot("world-journal-bestiary.png");
        key(KeyCode.J); require(stage.getScene() == world, "J must return to the same overworld");
        key(KeyBindings.get(KeyBindings.Action.QUICK_SAVE));
        require(SaveSystem.hasSave(1), "Quick save must create the selected slot");
        after(100, this::travelNext);
    }

    private void travelNext() {
        if (routeIndex >= routes.size()) { verifyHealers(); verifyChapters(); return; }
        Route route = routes.get(routeIndex++);
        place(route.source(), route.x(), route.y());
        require(walkable(route.x(), route.y()), "Exit must be walkable: " + route);
        invoke("checkTeleporters", new Class<?>[0]);
        stage.requestFocus();
        await(() -> route.destination().equals(player.getCurrentMap()) && !transitioning(), () -> {
            require(walkable(player.getTileX(), player.getTileY()), "Arrival must be walkable: " + route);
            snapshot("world-" + route.destination().substring(6).replace(".json", "") + ".png");
            after(100, this::travelNext);
        }, "Transition " + route);
    }

    private void verifyHealers() {
        for (String map : List.of(PORT, CLAIR)) {
            PNJ healer = PNJFactory.getLoadedPNJs().stream()
                .filter(n -> map.equals(n.getCurrentMap()))
                .filter(n -> n.getName().startsWith("Soigneuse ") || n.getName().startsWith("Soigneur "))
                .findFirst().orElseThrow(() -> new AssertionError("Missing healer in " + map));
            face(healer); player.getStarter().setCurrentHp(1);
            key(KeyBindings.get(KeyBindings.Action.INTERACT));
            require(player.getStarter().getCurrentHp() == player.getStarter().getMaxHp(), "Healer must restore HP");
            require(map.equals(player.getLastHealMap()) && player.getLastHealX() == player.getTileX()
                && player.getLastHealY() == player.getTileY(), "Healer must record a safe return location");
            require(world.message().contains("pleine forme"), "Healing needs visible feedback");
            snapshot(map.equals(PORT) ? "world-port-healing.png" : "world-clairval-healing.png"); closeDialogue();
        }
    }

    private void verifyChapters() {
        verifyGating("Elio"); verifyGating("Archiviste Nox");
        int balls = ballCount(player);
        for (String name : List.of("Mira", "Elio", "Archiviste Nox")) {
            PNJ trainer = npc(name); face(trainer);
            for (int i = 0; i < trainer.getDialogues().size() + 2 && stage.getScene() == world; i++)
                key(KeyBindings.get(KeyBindings.Action.INTERACT));
            require(stage.getScene() instanceof BattleScene, "Story dialogue must launch a battle: " + name);
            // Verify overworld's outcome integration; combat actions are tested by BattleVisualCheck.
            invoke("handleBattleOutcome", new Class<?>[]{BattleOutcome.class}, BattleOutcome.VICTORY);
            viewport();
            require(stage.getScene() == world && player.getAdventure().hasDefeated(name), "Victory must return and advance: " + name);
            require(!trainer.isAggressive(), "Won trainer must stay passive: " + name);
            require(world.message().contains("GitBalls"), "Victory must show rewards: " + name);
            closeDialogue();
            face(trainer); key(KeyBindings.get(KeyBindings.Action.INTERACT));
            require(stage.getScene() == world && world.message().contains("Merci"), "Won trainer cannot repeat the challenge");
            closeDialogue();
        }
        require(player.getAdventure().chapter() == 4, "Final victory must finish the chapter");
        require(ballCount(player) == balls + 14, "Story rewards must be granted once per chapter");
        key(KeyCode.J); snapshot("world-journal-complete.png"); key(KeyCode.J);
        key(KeyBindings.get(KeyBindings.Action.QUICK_SAVE));
        verifyReload();
    }

    private void verifyReload() {
        String map = player.getCurrentMap(); int x = player.getTileX(), y = player.getTileY();
        require(SaveSystem.loadGame(1), "Generated save must load");
        Player loaded = AltermonState.getPlayer();
        require(loaded.getName().equals(player.getName()), "UTF-8 player name must survive save reload");
        require(loaded.getAdventure().chapter() == 4, "Quest completion must survive save reload");
        require(loaded.getAdventure().hasCaught("Sylvram"), "Collection must survive save reload");
        require(map.equals(loaded.getCurrentMap()) && x == loaded.getTileX() && y == loaded.getTileY(), "Map position must survive save reload");
        require(ballCount(loaded) == ballCount(player), "Rewards must survive save reload");
        require(loaded.getLastHealMap().equals(CLAIR), "Latest healing location must survive save reload");
        for (String name : List.of("Mira", "Elio", "Archiviste Nox"))
            require(!npc(name).isAggressive(), "Defeated trainer must stay passive after reload: " + name);
        key(KeyCode.ESCAPE); button("Menu principal").fire();
        require(stage.getScene() != world && button("Nouvelle Partie") != null, "Menu principal must return to title");
        after(100, () -> { snapshot("world-title-return.png"); finish(); });
    }

    private void face(PNJ npc) {
        place(npc.getCurrentMap(), (int) npc.getX(), (int) npc.getY());
        int[][] positions = {{0, 1, 0}, {0, -1, 1}, {1, 0, 2}, {-1, 0, 3}};
        for (int[] p : positions) {
            int x = (int) npc.getX() + p[0], y = (int) npc.getY() + p[1];
            if (walkable(x, y)) { invoke("setPlayerPosition", new Class<?>[]{int.class, int.class}, x, y); world.face(p[2]); return; }
        }
        throw new AssertionError("NPC has no accessible adjacent tile: " + npc.getName());
    }

    private void place(String map, int x, int y) {
        require(!world.talking(), "Fixture must not interrupt a dialogue"); InputManager.clearKeys();
        if (!map.equals(player.getCurrentMap())) invoke("loadMap", new Class<?>[]{String.class}, map);
        player.setCurrentMap(map); invoke("setPlayerPosition", new Class<?>[]{int.class, int.class}, x, y);
    }

    private void closeDialogue() {
        for (int i = 0; i < 15 && world.talking(); i++) key(KeyBindings.get(KeyBindings.Action.INTERACT));
        require(!world.talking(), "Dialogue must be dismissible");
    }

    private PNJ npc(String name) { PNJ npc = PNJFactory.findPNJByName(name); require(npc != null, "Missing NPC: " + name); return npc; }
    private static int ballCount(Player player) { return player.getBag().stream().filter(i -> "gitball".equals(i.getId())).mapToInt(items.Item::getQuantity).sum(); }
    private boolean walkable(int x, int y) { return (boolean) invoke("isWalkableTile", new Class<?>[]{int.class, int.class}, x, y); }
    private boolean transitioning() { return !"NONE".equals(field("transitionPhase").toString()); }
    private GameMenuUI menu() { return (GameMenuUI) field("gameMenu"); }
    private void viewport() { stage.setFullScreen(false); stage.setMaximized(false); stage.setWidth(1120); stage.setHeight(800); }
    private Button button(String text) { return stage.getScene().getRoot().lookupAll(".button").stream().filter(Button.class::isInstance).map(Button.class::cast).filter(b -> text.equals(b.getText())).findFirst().orElseThrow(() -> new AssertionError("Missing button: " + text)); }

    private void key(KeyCode code) {
        Scene scene = stage.getScene();
        Event.fireEvent(scene, new KeyEvent(KeyEvent.KEY_PRESSED, "", "", code, false, false, false, false));
        Event.fireEvent(scene, new KeyEvent(KeyEvent.KEY_RELEASED, "", "", code, false, false, false, false));
    }

    private Object invoke(String name, Class<?>[] types, Object... values) {
        try { Method method = OverworldScene.class.getDeclaredMethod(name, types); method.setAccessible(true); return method.invoke(world, values); }
        catch (ReflectiveOperationException e) { throw new RuntimeException(name, e); }
    }
    private Object field(String name) {
        try { Field field = OverworldScene.class.getDeclaredField(name); field.setAccessible(true); return field.get(world); }
        catch (ReflectiveOperationException e) { throw new RuntimeException(name, e); }
    }
    private void await(BooleanSupplier condition, Runnable next, String description) {
        long started = System.nanoTime(); Timeline timer = new Timeline();
        timer.getKeyFrames().add(new KeyFrame(Duration.millis(50), e -> runSafely(() -> {
            if (condition.getAsBoolean()) { timer.stop(); next.run(); }
            else if (System.nanoTime() - started > TimeUnit.SECONDS.toNanos(10)) { timer.stop(); throw new AssertionError("Timed out: " + description); }
        })));
        timer.setCycleCount(Timeline.INDEFINITE); timer.play();
    }
    private void after(int millis, Runnable action) { new Timeline(new KeyFrame(Duration.millis(millis), e -> runSafely(action))).play(); }
    private void snapshot(String filename) {
        try {
            if (stage.getScene() == world) invoke("render", new Class<?>[0]);
            var root = stage.getScene().getRoot(); root.applyCss(); root.layout();
            WritableImage image = root.snapshot(null, null);
            BufferedImage png = new BufferedImage((int) image.getWidth(), (int) image.getHeight(), BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < png.getHeight(); y++) for (int x = 0; x < png.getWidth(); x++) png.setRGB(x, y, image.getPixelReader().getArgb(x, y));
            ImageIO.write(png, "png", output.resolve(filename).toFile());
        } catch (Exception e) { throw new RuntimeException(e); }
    }
    private static void require(boolean condition, String message) { if (!condition) throw new AssertionError(message); }
    private void finish() { InputManager.clear(); System.clearProperty("altermon.saveDir"); if (stage != null) stage.close(); Platform.exit(); done.countDown(); }
    private void runSafely(Runnable action) { try { action.run(); } catch (Throwable error) { failure = error; finish(); } }
    private static final class CheckWorld extends OverworldScene {
        CheckWorld(Stage stage, Player player) { super(stage, player); }
        void face(int direction) { currentDirection = direction; }
        boolean talking() { return dialogueActive; }
        String message() { return dialogueLabel.getText(); }
    }
}
