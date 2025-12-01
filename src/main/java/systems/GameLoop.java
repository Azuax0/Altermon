package systems;

import javafx.animation.AnimationTimer;
import javafx.scene.image.ImageView;
import entities.*;

public class GameLoop extends AnimationTimer {

    private final Player player;
    private final ImageView playerSprite;
    private final MapManager map;

    public GameLoop(ImageView playerSprite, Player player, MapManager map) {
        this.playerSprite = playerSprite;
        this.player = player;
        this.map = map;
    }

    @Override
    public void handle(long now) {
        // 1️⃣ Position du sprite = coordonnées en pixels du joueur
        playerSprite.setX(player.getX());
        playerSprite.setY(player.getY());

        // 2️⃣ Coordonnées en tuiles pour les collisions / interactions
        int tileX = player.getTileX();
        int tileY = player.getTileY();

        // Vérifie qu'on reste dans les bornes de la carte
        int[][] mapData = map.getMapData();
        int height = mapData.length;
        int width = mapData[0].length;

        if (tileX < 0 || tileY < 0 || tileX >= width || tileY >= height) {
            System.out.println("⚠️ Joueur hors limites !");
            return;
        }

        int tileValue = mapData[tileY][tileX];

        // 🌿 Exemple de zone spéciale
        if (tileValue == 5) {
            System.out.println("🌿 Joueur dans les hautes herbes !");
        }

        // 💥 Tuile bloquée
        if (map.isBlocked(tileX, tileY)) {
            // System.out.println("🚫 Collision !");
        }
    }

}
