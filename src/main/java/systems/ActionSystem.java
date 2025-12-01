package systems;

import entities.*;

public class ActionSystem {

    public void executeInteraction(Player player, Actor target){
        if (target instanceof PNJ){
            ((PNJ)target).interact(player);
        }
        else {
            System.out.println("Rien à intéragir ici...");
        }
    }
}
