package entities.altermon;

import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

/** A cave salamander whose dorsal plates glow like a furnace. */
public final class Pyrolink extends AlterMonCreature {
    public Pyrolink() {
        super("Pyrolink", Type.FEU, 5, 34, 23);
        AttackFactory.pyrolinkAttacks().forEach(this::learnAttack);
    }
}
