package entities.altermon;

import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

/** A small tide crab carrying a crescent-shaped shell. */
public final class Coralune extends AlterMonCreature {
    public Coralune() {
        super("Coralune", Type.EAU, 5, 42, 14);
        AttackFactory.coraluneAttacks().forEach(this::learnAttack);
    }
}
