package entities.altermon;

import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

/** A nimble jerboa storing electricity in a coiled tail. */
public final class Voltige extends AlterMonCreature {
    public Voltige() {
        super("Voltige", Type.ELECTRIQUE, 5, 30, 31);
        AttackFactory.voltigeAttacks().forEach(this::learnAttack);
    }
}
