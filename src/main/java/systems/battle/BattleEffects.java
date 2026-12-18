package systems.battle;

import entities.Type;
import entities.battle.AttackResult;
import javafx.animation.*;
import javafx.geometry.Bounds;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.util.Duration;

/** Procedural effects keep the original pixel sprites readable at every resolution. */
public final class BattleEffects {
    private BattleEffects() { }

    public static String color(Type type) {
        return switch (type) {
            case FEU -> "#ff8754";
            case EAU -> "#65d9fa";
            case PLANTE -> "#9ce46e";
            case ELECTRIQUE -> "#ffe16b";
            case PSY -> "#d99bff";
            case LEGENDAIRE -> "#fff0ae";
            default -> "#e7eef5";
        };
    }

    public static Animation idle(ImageView sprite, boolean player) {
        Timeline breathing = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(sprite.scaleYProperty(), 1),
                        new KeyValue(sprite.rotateProperty(), player ? -1.1 : 1.1)),
                new KeyFrame(Duration.millis(player ? 950 : 1120),
                        new KeyValue(sprite.scaleYProperty(), 1.035, Interpolator.EASE_BOTH),
                        new KeyValue(sprite.rotateProperty(), player ? 1.1 : -1.1, Interpolator.EASE_BOTH)));
        breathing.setAutoReverse(true);
        breathing.setCycleCount(Animation.INDEFINITE);
        return breathing;
    }

    public static Animation attack(Pane arena, ImageView attacker, ImageView target,
                                   AttackResult result, Runnable impact, Runnable finished) {
        Bounds origin = attacker.getBoundsInParent();
        Bounds destination = target.getBoundsInParent();
        double sx = origin.getCenterX(), sy = origin.getCenterY();
        double ex = destination.getCenterX(), ey = destination.getCenterY();
        double direction = Math.signum(ex - sx);
        Color color = Color.web(color(result.getType()));
        Group effects = new Group();
        effects.setManaged(false);
        effects.setMouseTransparent(true);
        arena.getChildren().add(effects);

        Node projectile = projectile(result.getType(), color);
        projectile.setTranslateX(sx);
        projectile.setTranslateY(sy);
        projectile.setOpacity(0);
        projectile.setEffect(new DropShadow(16, color));
        effects.getChildren().add(projectile);

        TranslateTransition lunge = new TranslateTransition(Duration.millis(135), attacker);
        lunge.setFromX(0);
        lunge.setToX(direction * 30);
        lunge.setInterpolator(Interpolator.EASE_OUT);
        Timeline flight = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(projectile.opacityProperty(), 1)),
                new KeyFrame(Duration.millis(320),
                        new KeyValue(projectile.translateXProperty(), ex + (result.isHit() ? 0 : direction * 55)),
                        new KeyValue(projectile.translateYProperty(), ey - (result.isHit() ? 0 : 60)),
                        new KeyValue(projectile.rotateProperty(), result.getType() == Type.PLANTE ? 320 : 30)));
        flight.setOnFinished(e -> {
            projectile.setOpacity(0);
            impact.run();
        });

        ParallelTransition burst = new ParallelTransition();
        if (result.isHit()) {
            for (int i = 0; i < 14; i++) {
                double angle = i * Math.PI * 2 / 14;
                Node particle = particle(result.getType(), color, i);
                particle.setTranslateX(ex);
                particle.setTranslateY(ey);
                particle.setOpacity(0);
                effects.getChildren().add(particle);
                double distance = 40 + (i % 4) * 15;
                Timeline trail = new Timeline(
                        new KeyFrame(Duration.ZERO, new KeyValue(particle.opacityProperty(), 1)),
                        new KeyFrame(Duration.millis(420), new KeyValue(particle.opacityProperty(), 0),
                                new KeyValue(particle.translateXProperty(), ex + Math.cos(angle) * distance),
                                new KeyValue(particle.translateYProperty(), ey + Math.sin(angle) * distance),
                                new KeyValue(particle.rotateProperty(), i * 37)));
                burst.getChildren().add(trail);
            }
            Circle ring = new Circle(ex, ey, 14, Color.TRANSPARENT);
            ring.setStroke(color);
            ring.setStrokeWidth(4);
            ring.setOpacity(0);
            effects.getChildren().add(ring);
            burst.getChildren().add(new Timeline(
                    new KeyFrame(Duration.ZERO, new KeyValue(ring.opacityProperty(), 0.95)),
                    new KeyFrame(Duration.millis(400), new KeyValue(ring.radiusProperty(), 72),
                            new KeyValue(ring.opacityProperty(), 0))));
            burst.getChildren().add(new Timeline(
                    new KeyFrame(Duration.ZERO, new KeyValue(target.translateXProperty(), 0)),
                    new KeyFrame(Duration.millis(60), new KeyValue(target.translateXProperty(), 11)),
                    new KeyFrame(Duration.millis(120), new KeyValue(target.translateXProperty(), -9), new KeyValue(target.opacityProperty(), .35)),
                    new KeyFrame(Duration.millis(180), new KeyValue(target.translateXProperty(), 7)),
                    new KeyFrame(Duration.millis(240), new KeyValue(target.translateXProperty(), 0), new KeyValue(target.opacityProperty(), 1))));
        }
        String feedback = !result.isHit() ? "ESQUIVÉ !"
                : "−" + result.getDamage() + (result.getEffectiveness() > 1 ? "  SUPER EFFICACE" : result.getEffectiveness() < 1 ? "  RÉSISTÉ" : " PV");
        Label number = new Label(feedback);
        number.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: "
                + (result.getEffectiveness() > 1 ? "#fff39b" : "white") + ";");
        number.setEffect(new DropShadow(4, Color.web("#142637")));
        number.setTranslateX(ex - 75);
        number.setTranslateY(ey - 65);
        number.setOpacity(0);
        effects.getChildren().add(number);
        burst.getChildren().add(new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(number.opacityProperty(), 1)),
                new KeyFrame(Duration.millis(620), new KeyValue(number.translateYProperty(), ey - 105)),
                new KeyFrame(Duration.millis(800), new KeyValue(number.opacityProperty(), 0))));
        TranslateTransition recoil = new TranslateTransition(Duration.millis(230), attacker);
        recoil.setToX(0);
        burst.getChildren().add(recoil);
        SequentialTransition animation = new SequentialTransition(lunge, flight, burst);
        animation.setOnFinished(e -> {
            arena.getChildren().remove(effects);
            attacker.setTranslateX(0);
            target.setTranslateX(0);
            target.setOpacity(1);
            finished.run();
        });
        return animation;
    }

    private static Node projectile(Type type, Color color) {
        return switch (type) {
            case FEU -> { Polygon flame = new Polygon(-22, 12, -8, -8, -3, -24, 8, -4, 24, 5, 8, 18); flame.setFill(color); yield flame; }
            case ELECTRIQUE -> {
                Polyline bolt = new Polyline(-32, 7, -12, -13, -5, 10, 12, -12, 29, 4);
                bolt.setStroke(color); bolt.setStrokeWidth(7); yield bolt;
            }
            case PLANTE -> { Ellipse leaf = new Ellipse(20, 9); leaf.setFill(color); yield leaf; }
            case PSY, LEGENDAIRE -> {
                Circle orb = new Circle(17, Color.TRANSPARENT);
                orb.setStroke(color); orb.setStrokeWidth(5); yield orb;
            }
            case EAU -> new Circle(16, color);
            default -> { Rectangle slash = new Rectangle(-4, -25, 8, 50); slash.setFill(color); slash.setRotate(40); yield slash; }
        };
    }

    private static Node particle(Type type, Color color, int index) {
        Shape shape = type == Type.PLANTE ? new Ellipse(8, 3)
                : type == Type.ELECTRIQUE || type == Type.NORMAL ? new Rectangle(3, 11)
                : new Circle(3 + index % 4);
        shape.setFill(index % 3 == 0 ? Color.WHITE : color);
        return shape;
    }

    public static Animation guard(Pane arena, ImageView sprite, Runnable finished) {
        Bounds bounds = sprite.getBoundsInParent();
        Circle shield = new Circle(bounds.getCenterX(), bounds.getCenterY(), bounds.getWidth() * .48);
        shield.setManaged(false);
        shield.setMouseTransparent(true);
        shield.setFill(Color.web("#8adff9", .14));
        shield.setStroke(Color.web("#acf1ff"));
        shield.setStrokeWidth(4);
        arena.getChildren().add(shield);
        Timeline pulse = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(shield.scaleXProperty(), .6), new KeyValue(shield.scaleYProperty(), .6)),
                new KeyFrame(Duration.millis(300), new KeyValue(shield.scaleXProperty(), 1.1), new KeyValue(shield.scaleYProperty(), 1.1)),
                new KeyFrame(Duration.millis(640), new KeyValue(shield.opacityProperty(), 0)));
        pulse.setOnFinished(e -> { arena.getChildren().remove(shield); finished.run(); });
        return pulse;
    }
}
