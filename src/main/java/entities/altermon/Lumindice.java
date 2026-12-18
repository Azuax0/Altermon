package entities.altermon;

import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

/** A prism-winged moth drawn to the light of old archives. */
public final class Lumindice extends AlterMonCreature {
    public Lumindice() {
        super("Lumindice", Type.PSY, 5, 31, 26);
        AttackFactory.lumindiceAttacks().forEach(this::learnAttack);
    }
}
