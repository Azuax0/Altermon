package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

import java.util.List;

public class Nodevolt extends AlterMonCreature {
    public Nodevolt() {
        super("Nodevolt", Type.ELECTRIQUE, 6, 40, 24);
        for (Attack a : AttackFactory.electricTechKit()) {
            learnAttack(a);
        }
    }
}
