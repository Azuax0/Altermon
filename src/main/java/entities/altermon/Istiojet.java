package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

import java.util.List;

public class Istiojet extends AlterMonCreature {
    public Istiojet() {
        super("Istiojet", Type.EAU, 8, 52, 21);
        for (Attack a : AttackFactory.waterTechKit()) {
            learnAttack(a);
        }
    }
}
