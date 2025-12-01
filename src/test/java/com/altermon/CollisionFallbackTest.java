package com.altermon;

import org.junit.jupiter.api.Test;
import systems.TeleportConfig;

import static org.junit.jupiter.api.Assertions.*;

class CollisionFallbackTest {

    @Test
    void manualCollisionForEgliseBuildsBordersAndKeepsExitOpen() {
        int width = 25;
        int height = 31;
        int[][] collision = TeleportConfig.manualCollisionFor(TeleportConfig.MAP_EGLISE, width, height);
        assertNotNull(collision, "Une couche de collision manuelle doit être générée");

        // Bords bloqués
        assertEquals(1, collision[0][0], "Coin supérieur gauche bloqué");
        assertEquals(1, collision[height - 1][width - 1], "Coin inférieur droit bloqué");

        // Intérieur libre
        assertEquals(0, collision[height / 2][width / 2], "Intérieur libre");

        // Sortie église dégagée
        assertEquals(0, collision[height - 1][12], "Case de sortie dégagée");
    }
}
