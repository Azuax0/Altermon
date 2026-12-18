package entities.altermon;

import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

/** A moss-antlered guardian of the memory woods. */
public final class Sylvram extends AlterMonCreature {
    public Sylvram() {
        super("Sylvram", Type.PLANTE, 5, 39, 18);
        AttackFactory.sylvramAttacks().forEach(this::learnAttack);
    }
}
