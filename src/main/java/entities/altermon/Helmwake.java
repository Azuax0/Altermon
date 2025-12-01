package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

import java.util.List;

public class Helmwake extends AlterMonCreature {
    public Helmwake() {
        super("Helmwake", Type.EAU, 7, 50, 19);
        for (Attack a : AttackFactory.waterTechKit()) {
            learnAttack(a);
        }
    }
}
