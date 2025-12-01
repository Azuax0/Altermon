package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

import java.util.List;

public class Leafletor extends AlterMonCreature {
    public Leafletor() {
        super("Leafletor", Type.PLANTE, 7, 52, 17);
        for (Attack a : AttackFactory.plantTechKit()) {
            learnAttack(a);
        }
    }
}
