package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

import java.util.List;

public class Langmind extends AlterMonCreature {
    public Langmind() {
        super("Langmind", Type.PSY, 8, 46, 24);
        for (Attack a : AttackFactory.psyTechKit()) {
            learnAttack(a);
        }
    }
}
