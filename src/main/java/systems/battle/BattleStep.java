package systems.battle;

import entities.battle.AttackResult;

import java.util.Objects;

/**
 * Single event in the narration of a turn.
 * @param type        ATTACK or plain MESSAGE
 * @param message     text to display to the player
 * @param fromPlayer  true if the ATTACK step was initiated by the player mon
 * @param result      AttackResult when ATTACK, null otherwise
 */
public record BattleStep(BattleStepType type, String message, boolean fromPlayer, AttackResult result) {
    public BattleStep {
        Objects.requireNonNull(type, "type");
        message = message == null ? "" : message;
        if (type == BattleStepType.MESSAGE) {
            fromPlayer = false;
            result = null;
        }
    }

    public static BattleStep message(String text) {
        return new BattleStep(BattleStepType.MESSAGE, text, false, null);
    }

    public static BattleStep attack(boolean fromPlayer, AttackResult result) {
        return new BattleStep(BattleStepType.ATTACK,
                result != null ? result.getMessage() : "",
                fromPlayer,
                result);
    }
}
