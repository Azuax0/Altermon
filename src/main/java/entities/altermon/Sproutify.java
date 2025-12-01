package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

import java.util.List;

public class Sproutify extends AlterMonCreature {
    public Sproutify() {
        super("Sproutify", Type.PLANTE, 8, 54, 18);
        for (Attack a : AttackFactory.plantTechKit()) {
            learnAttack(a);
        }
    }
}
