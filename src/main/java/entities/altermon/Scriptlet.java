package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

import java.util.List;

public class Scriptlet extends AlterMonCreature {
    public Scriptlet() {
        super("Scriptlet", Type.NORMAL, 6, 42, 18);
        for (Attack a : AttackFactory.normalTechKit()) {
            learnAttack(a);
        }
    }
}
