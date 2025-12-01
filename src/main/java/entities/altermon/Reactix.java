package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

public class Reactix extends AlterMonCreature {
    public Reactix() {
        super("Reactix", Type.FEU, 5, 34);
        for (Attack a : AttackFactory.reactixAttacks()) {
            learnAttack(a);
        }
    }
}
