package systems.battle;

/**
 * Type of narration step produced by the engine. ATTACK steps means one of the
 * monsters performed a move, allowing the UI to play the corresponding
 * animation before the text is displayed.
 */
public enum BattleStepType {
    MESSAGE,
    ATTACK
}
