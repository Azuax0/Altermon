package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

import java.util.List;

public class Angularis extends AlterMonCreature {
    public Angularis() {
        super("Angularis", Type.FEU, 6, 42, 18);
        List<Attack> moves = AttackFactory.fireTechKit();
        for (Attack a : moves) {
            learnAttack(a);
        }
    }
}
