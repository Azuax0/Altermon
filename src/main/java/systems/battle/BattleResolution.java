package systems.battle;

import systems.BattlePhase;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Result of resolving a player action (or engine tick). Contains the ordered
 * narration steps along with the phase/outcome information for clients to
 * decide what to do next.
 */
public final class BattleResolution {
    private final BattlePhase nextPhase;
    private final BattleOutcome outcome;
    private final List<BattleStep> steps;
    private final boolean forcePlayerSwitch;
    private final entities.AlterMonCreature newEnemyMon;

    public BattleResolution(BattlePhase nextPhase, BattleOutcome outcome, List<BattleStep> steps) {
        this(nextPhase, outcome, steps, false, null);
    }

    public BattleResolution(BattlePhase nextPhase, BattleOutcome outcome, List<BattleStep> steps, boolean forcePlayerSwitch, entities.AlterMonCreature newEnemyMon) {
        this.nextPhase = nextPhase == null ? BattlePhase.MESSAGE : nextPhase;
        this.outcome = outcome == null ? BattleOutcome.IN_PROGRESS : outcome;
        if (steps == null) {
            this.steps = List.of();
        } else {
            this.steps = Collections.unmodifiableList(new ArrayList<>(steps));
        }
        this.forcePlayerSwitch = forcePlayerSwitch;
        this.newEnemyMon = newEnemyMon;
    }

    public BattlePhase nextPhase() {
        return nextPhase;
    }

    public BattleOutcome outcome() {
        return outcome;
    }

    public List<BattleStep> steps() {
        return steps;
    }

    public boolean isFinished() {
        return outcome != BattleOutcome.IN_PROGRESS;
    }

    public boolean forcePlayerSwitch() {
        return forcePlayerSwitch;
    }

    public entities.AlterMonCreature newEnemyMon() {
        return newEnemyMon;
    }
}
