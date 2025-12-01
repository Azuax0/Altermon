package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

import java.util.List;

public class Tensorion extends AlterMonCreature {
    public Tensorion() {
        super("Tensorion", Type.PSY, 6, 42, 22);
        for (Attack a : AttackFactory.psyTechKit()) {
            learnAttack(a);
        }
    }
}
