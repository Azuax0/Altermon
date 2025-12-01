package entities.altermon;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import factory.AttackFactory;

import java.util.List;

public class Pytorchic extends AlterMonCreature {
    public Pytorchic() {
        super("Pytorchic", Type.PSY, 7, 44, 23);
        for (Attack a : AttackFactory.psyTechKit()) {
            learnAttack(a);
        }
    }
}
