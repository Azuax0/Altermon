package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

public class WaterFlow extends AlterMonCreature {
    public WaterFlow() {
        super("WaterFlow", Type.EAU, 5, 36);
        for (Attack a : AttackFactory.waterFlowAttacks()) {
            learnAttack(a);
        }
    }
}
