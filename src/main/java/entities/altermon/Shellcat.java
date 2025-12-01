package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

import java.util.List;

public class Shellcat extends AlterMonCreature {
    public Shellcat() {
        super("Shellcat", Type.NORMAL, 7, 44, 19);
        for (Attack a : AttackFactory.normalTechKit()) {
            learnAttack(a);
        }
    }
}
