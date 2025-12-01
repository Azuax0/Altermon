package entities.battle;

import entities.AlterMonCreature;

/**
 * Carries the narration + dégâts d'une attaque.
 * Les dégâts ne sont appliqués qu'une fois {@link #apply()} invoqué.
 */
public final class AttackResult {
    private final boolean hit;
    private final int damage;
    private final String message;
    private final AlterMonCreature target;
    private boolean applied = false;

    public AttackResult(boolean hit, int damage, String message, AlterMonCreature target) {
        this.hit = hit;
        this.damage = Math.max(0, damage);
        this.message = message == null ? "" : message;
        this.target = target;
    }

    public boolean isHit() { return hit; }
    public int getDamage() { return damage; }
    public String getMessage() { return message; }
    public AlterMonCreature getTarget() { return target; }

    /** Applique les dégâts au moment voulu (ex: fin d'animation). */
    public void apply() {
        if (applied) return;
        applied = true;
        if (target != null && damage > 0) {
            target.takeDamage(damage);
        }
    }

    /** Indique si la cible tombera KO une fois les dégâts appliqués. */
    public boolean wouldKO() {
        if (target == null) return false;
        return Math.max(0, target.getCurrentHp()) - damage <= 0;
    }

    @Override public String toString() { return message; }
}
