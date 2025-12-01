package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

import java.util.List;

public class Kubesplash extends AlterMonCreature {
    public Kubesplash() {
        super("Kubesplash", Type.EAU, 6, 48, 18);
        for (Attack a : AttackFactory.waterTechKit()) {
            learnAttack(a);
        }
    }
}
