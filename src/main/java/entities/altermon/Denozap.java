package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

import java.util.List;

public class Denozap extends AlterMonCreature {
    public Denozap() {
        super("DenoZap", Type.ELECTRIQUE, 7, 42, 25);
        for (Attack a : AttackFactory.electricTechKit()) {
            learnAttack(a);
        }
    }
}
