package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

import java.util.List;

public class Sveltorch extends AlterMonCreature {
    public Sveltorch() {
        super("Sveltorch", Type.FEU, 8, 46, 22);
        for (Attack a : AttackFactory.fireTechKit()) {
            learnAttack(a);
        }
    }
}
