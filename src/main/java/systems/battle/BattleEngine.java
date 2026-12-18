package systems.battle;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.AlterMonCreature.ExperienceGain;
import entities.battle.AttackResult;
import entities.Player;
import entities.TypeChart;
import items.CaptureDevice;
import items.Item;
import items.Potion;
import systems.BattlePhase;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Pure battle logic inspired by Pokémon's turn based system. Responsible for
 * ordering turns, handling KO checks, flee attempts and emitting narration
 * steps consumable by any UI.
 */
public final class BattleEngine {
    private AlterMonCreature playerMon;
    private AlterMonCreature enemyMon;
    private final List<AlterMonCreature> enemyTeam;
    private final Player player;
    private final Random rng;
    private boolean freeSwitchAvailable = false;
    private final boolean trainerBattle;
    private final List<AttackResult> pendingResults = new ArrayList<>();
    private boolean guarding;
    private boolean focused;
    private int defeatedExperience;

    private BattlePhase phase = BattlePhase.ACTION_SELECT;
    private BattleOutcome outcome = BattleOutcome.IN_PROGRESS;

    public BattleEngine(AlterMonCreature playerMon, AlterMonCreature enemyMon) {
        this(null, playerMon, List.of(enemyMon), false, new Random());
    }

    public BattleEngine(Player player, AlterMonCreature playerMon, AlterMonCreature enemyMon) {
        this(player, playerMon, List.of(enemyMon), false, new Random());
    }

    public BattleEngine(Player player, AlterMonCreature playerMon, AlterMonCreature enemyMon, Random rng) {
        this(player, playerMon, List.of(enemyMon), false, rng);
    }

    public BattleEngine(Player player, AlterMonCreature playerMon, List<AlterMonCreature> enemyTeam) {
        this(player, playerMon, enemyTeam, false, new Random());
    }

    public BattleEngine(Player player, AlterMonCreature playerMon, List<AlterMonCreature> enemyTeam, boolean trainerBattle) {
        this(player, playerMon, enemyTeam, trainerBattle, new Random());
    }

    public BattleEngine(Player player, AlterMonCreature playerMon, List<AlterMonCreature> enemyTeam, boolean trainerBattle, Random rng) {
        this.player = player;
        this.playerMon = Objects.requireNonNull(playerMon, "playerMon");
        if (enemyTeam == null || enemyTeam.stream().noneMatch(m -> m != null && !m.isKO())) {
            throw new IllegalArgumentException("At least one healthy enemy is required");
        }
        this.enemyTeam = new ArrayList<>(enemyTeam);
        this.enemyMon = firstAlive(this.enemyTeam);
        this.rng = Objects.requireNonNull(rng, "rng");
        this.trainerBattle = trainerBattle;
    }

    public BattleResolution start() {
        List<BattleStep> steps = List.of(BattleStep.message(trainerBattle
                ? "L'adversaire envoie " + enemyMon.getName() + " !"
                : "Un " + enemyMon.getName() + " sauvage apparaît !"));
        phase = BattlePhase.ACTION_SELECT;
        outcome = BattleOutcome.IN_PROGRESS;
        return new BattleResolution(phase, outcome, steps);
    }

    public BattleResolution handleAction(BattleAction action) {
        settlePreviousResults();
        if (outcome != BattleOutcome.IN_PROGRESS) {
            return new BattleResolution(phase, outcome, List.of());
        }
        Objects.requireNonNull(action, "action");
        if (freeSwitchAvailable && action.type() != BattleActionType.SWITCH) {
            return basicMessage("Choisis d'abord un autre Altermon !");
        }
        return switch (action.type()) {
            case ATTACK -> resolveAttack(action.attackIndex());
            case GUARD -> resolveGuard();
            case RUN -> attemptRun();
            case BAG -> basicMessage("Choisis un objet.");
            case SWITCH -> action.attackIndex() >= 0 && player != null
                    && action.attackIndex() < player.getTeam().size()
                    ? switchPlayerMon(player.getTeam().get(action.attackIndex()))
                    : switchPlayerMon((AlterMonCreature) null);
        };
    }

    private BattleResolution resolveAttack(int attackIndex) {
        List<Attack> attacks = playerMon.getAttacks();
        if (attackIndex < 0 || attackIndex >= attacks.size()) {
            return basicMessage("Impossible d'utiliser cette attaque.");
        }
        Attack chosen = attacks.get(attackIndex);

        List<BattleStep> narration = new ArrayList<>();

        boolean playerFirst = playerMon.getSpeed() >= enemyMon.getSpeed();
        if (playerFirst) {
            BattleStep playerAttack = buildAttackStep(playerMon, enemyMon, chosen, true);
            narration.add(playerAttack);
            if (didKO(playerAttack)) {
                if (switchToNextEnemy(narration)) {
                    return new BattleResolution(BattlePhase.ACTION_SELECT, BattleOutcome.IN_PROGRESS, narration, false, enemyMon);
                }
                finishBattle(narration, BattleOutcome.VICTORY, null);
                return finalize(narration);
            }
            List<BattleStep> enemySteps = enemyAttack();
            narration.addAll(enemySteps);
            if (handlePlayerKo(narration, enemySteps)) {
                if (outcome == BattleOutcome.DEFEAT) return finalize(narration);
                return new BattleResolution(BattlePhase.ACTION_SELECT, outcome, narration, true, null);
            }
        } else {
            List<BattleStep> enemySteps = enemyAttack();
            narration.addAll(enemySteps);
            if (handlePlayerKo(narration, enemySteps)) {
                if (outcome == BattleOutcome.DEFEAT) return finalize(narration);
                return new BattleResolution(BattlePhase.ACTION_SELECT, outcome, narration, true, null);
            }
            BattleStep playerAttack = buildAttackStep(playerMon, enemyMon, chosen, true);
            narration.add(playerAttack);
            if (didKO(playerAttack)) {
                if (switchToNextEnemy(narration)) {
                    return new BattleResolution(BattlePhase.ACTION_SELECT, BattleOutcome.IN_PROGRESS, narration, false, enemyMon);
                }
                finishBattle(narration, BattleOutcome.VICTORY, null);
                return finalize(narration);
            }
        }

        phase = BattlePhase.ACTION_SELECT;
        return finalize(narration);
    }

    private List<BattleStep> enemyAttack() {
        List<BattleStep> narration = new ArrayList<>();
        List<Attack> attacks = enemyMon.getAttacks();
        if (attacks.isEmpty()) {
            narration.add(BattleStep.message(enemyMon.getName() + " n'a plus aucune attaque !"));
            return narration;
        }
        // Prefer effective, reliable moves. Ties vary so repeated encounters stay lively.
        double bestScore = attacks.stream().mapToDouble(this::moveScore).max().orElse(0);
        List<Attack> best = attacks.stream().filter(a -> moveScore(a) >= bestScore - 0.001).toList();
        Attack attack = best.get(rng.nextInt(best.size()));
        narration.add(buildAttackStep(enemyMon, playerMon, attack, false));
        return narration;
    }

    private BattleStep buildAttackStep(AlterMonCreature attacker, AlterMonCreature target, Attack attack, boolean fromPlayer) {
        double factor = fromPlayer && focused ? 1.5 : !fromPlayer && guarding ? 0.5 : 1.0;
        AttackResult res = attacker.attackDetailed(target, attack, rng, factor);
        if (fromPlayer) focused = false;
        else guarding = false;
        pendingResults.add(res);
        return BattleStep.attack(fromPlayer, res);
    }

    private double moveScore(Attack move) {
        return move.getPower() * (move.getAccuracy() / 100.0)
                * TypeChart.multiplier(move.getType(), playerMon.getType());
    }

    private BattleResolution resolveGuard() {
        guarding = true;
        focused = true;
        List<BattleStep> steps = new ArrayList<>();
        steps.add(BattleStep.message(playerMon.getName()
                + " se met en garde ! Prochain coup reçu ÷2, prochaine attaque ×1,5."));
        List<BattleStep> reply = enemyAttack();
        steps.addAll(reply);
        handlePlayerKo(steps, reply);
        return finalize(steps);
    }

    /** Allows a headless client to advance turns without an animation renderer. */
    private void settlePreviousResults() {
        pendingResults.forEach(AttackResult::apply);
        pendingResults.clear();
    }

    private BattleResolution attemptRun() {
        List<BattleStep> narration = new ArrayList<>();
        if (trainerBattle) {
            return basicMessage("Impossible de fuir un combat de dresseur !");
        }
        boolean success = fleeSuccess();
        if (success) {
            finishBattle(narration, BattleOutcome.ESCAPED, "Tu prends la fuite !");
            return finalize(narration);
        }
        narration.add(BattleStep.message("Impossible de fuir !"));
        List<BattleStep> enemySteps = enemyAttack();
        narration.addAll(enemySteps);
        if (handlePlayerKo(narration, enemySteps)) {
            if (outcome == BattleOutcome.DEFEAT) return finalize(narration);
            return new BattleResolution(BattlePhase.ACTION_SELECT, outcome, narration, true, null);
        }
        phase = BattlePhase.ACTION_SELECT;
        return finalize(narration);
    }

    private boolean fleeSuccess() {
        int ps = Math.max(1, playerMon.getSpeed());
        int es = Math.max(1, enemyMon.getSpeed());
        double base = ps >= es ? 0.9 : 0.5;
        return rng.nextDouble() < base;
    }

    private BattleResolution basicMessage(String text) {
        List<BattleStep> narration = List.of(BattleStep.message(text));
        phase = BattlePhase.ACTION_SELECT;
        return finalize(narration);
    }

    private boolean didKO(BattleStep step) {
        if (step == null || step.type() != BattleStepType.ATTACK) return false;
        AttackResult res = step.result();
        return res != null && res.wouldKO();
    }

    private boolean didKO(List<BattleStep> steps) {
        AttackResult res = lastAttackResult(steps);
        return res != null && res.wouldKO();
    }

    private AttackResult lastAttackResult(List<BattleStep> steps) {
        if (steps == null) return null;
        for (int i = steps.size() - 1; i >= 0; i--) {
            BattleStep step = steps.get(i);
            if (step.type() == BattleStepType.ATTACK && step.result() != null) {
                return step.result();
            }
        }
        return null;
    }

    private boolean handlePlayerKo(List<BattleStep> narration, List<BattleStep> enemySteps) {
        if (!didKO(enemySteps)) return false;
        guarding = false;
        focused = false;
        if (playerHasAnotherMon()) {
            freeSwitchAvailable = true;
            narration.add(BattleStep.message(playerMon.getName() + " est KO ! Choisis un autre Altermon."));
            phase = BattlePhase.ACTION_SELECT;
            outcome = BattleOutcome.IN_PROGRESS;
            return true;
        }
        finishBattle(narration, BattleOutcome.DEFEAT, playerMon.getName() + " est KO…");
        return true;
    }

    private boolean playerHasAnotherMon() {
        if (player == null || player.getTeam() == null) return false;
        return player.getTeam().stream().anyMatch(m -> m != null && m != playerMon && !m.isKO());
    }

    private boolean switchToNextEnemy(List<BattleStep> narration) {
        defeatedExperience += experienceFor(enemyMon);
        narration.add(BattleStep.message(enemyMon.getName() + " est KO !"));
        AlterMonCreature next = firstAliveAfterCurrent();
        if (next == null) return false;
        enemyMon = next;
        narration.add(BattleStep.message("L'adversaire envoie " + enemyMon.getName() + " !"));
        return true;
    }

    private AlterMonCreature firstAlive(List<AlterMonCreature> list) {
        if (list == null || list.isEmpty()) return null;
        for (AlterMonCreature m : list) {
            if (m != null && !m.isKO()) return m;
        }
        return list.get(0);
    }

    private AlterMonCreature firstAliveAfterCurrent() {
        if (enemyTeam == null || enemyTeam.isEmpty()) return null;
        boolean pastCurrent = false;
        for (AlterMonCreature m : enemyTeam) {
            if (m == null) continue;
            if (!pastCurrent) {
                if (m == enemyMon) pastCurrent = true;
                continue;
            }
            if (!m.isKO()) return m;
        }
        return null;
    }

    private void finishBattle(List<BattleStep> narration, BattleOutcome finalOutcome, String extraMessage) {
        if (extraMessage != null && !extraMessage.isBlank()) {
            narration.add(BattleStep.message(extraMessage));
        }
        if (finalOutcome == BattleOutcome.VICTORY) {
            int xp = calculateExperienceReward();
            if (xp > 0) {
                int previousMaxHp = playerMon.getMaxHp();
                ExperienceGain gain = playerMon.addExperience(xp);
                if (gain.appliedXp() > 0) {
                    narration.add(BattleStep.message(playerMon.getName() + " gagne " + gain.appliedXp() + " XP !"));
                }
                if (gain.levelsGained() > 0) {
                    narration.add(BattleStep.message(playerMon.getName() + " monte au niveau " + playerMon.getLevel() + " !"));
                    int hpGain = Math.max(0, playerMon.getMaxHp() - previousMaxHp);
                    if (hpGain > 0) {
                        narration.add(BattleStep.message("PV max +" + hpGain + " !"));
                    }
                }
            }
        }
        outcome = finalOutcome;
        phase = switch (finalOutcome) {
            case VICTORY -> BattlePhase.VICTORY;
            case DEFEAT -> BattlePhase.DEFEAT;
            case ESCAPED -> BattlePhase.ESCAPED;
            default -> phase;
        };
    }

    private int calculateExperienceReward() {
        return defeatedExperience > 0 ? defeatedExperience : experienceFor(enemyMon);
    }

    private int experienceFor(AlterMonCreature defeated) {
        int enemyLevel = Math.max(1, defeated.getLevel());
        double exponent = 1.6; // croissance exponentielle en fonction du niveau ennemi
        int scaled = (int) Math.round(6 * Math.pow(enemyLevel, exponent));
        return Math.max(5, scaled);
    }

    /** Ajoute l'Altermon capturé à l'équipe ou au stockage, et log un message narration si fourni. */
    private void addCaptureToPlayer(List<BattleStep> narration) {
        if (player == null) return;
        if (player.getTeam() == null) return;
        if (player.getTeam().contains(enemyMon)) return;
        if (player.getTeam().size() >= 6) {
            systems.StorageSystem.store(enemyMon);
            String msg = enemyMon.getName() + " est envoyé au stockage (équipe pleine).";
            System.out.println(msg);
            if (narration != null) narration.add(BattleStep.message(msg));
            return;
        }
        // On garde l'état actuel de l'ennemi (PV restants, niveau, etc.)
        player.addAlterMon(enemyMon);
    }

    private BattleResolution finalize(List<BattleStep> narration) {
        BattleOutcome current = outcome;
        BattlePhase targetPhase = phase;
        return new BattleResolution(targetPhase, current, narration, freeSwitchAvailable, null);
    }

    /** Item logic invoked directly by the UI when a bag item is chosen. */
    public BattleResolution useItem(Item item) {
        settlePreviousResults();
        if (item == null || outcome != BattleOutcome.IN_PROGRESS) {
            return basicMessage("Aucun objet utilisable.");
        }
        if (freeSwitchAvailable) {
            return basicMessage("Choisis d'abord un autre Altermon !");
        }
        if (item instanceof CaptureDevice && trainerBattle) {
            return basicMessage("Tu ne peux pas capturer l'Altermon d'un dresseur !");
        }
        if (!(item instanceof Potion) && !(item instanceof CaptureDevice)) {
            return basicMessage("Objet inconnu.");
        }
        if (item instanceof Potion && playerMon.getCurrentHp() == playerMon.getMaxHp()) {
            return basicMessage("Les PV sont déjà au maximum : objet conservé.");
        }
        if (!item.consumeOne()) return basicMessage("Cet objet est épuisé.");
        List<BattleStep> narration = new ArrayList<>();

        if (item instanceof Potion potion) {
            int before = playerMon.getCurrentHp();
            potion.use(playerMon);
            int healed = Math.max(0, playerMon.getCurrentHp() - before);
            narration.add(BattleStep.message(playerMon.getName() + " récupère " + healed + " PV !"));
        } else if (item instanceof CaptureDevice device) {
            if (trainerBattle) {
                return basicMessage("Tu ne peux pas capturer l'Altermon d'un dresseur !");
            }
            narration.add(BattleStep.message("Tu lances " + device.getName() + " !"));
            boolean success = attemptCapture(device);
            if (success) {
                addCaptureToPlayer(narration);
                finishBattle(narration, BattleOutcome.VICTORY, enemyMon.getName() + " est capturé !");
                return finalize(narration);
            } else {
                narration.add(BattleStep.message(enemyMon.getName() + " s'échappe…"));
            }
        } else {
            return basicMessage("Objet inconnu.");
        }

        // L'utilisation d'objet consomme le tour → l'ennemi attaque si toujours debout
        List<BattleStep> enemySteps = enemyAttack();
        narration.addAll(enemySteps);
        if (handlePlayerKo(narration, enemySteps)) {
            if (outcome == BattleOutcome.DEFEAT) return finalize(narration);
            return new BattleResolution(BattlePhase.ACTION_SELECT, outcome, narration, true, null);
        }
        phase = BattlePhase.ACTION_SELECT;
        return finalize(narration);
    }

    public BattleResolution switchPlayerMon(AlterMonCreature newMon) {
        settlePreviousResults();
        if (outcome != BattleOutcome.IN_PROGRESS) {
            return new BattleResolution(phase, outcome, List.of());
        }
        if (player == null || player.getTeam() == null) {
            return basicMessage("Pas d'équipe disponible.");
        }
        AlterMonCreature target = newMon;
        if (target == null) {
            target = player.getTeam().stream()
                    .filter(m -> m != null && m != playerMon && !m.isKO())
                    .findFirst().orElse(null);
        }
        if (!player.getTeam().contains(target)) {
            return basicMessage("Cet Altermon ne fait pas partie de ton équipe.");
        }
        if (target == null) {
            return basicMessage("Aucun Altermon valide pour le switch.");
        }
        if (target == playerMon) {
            return basicMessage(target.getName() + " est déjà en combat.");
        }
        if (target.isKO()) {
            return basicMessage(target.getName() + " est KO.");
        }

        playerMon = target;
        guarding = false;
        focused = false;
        List<BattleStep> narration = new ArrayList<>();
        narration.add(BattleStep.message("Tu envoies " + target.getName() + " !"));

        if (freeSwitchAvailable) {
            freeSwitchAvailable = false;
            phase = BattlePhase.ACTION_SELECT;
            return finalize(narration);
        }

        List<BattleStep> enemySteps = enemyAttack();
        narration.addAll(enemySteps);
        if (handlePlayerKo(narration, enemySteps)) {
            if (outcome == BattleOutcome.DEFEAT) return finalize(narration);
            return new BattleResolution(BattlePhase.ACTION_SELECT, outcome, narration, true, null);
        }
        phase = BattlePhase.ACTION_SELECT;
        return finalize(narration);
    }

    private boolean attemptCapture(CaptureDevice device) {
        double rate = device.getCatchRate();
        double hpRatio = Math.max(0.05, enemyMon.getCurrentHp() / (double) enemyMon.getMaxHp());
        double bonus = Math.max(0.1, 1.0 - hpRatio);
        double chance = Math.min(0.95, rate * (0.6 + bonus));
        return rng.nextDouble() < chance;
    }

    public AlterMonCreature getEnemyMon() {
        return enemyMon;
    }

    public AlterMonCreature getPlayerMon() { return playerMon; }
    public boolean isFocused() { return focused; }
    public boolean isGuarding() { return guarding; }
}
