package entities.battle;

import entities.AlterMonCreature;
import entities.Type;
import attacks.Attack;

/**
 * Carries the narration + dégâts d'une attaque.
 * Les dégâts ne sont appliqués qu'une fois {@link #apply()} invoqué.
 */
public final class AttackResult {
    private final boolean hit;
    private final int damage;
    private final String message;
    private final AlterMonCreature target;
    private final Attack move;
    private final double effectiveness;
    private final int hpBefore;
    private boolean applied = false;

    public AttackResult(boolean hit, int damage, String message, AlterMonCreature target) {
        this(hit, damage, message, target, null, 1.0);
    }

    public AttackResult(boolean hit, int damage, String message, AlterMonCreature target, Attack move, double effectiveness) {
        this.hit = hit;
        this.damage = hit ? Math.max(0, damage) : 0;
        this.message = message == null ? "" : message;
        this.target = target;
        this.move = move;
        this.effectiveness = effectiveness;
        this.hpBefore = target == null ? 0 : target.getCurrentHp();
    }

    public boolean isHit() { return hit; }
    public int getDamage() { return damage; }
    public String getMessage() { return message; }
    public AlterMonCreature getTarget() { return target; }
    public Attack getMove() { return move; }
    public Type getType() { return move == null ? Type.NORMAL : move.getType(); }
    public double getEffectiveness() { return effectiveness; }
    public int getHpBefore() { return hpBefore; }
    public boolean isApplied() { return applied; }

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
        return hit && hpBefore > 0 && hpBefore - damage <= 0;
    }

    @Override public String toString() { return message; }
}
