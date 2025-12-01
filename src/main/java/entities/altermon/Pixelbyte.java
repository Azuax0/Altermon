package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

import java.util.List;

public class Pixelbyte extends AlterMonCreature {
    public Pixelbyte() {
        super("Pixelbyte", Type.NORMAL, 8, 46, 20);
        for (Attack a : AttackFactory.normalTechKit()) {
            learnAttack(a);
        }
    }
}
