package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

import java.util.List;

public class Googlor extends AlterMonCreature {
    public Googlor() {
        super("Googlor", Type.LEGENDAIRE, 10, 60, 24);
        for (Attack a : AttackFactory.legendTechKit()) {
            learnAttack(a);
        }
    }
}
