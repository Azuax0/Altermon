package com.altermon;

import com.google.gson.Gson;
import entities.AltermonState;
import entities.Player;
import factory.PNJFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import systems.*;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class AdventureProgressTest {
    @TempDir Path saves;

    @AfterEach void reset() {
        System.clearProperty("altermon.saveDir");
        AltermonState.setPlayer(null);
        StorageSystem.setStored(java.util.List.of());
    }

    @Test void chaptersRequireOrderedVictoriesAndRewardOnlyOnce() {
        Player p = new Player();
        var quest = p.getAdventure();
        assertFalse(quest.canChallenge("Mira"));
        assertEquals("", quest.victory(p, "Archiviste Nox"));
        quest.beginEchoes();
        assertTrue(quest.canChallenge("Mira"));
        assertFalse(quest.canChallenge("Elio"));
        int balls = p.getBag().getFirst().getQuantity();
        assertFalse(quest.victory(p, "Mira").isBlank());
        assertEquals(balls + 3, p.getBag().getFirst().getQuantity());
        assertEquals("", quest.victory(p, "Mira"));
        assertEquals(balls + 3, p.getBag().getFirst().getQuantity());
        quest.victory(p, "Elio");
        quest.victory(p, "Archiviste Nox");
        assertEquals(4, quest.chapter());
        assertFalse(quest.canChallenge("Archiviste Nox"));
    }

    @Test void saveReloadRetainsQuestRewardsCollectionAndDefeatedTrainers() {
        System.setProperty("altermon.saveDir", saves.toString());
        Player p = new Player("Élodie", 5, 7);
        p.setCurrentMap("/maps/PortBoucle.json");
        p.getAdventure().beginEchoes();
        p.getAdventure().victory(p, "Mira");
        p.getAdventure().rememberDefeated("Matteo");
        p.getAdventure().observe("Coralune");
        AltermonState.setPlayer(p);
        PNJFactory.loadAllPNJ();
        SaveSystem.saveGame(1);
        AltermonState.setPlayer(null);
        assertTrue(SaveSystem.loadGame(1));
        Player loaded = AltermonState.getPlayer();
        assertEquals("Élodie", loaded.getName());
        assertEquals(2, loaded.getAdventure().chapter());
        assertTrue(loaded.getAdventure().hasSeen("Coralune"));
        assertEquals(8, loaded.getBag().stream().filter(i -> i.getId().equals("gitball")).findFirst().orElseThrow().getQuantity());
        PNJFactory.loadAllPNJ(); // The overworld reloads NPC definitions after SaveSystem.
        assertFalse(PNJFactory.findPNJByName("Matteo").isAggressive());
        assertEquals(1, PNJFactory.getLoadedPNJs().stream().filter(n -> n.getName().equals("Matteo")).count());
        assertEquals(PNJFactory.getLoadedPNJs().size(), PNJFactory.getLoadedPNJs().stream()
                .map(entities.PNJ::getName).distinct().count(), "Trainer names are save identities and must be unique");
    }

    @Test void oldPlayerJsonWithoutAdventureOrTransientBagCanResume() {
        Player p = new Gson().fromJson("{\"name\":\"Ancienne partie\",\"team\":[],\"starterKitGiven\":true}", Player.class);
        assertEquals(0, p.getAdventure().chapter());
        p.addItem(new items.GitBall());
        assertFalse(p.getBag().isEmpty());
        p.getAdventure().beginEchoes();
        assertEquals(1, p.getAdventure().chapter());
    }
}
