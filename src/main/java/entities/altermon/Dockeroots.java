package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

public class Dockeroots extends AlterMonCreature {
    public Dockeroots() {
        super("Dockeroots", Type.PLANTE, 5, 38);
        for (Attack a : AttackFactory.dockerootsAttacks()) {
            learnAttack(a);
        }
    }
}
