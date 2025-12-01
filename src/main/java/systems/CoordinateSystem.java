package systems;

/**
 * Système de conversion entre coordonnées de tuiles et coordonnées en pixels.
 * Gère la taille de tuile globale du jeu.
 */
public class CoordinateSystem {

    private static final int TILE_SIZE = 16;

    // --- Conversion tuile → pixel ---
    public static int toPixel(int tileCoord) {
        return tileCoord * TILE_SIZE;
    }

    // --- Conversion pixel → tuile ---
    public static int toTile(int pixelCoord) {
        return pixelCoord / TILE_SIZE;
    }

    // --- Conversion complète d’un point ---
    public static int[] tileToPixel(int tileX, int tileY) {
        return new int[] { tileX * TILE_SIZE, tileY * TILE_SIZE };
    }

    public static int[] pixelToTile(int pixelX, int pixelY) {
        return new int[] { pixelX / TILE_SIZE, pixelY / TILE_SIZE };
    }

    // --- Getter si besoin ---
    public static int getTileSize() {
        return TILE_SIZE;
    }
}
