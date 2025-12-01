package com.altermon;

import entities.AlterMonCreature;
import entities.Type;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AlterMonCreatureExperienceTest {

    @Test
    void levelUpIncreasesLevelAndHp() {
        AlterMonCreature mon = new AlterMonCreature("TestMon", Type.NORMAL, 1, 20);
        int hpBefore = mon.getMaxHp();
        int lvlBefore = mon.getLevel();

        int xpNeeded = mon.getXpNeededForNextLevel();
        mon.addExperience(xpNeeded);

        assertEquals(lvlBefore + 1, mon.getLevel(), "Le niveau doit augmenter");
        assertTrue(mon.getMaxHp() > hpBefore, "Les PV max doivent augmenter après montée de niveau");
        assertEquals(mon.getMaxHp(), mon.getCurrentHp(), "Les PV actuels sont soignés après gain de PV");
    }
}
