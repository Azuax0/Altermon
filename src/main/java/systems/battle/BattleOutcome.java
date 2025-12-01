package systems.battle;

/**
 * High level result of a battle. A battle is considered over as soon as the
 * outcome differs from {@link #IN_PROGRESS}.
 */
public enum BattleOutcome {
    IN_PROGRESS,
    VICTORY,
    DEFEAT,
    ESCAPED
}
