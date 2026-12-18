package com.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Player;
import entities.Type;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.Event;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;
import systems.BattleUI;
import systems.battle.BattleOutcome;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;

/** Optional desktop smoke check; deliberately excluded from headless Maven tests. */
public final class BattleVisualCheck {
    private final Path output = Path.of("target", "visual-check");
    private final CountDownLatch done = new CountDownLatch(1);
    private Throwable failure;
    private Stage stage;
    private BattleUI ui;

    public static void main(String[] args) throws Exception {
        BattleVisualCheck check = new BattleVisualCheck();
        Platform.startup(() -> check.runSafely(check::start));
        if (!check.done.await(90, TimeUnit.SECONDS)) {
            Platform.exit();
            throw new AssertionError("Battle visual check timed out");
        }
        if (check.failure != null) throw new AssertionError("Battle visual check failed", check.failure);
        System.out.println("Battle visual check passed: guard, attack locking, KO, trainer replacement, forced switch, 960x540 and 760x480.");
    }

    private void start() {
        stage = new Stage();
        stage.setTitle("Altermon — vérification des combats");
        AlterMonCreature hero = creature("Sylvram", Type.PLANTE, 120, 60, Type.PLANTE, 38);
        hero.learnAttack(new Attack("Percussion", Type.NORMAL, 20, 100));
        hero.learnAttack(new Attack("Étincelle", Type.ELECTRIQUE, 28, 90));
        hero.learnAttack(new Attack("Reflet", Type.PSY, 40, 75));
        AlterMonCreature foe = creature("Coralune", Type.EAU, 110, 20, Type.EAU, 12);
        Player player = new Player(); player.addAlterMon(hero);
        AtomicInteger callbacks = new AtomicInteger();
        ui = new BattleUI(hero, foe, player, outcome -> {
            require(outcome == BattleOutcome.VICTORY, "Wild battle must finish in victory"); callbacks.incrementAndGet();
        });
        stage.setScene(new Scene(ui, 960, 540)); stage.show();
        driveUntil(this::ready, () -> {
            assertLayout(); snapshot("battle-ready.png");
            fire("#battle-attack"); snapshot("battle-moves.png"); key(KeyCode.ESCAPE);
            fire("#battle-guard");
            after(240, () -> {
                snapshot("battle-guard.png");
                driveUntil(this::ready, () -> {
                    require(hero.getCurrentHp() == 115, "Guard must halve the resisted 9-damage reply");
                    fire("#battle-attack"); fire("#battle-move-0");
                    for (int i = 0; i < 12; i++) key(KeyCode.SPACE);
                    require(!ready(), "Repeated space presses must not unlock an attack animation");
                    after(600, () -> {
                        snapshot("battle-impact.png");
                        driveUntil(this::ready, () -> {
                            require(foe.getCurrentHp() == 24, "Focused super-effective attack must land exactly once");
                            require(hero.getCurrentHp() == 106, "The foe must answer exactly once");
                            fire("#battle-attack"); fire("#battle-move-0");
                            driveUntil(() -> narration().startsWith("Victoire !"), () -> {
                                snapshot("battle-victory.png"); key(KeyCode.SPACE); key(KeyCode.SPACE);
                                require(callbacks.get() == 1, "Victory callback must fire once");
                                key(KeyCode.SPACE); require(callbacks.get() == 1, "Repeated input must not repeat callback");
                                trainerReplacement();
                            });
                        });
                    });
                });
            });
        });
    }

    private void trainerReplacement() {
        AlterMonCreature hero = creature("Pyrolink", Type.FEU, 130, 60, Type.FEU, 95);
        AlterMonCreature first = creature("Sylvram", Type.PLANTE, 60, 20, Type.PLANTE, 10);
        AlterMonCreature next = creature("Voltige", Type.ELECTRIQUE, 150, 20, Type.ELECTRIQUE, 10);
        Player player = new Player(); player.addAlterMon(hero);
        ui = new BattleUI(hero, List.of(first, next), player, true, outcome -> {});
        stage.getScene().setRoot(ui);
        driveUntil(this::ready, () -> {
            fire("#battle-attack"); fire("#battle-move-0");
            driveUntil(this::ready, () -> {
                require(first.isKO(), "First trainer creature must be KO");
                require(next.getCurrentHp() == 150, "Replacement cannot receive the previous attack");
                require(hero.getCurrentHp() == 130, "Replacement cannot attack on the KO turn");
                ImageView sprite = (ImageView) ui.lookup("#enemy-battle-sprite");
                require(sprite.getAccessibleText().startsWith("Voltige"), "Enemy sprite must follow replacement");
                snapshot("battle-trainer-replacement.png"); forcedReplacement();
            });
        });
    }

    private void forcedReplacement() {
        AlterMonCreature weak = creature("Coralune", Type.EAU, 10, 5, Type.EAU, 20);
        AlterMonCreature reserve = creature("Rocobus", Type.NORMAL, 120, 90, Type.NORMAL, 200);
        AlterMonCreature foe = creature("Voltige", Type.ELECTRIQUE, 80, 70, Type.ELECTRIQUE, 30);
        Player player = new Player(); player.addAlterMon(weak); player.addAlterMon(reserve);
        ui = new BattleUI(weak, foe, player, outcome -> {}); stage.getScene().setRoot(ui);
        driveUntil(this::ready, () -> {
            fire("#battle-attack"); fire("#battle-move-0");
            driveUntil(() -> teamChoice("Rocobus") != null, () -> {
                require(weak.isKO(), "The slower active creature must be KO");
                require(foe.getCurrentHp() == 80, "KO creature cannot launch its selected attack");
                snapshot("battle-forced-switch.png"); teamChoice("Rocobus").fire();
                driveUntil(this::ready, () -> {
                    require(reserve.getCurrentHp() == 120, "Forced switch must be free");
                    double borderX = stage.getWidth() - stage.getScene().getWidth();
                    double borderY = stage.getHeight() - stage.getScene().getHeight();
                    stage.setWidth(760 + borderX); stage.setHeight(480 + borderY);
                    after(200, () -> {
                        assertLayout(); snapshot("battle-small-window.png");
                        stage.close(); Platform.exit(); done.countDown();
                    });
                });
            });
        });
    }

    private static AlterMonCreature creature(String name, Type type, int hp, int speed, Type attackType, int power) {
        AlterMonCreature mon = new AlterMonCreature(name, type, 10, hp, speed);
        mon.learnAttack(new Attack("Éclat " + attackType, attackType, power, 100)); return mon;
    }

    private Button teamChoice(String name) {
        return ui.lookupAll(".button").stream().filter(Button.class::isInstance).map(Button.class::cast)
                .filter(button -> button.getText().startsWith(name)).findFirst().orElse(null);
    }

    private boolean ready() {
        Node attack = ui.lookup("#battle-attack"); return attack != null && !attack.isDisabled();
    }

    private String narration() { return ((Label) ui.lookup("#battle-narration")).getText(); }

    private void fire(String selector) {
        ui.applyCss(); ui.layout();
        Button button = (Button) ui.lookup(selector);
        require(button != null && !button.isDisabled(), "Button must be usable: " + selector); button.fire();
    }

    private void key(KeyCode code) {
        Node focus = ui.getScene().getFocusOwner();
        Event.fireEvent(focus == null ? ui.getScene() : focus,
                new KeyEvent(KeyEvent.KEY_PRESSED, "", "", code, false, false, false, false));
    }

    private void driveUntil(BooleanSupplier condition, Runnable continuation) {
        long started = System.nanoTime(); Timeline driver = new Timeline();
        driver.getKeyFrames().add(new KeyFrame(Duration.millis(85), event -> runSafely(() -> {
            if (condition.getAsBoolean()) { driver.stop(); continuation.run(); return; }
            if (System.nanoTime() - started > TimeUnit.SECONDS.toNanos(15)) {
                driver.stop(); throw new AssertionError("Timed out while advancing narration: " + narration());
            }
            key(KeyCode.SPACE);
        })));
        driver.setCycleCount(Timeline.INDEFINITE); driver.play();
    }

    private void after(int millis, Runnable action) {
        new Timeline(new KeyFrame(Duration.millis(millis), event -> runSafely(action))).play();
    }

    private void assertLayout() {
        ui.applyCss(); ui.layout();
        for (String selector : List.of("#battle-arena", "#battle-attack", "#battle-guard", "#battle-sac", "#battle-types", "#battle-narration")) {
            Node node = ui.lookup(selector);
            var bounds = ui.sceneToLocal(node.localToScene(node.getBoundsInLocal()));
            require(bounds.getMinX() >= -1 && bounds.getMinY() >= -1
                            && bounds.getMaxX() <= ui.getWidth() + 1 && bounds.getMaxY() <= ui.getHeight() + 1,
                    "Layout extends outside window: " + selector + " " + bounds);
        }
        for (String selector : List.of("#player-battle-sprite", "#enemy-battle-sprite")) {
            ImageView sprite = (ImageView) ui.lookup(selector);
            require(sprite.getImage() != null && !sprite.getImage().isError(), "Sprite resource must load: " + selector);
        }
    }

    private void snapshot(String name) {
        try {
            ui.applyCss(); ui.layout(); WritableImage image = ui.snapshot(null, null);
            BufferedImage png = new BufferedImage((int) image.getWidth(), (int) image.getHeight(), BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < png.getHeight(); y++) for (int x = 0; x < png.getWidth(); x++) png.setRGB(x, y, image.getPixelReader().getArgb(x, y));
            Files.createDirectories(output); ImageIO.write(png, "png", output.resolve(name).toFile());
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    private static void require(boolean condition, String message) { if (!condition) throw new AssertionError(message); }

    private void runSafely(Runnable task) {
        try { task.run(); }
        catch (Throwable error) { failure = error; if (stage != null) stage.close(); Platform.exit(); done.countDown(); }
    }
}
