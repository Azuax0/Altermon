package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

import java.util.List;

public class RatusMaximus extends AlterMonCreature {
    public RatusMaximus() {
        super("Ratus Maximus", Type.NORMAL, 6, 44, 24);
        List<Attack> moves = AttackFactory.ratusMaximusAttacks();
        for (Attack a : moves) {
            learnAttack(a);
        }
    }
}
