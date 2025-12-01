package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

import java.util.List;

public class Amazor extends AlterMonCreature {
    public Amazor() {
        super("Amazor", Type.LEGENDAIRE, 10, 62, 23);
        for (Attack a : AttackFactory.legendTechKit()) {
            learnAttack(a);
        }
    }
}
