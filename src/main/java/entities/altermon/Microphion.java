package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

import java.util.List;

public class Microphion extends AlterMonCreature {
    public Microphion() {
        super("Microphion", Type.LEGENDAIRE, 10, 64, 22);
        for (Attack a : AttackFactory.legendTechKit()) {
            learnAttack(a);
        }
    }
}
