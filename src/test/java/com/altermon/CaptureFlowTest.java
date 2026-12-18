package com.altermon;

import entities.AlterMonCreature;
import entities.Player;
import entities.Type;
import items.CaptureDevice;
import org.junit.jupiter.api.Test;
import systems.battle.BattleEngine;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class CaptureFlowTest {

    @Test
    void captureAddsEnemyToTeamWhenSuccessful() {
        Player player = new Player();
        AlterMonCreature starter = new AlterMonCreature("Starter", Type.NORMAL, 5, 30);
        player.setStarter(starter);

        AlterMonCreature enemy = new AlterMonCreature("Wildie", Type.NORMAL, 3, 20);

        // A deterministic successful roll; even a good ball can otherwise fail.
        CaptureDevice device = new CaptureDevice("testball", "TestBall", "Capture forcée", 1.0);
        device.setQuantity(1);

        BattleEngine engine = new BattleEngine(player, starter, enemy, new Random(0) {
            @Override public double nextDouble() { return 0; }
        });
        engine.useItem(device);

        // L'ennemi doit être ajouté à l'équipe (2 membres)
        assertEquals(2, player.getTeam().size(), "L'équipe doit contenir le Pokémon capturé");
        assertTrue(player.getTeam().contains(enemy), "L'ennemi capturé doit être ajouté à l'équipe");
        assertEquals(0, device.getQuantity(), "La capture consomme exactement une balle");
    }
}
