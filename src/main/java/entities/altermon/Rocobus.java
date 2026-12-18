package entities.altermon;

import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

/** A patient armadillo whose slate armour shelters luminous fossils. */
public final class Rocobus extends AlterMonCreature {
    public Rocobus() {
        super("Rocobus", Type.NORMAL, 5, 48, 11);
        AttackFactory.rocobusAttacks().forEach(this::learnAttack);
    }
}
