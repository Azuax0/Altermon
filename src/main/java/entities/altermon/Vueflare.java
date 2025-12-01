package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

import java.util.List;

public class Vueflare extends AlterMonCreature {
    public Vueflare() {
        super("Vueflare", Type.FEU, 7, 44, 20);
        for (Attack a : AttackFactory.fireTechKit()) {
            learnAttack(a);
        }
    }
}
