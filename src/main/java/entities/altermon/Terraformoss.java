package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

import java.util.List;

public class Terraformoss extends AlterMonCreature {
    public Terraformoss() {
        super("Terraformoss", Type.PLANTE, 6, 50, 16);
        for (Attack a : AttackFactory.plantTechKit()) {
            learnAttack(a);
        }
    }
}
