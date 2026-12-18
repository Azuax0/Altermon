package systems.battle;

import java.util.Objects;

/**
 * Represents the intent of the player for the current turn. ATTACK actions
 * carry an attack index, other actions ignore it.
 */
public final class BattleAction {
    private final BattleActionType type;
    private final int attackIndex;

    private BattleAction(BattleActionType type, int attackIndex) {
        this.type = Objects.requireNonNull(type, "type");
        this.attackIndex = attackIndex;
    }

    public static BattleAction attack(int attackIndex) {
        if (attackIndex < 0) throw new IllegalArgumentException("attackIndex must be >= 0");
        return new BattleAction(BattleActionType.ATTACK, attackIndex);
    }

    public static BattleAction run() {
        return new BattleAction(BattleActionType.RUN, -1);
    }

    public static BattleAction guard() {
        return new BattleAction(BattleActionType.GUARD, -1);
    }

    public static BattleAction bag() {
        return new BattleAction(BattleActionType.BAG, -1);
    }

    public static BattleAction switchMon() {
        return new BattleAction(BattleActionType.SWITCH, -1);
    }

    public static BattleAction switchMon(int teamIndex) {
        return new BattleAction(BattleActionType.SWITCH, teamIndex);
    }

    public BattleActionType type() {
        return type;
    }

    public int attackIndex() {
        return attackIndex;
    }
}
