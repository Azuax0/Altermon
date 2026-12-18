package com.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Player;
import entities.Type;
import entities.battle.AttackResult;
import items.CaptureDevice;
import items.Potion;
import org.junit.jupiter.api.Test;
import systems.StorageSystem;
import systems.battle.*;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class BattleTacticsTest {
    private static Random controlled(double captureRoll) {
        return new Random(0) {
            @Override public int nextInt(int bound) { return 0; }
            @Override public double nextDouble() { return captureRoll; }
        };
    }

    private static AlterMonCreature mon(String name, Type type, int hp, int speed, int power) {
        AlterMonCreature mon = new AlterMonCreature(name, type, 10, hp, speed);
        mon.learnAttack(new Attack("Impact", Type.NORMAL, power, 100));
        return mon;
    }

    private static List<BattleStep> attacks(BattleResolution resolution) {
        return resolution.steps().stream().filter(s -> s.type() == BattleStepType.ATTACK).toList();
    }

    private static void apply(BattleResolution resolution) {
        attacks(resolution).forEach(s -> s.result().apply());
    }

    @Test void guardHalvesReplyAndBoostsExactlyOneAttackWithoutStacking() {
        AlterMonCreature hero = mon("Hero", Type.NORMAL, 200, 30, 20);
        AlterMonCreature foe = mon("Foe", Type.NORMAL, 200, 10, 30);
        BattleEngine engine = new BattleEngine(null, hero, List.of(foe), false, controlled(0));
        BattleResolution guard = engine.handleAction(BattleAction.guard());
        assertEquals(15, attacks(guard).getFirst().result().getDamage());
        assertEquals(200, hero.getCurrentHp(), "Damage waits for animation impact");
        apply(guard);
        assertEquals(185, hero.getCurrentHp());
        assertTrue(engine.isFocused());
        apply(engine.handleAction(BattleAction.guard()));
        BattleResolution focused = engine.handleAction(BattleAction.attack(0));
        assertEquals(30, attacks(focused).getFirst().result().getDamage());
        assertEquals(30, attacks(focused).getLast().result().getDamage(), "Guard protects one enemy attempt only");
        apply(focused);
        assertFalse(engine.isFocused());
        assertEquals(20, attacks(engine.handleAction(BattleAction.attack(0))).getFirst().result().getDamage());
    }

    @Test void deferredDamageIsAppliedOnceEvenWhenClientDoesNotRenderIt() {
        AlterMonCreature hero = mon("Hero", Type.NORMAL, 100, 20, 20);
        AlterMonCreature foe = mon("Foe", Type.NORMAL, 100, 10, 10);
        BattleEngine engine = new BattleEngine(null, hero, List.of(foe), false, controlled(0));
        BattleResolution first = engine.handleAction(BattleAction.attack(0));
        engine.handleAction(BattleAction.bag());
        assertEquals(80, foe.getCurrentHp());
        assertEquals(90, hero.getCurrentHp());
        apply(first); apply(first);
        assertEquals(80, foe.getCurrentHp());
        assertEquals(90, hero.getCurrentHp());
    }

    @Test void fasterLethalEnemyStopsPlayerAndRequiresFreeSwitch() {
        Player player = new Player();
        AlterMonCreature hero = mon("Hero", Type.NORMAL, 15, 10, 100);
        AlterMonCreature reserve = mon("Reserve", Type.NORMAL, 100, 30, 20);
        AlterMonCreature foe = mon("Foe", Type.NORMAL, 100, 40, 30);
        player.setStarter(hero); player.addAlterMon(reserve);
        BattleEngine engine = new BattleEngine(player, hero, List.of(foe), true, controlled(0));
        BattleResolution ko = engine.handleAction(BattleAction.attack(0));
        assertEquals(1, attacks(ko).size());
        assertFalse(attacks(ko).getFirst().fromPlayer());
        assertTrue(ko.forcePlayerSwitch());
        BattleResolution illegal = engine.handleAction(BattleAction.guard());
        assertTrue(illegal.forcePlayerSwitch()); assertTrue(attacks(illegal).isEmpty());
        assertTrue(hero.isKO());
        BattleResolution replacement = engine.switchPlayerMon(reserve);
        assertFalse(replacement.forcePlayerSwitch());
        assertTrue(attacks(replacement).isEmpty(), "Forced replacement must not cost another turn");
        assertSame(reserve, engine.getPlayerMon()); assertEquals(100, reserve.getCurrentHp());
    }

    @Test void enemyTeamAdvancesAfterLethalHitWithoutGhostCounterattack() {
        AlterMonCreature hero = mon("Hero", Type.NORMAL, 100, 50, 50);
        AlterMonCreature first = mon("First", Type.NORMAL, 20, 10, 99);
        AlterMonCreature second = mon("Second", Type.NORMAL, 20, 10, 99);
        int startingXp = hero.getTotalExperience();
        BattleEngine engine = new BattleEngine(null, hero, List.of(first, second), true, controlled(0));
        BattleResolution opening = engine.handleAction(BattleAction.attack(0));
        assertSame(second, opening.newEnemyMon());
        assertEquals(1, attacks(opening).size());
        assertSame(first, attacks(opening).getFirst().result().getTarget());
        apply(opening); assertTrue(first.isKO()); assertFalse(second.isKO());
        BattleResolution finish = engine.handleAction(BattleAction.attack(0));
        assertEquals(BattleOutcome.VICTORY, finish.outcome());
        assertEquals(1, attacks(finish).size()); apply(finish); assertTrue(second.isKO());
        assertEquals(startingXp + 2 * (int) Math.round(6 * Math.pow(10, 1.6)), hero.getTotalExperience(),
                "Every defeated trainer creature must contribute experience");
        assertTrue(attacks(engine.handleAction(BattleAction.attack(0))).isEmpty());
    }

    @Test void opponentChoosesReliableTypeAdvantage() {
        AlterMonCreature hero = mon("Hero", Type.EAU, 300, 50, 1);
        AlterMonCreature foe = new AlterMonCreature("Foe", Type.NORMAL, 10, 300, 10);
        foe.learnAttack(new Attack("Feu", Type.FEU, 50, 100));
        foe.learnAttack(new Attack("Éclair", Type.ELECTRIQUE, 40, 100));
        foe.learnAttack(new Attack("Hasard", Type.NORMAL, 100, 20));
        BattleEngine engine = new BattleEngine(null, hero, List.of(foe), false, controlled(0));
        AttackResult result = attacks(engine.handleAction(BattleAction.attack(0))).getLast().result();
        assertEquals("Éclair", result.getMove().getName()); assertEquals(60, result.getDamage());
    }

    @Test void trainerCaptureAndFleeAreRefusedWithoutSpendingItemOrTakingDamage() {
        AlterMonCreature hero = mon("Hero", Type.NORMAL, 100, 20, 20);
        AlterMonCreature foe = mon("Foe", Type.NORMAL, 100, 10, 20);
        CaptureDevice ball = new CaptureDevice("ball", "Ball", "", 1); ball.setQuantity(2);
        BattleEngine engine = new BattleEngine(null, hero, List.of(foe), true, controlled(0));
        assertTrue(attacks(engine.useItem(ball)).isEmpty()); assertEquals(2, ball.getQuantity());
        assertEquals(BattleOutcome.IN_PROGRESS, engine.handleAction(BattleAction.run()).outcome());
        assertEquals(100, hero.getCurrentHp());
    }

    @Test void failedCaptureConsumesOneItemAndAllowsEnemyReply() {
        Player player = new Player();
        AlterMonCreature hero = mon("Hero", Type.NORMAL, 100, 20, 20);
        AlterMonCreature foe = mon("Foe", Type.NORMAL, 100, 10, 20);
        player.setStarter(hero);
        CaptureDevice ball = new CaptureDevice("ball", "Ball", "", 1); ball.setQuantity(2);
        BattleEngine engine = new BattleEngine(player, hero, List.of(foe), false, controlled(.99));
        BattleResolution miss = engine.useItem(ball); apply(miss);
        assertEquals(1, ball.getQuantity()); assertEquals(80, hero.getCurrentHp());
        assertEquals(1, player.getTeam().size()); assertEquals(BattleOutcome.IN_PROGRESS, miss.outcome());
    }

    @Test void switchingResetsFocusAndOnlyAcceptsTeamMembers() {
        Player player = new Player();
        AlterMonCreature hero = mon("Hero", Type.NORMAL, 100, 30, 20);
        AlterMonCreature reserve = mon("Reserve", Type.NORMAL, 100, 30, 20);
        AlterMonCreature outsider = mon("Outsider", Type.NORMAL, 100, 30, 20);
        AlterMonCreature foe = mon("Foe", Type.NORMAL, 200, 10, 20);
        player.setStarter(hero); player.addAlterMon(reserve);
        BattleEngine engine = new BattleEngine(player, hero, List.of(foe), false, controlled(0));
        apply(engine.handleAction(BattleAction.guard()));
        assertTrue(attacks(engine.switchPlayerMon(outsider)).isEmpty()); assertSame(hero, engine.getPlayerMon());
        BattleResolution switched = engine.switchPlayerMon(reserve); apply(switched);
        assertFalse(engine.isFocused()); assertEquals(80, reserve.getCurrentHp());
        assertSame(reserve, engine.getPlayerMon());
    }

    @Test void missCannotDamageOrReportKoAndKoPredictionStaysStableAfterApply() {
        AlterMonCreature hero = mon("Hero", Type.NORMAL, 20, 10, 20);
        AttackResult miss = new AttackResult(false, 100, "miss", hero);
        miss.apply(); assertEquals(20, hero.getCurrentHp()); assertFalse(miss.wouldKO());
        AttackResult small = new AttackResult(true, 11, "hit", hero);
        small.apply(); assertFalse(small.wouldKO(), "The same damage must not be subtracted twice for KO detection");
        AttackResult lethal = new AttackResult(true, 20, "hit", hero);
        assertTrue(lethal.wouldKO()); lethal.apply(); assertTrue(lethal.wouldKO());
    }

    @Test void potionAtFullHealthIsNotWastedAndHealingCostsOneTurn() {
        AlterMonCreature hero = mon("Hero", Type.NORMAL, 100, 20, 20);
        AlterMonCreature foe = mon("Foe", Type.NORMAL, 100, 10, 10);
        Potion potion = new Potion("p", "Potion", "", 30); potion.setQuantity(2);
        BattleEngine engine = new BattleEngine(null, hero, List.of(foe), false, controlled(0));
        assertTrue(attacks(engine.useItem(potion)).isEmpty()); assertEquals(2, potion.getQuantity());
        hero.setCurrentHp(50); apply(engine.useItem(potion));
        assertEquals(1, potion.getQuantity()); assertEquals(70, hero.getCurrentHp());
    }

    @Test void captureWithFullTeamStoresTheCreatureAndEmptyBallDoesNotSpendATurn() {
        List<AlterMonCreature> originalStorage = List.copyOf(StorageSystem.getStored());
        try {
            Player player = new Player();
            AlterMonCreature hero = mon("Hero", Type.NORMAL, 100, 20, 20);
            player.setStarter(hero);
            for (int i = 0; i < 5; i++) player.addAlterMon(mon("Reserve" + i, Type.NORMAL, 100, 20, 20));
            AlterMonCreature foe = mon("Foe", Type.NORMAL, 100, 10, 20);
            BattleEngine engine = new BattleEngine(player, hero, List.of(foe), false, controlled(0));
            CaptureDevice ball = new CaptureDevice("ball", "Ball", "", 1);
            ball.setQuantity(0);
            assertTrue(attacks(engine.useItem(ball)).isEmpty()); assertEquals(100, hero.getCurrentHp());
            ball.setQuantity(1);
            assertEquals(BattleOutcome.VICTORY, engine.useItem(ball).outcome());
            assertEquals(6, player.getTeam().size()); assertTrue(StorageSystem.getStored().contains(foe));
            assertEquals(0, ball.getQuantity());
        } finally {
            StorageSystem.setStored(originalStorage);
        }
    }

    @Test void lastCreatureKoFinishesBattleAndCannotAttackAgain() {
        AlterMonCreature hero = mon("Hero", Type.NORMAL, 15, 10, 100);
        AlterMonCreature foe = mon("Foe", Type.NORMAL, 100, 40, 30);
        BattleEngine engine = new BattleEngine(null, hero, List.of(foe), false, controlled(0));
        BattleResolution loss = engine.handleAction(BattleAction.attack(0));
        assertEquals(BattleOutcome.DEFEAT, loss.outcome()); assertFalse(loss.forcePlayerSwitch());
        assertEquals(1, attacks(loss).size());
        BattleResolution after = engine.handleAction(BattleAction.attack(0));
        assertTrue(hero.isKO()); assertEquals(100, foe.getCurrentHp());
        assertEquals(BattleOutcome.DEFEAT, after.outcome()); assertTrue(after.steps().isEmpty());
    }
}
