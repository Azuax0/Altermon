package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

import java.util.List;

public class Rustspark extends AlterMonCreature {
    public Rustspark() {
        super("Rustspark", Type.ELECTRIQUE, 8, 44, 26);
        for (Attack a : AttackFactory.electricTechKit()) {
            learnAttack(a);
        }
    }
}
