package items;

import entities.*;

public class Potion extends Item {
    
    //ATTRIBUTES
    protected int healAmount;

    
    //CONSTRUCTOR
    public Potion(String id,String nom, String description, int healAmount) {
        super(id, nom, description);
        this.healAmount = healAmount;
    }


    //METHODS

        //GETTER
        public int getHealAmount(){
            return this.healAmount;
        }

        //SETTER
        public void setHealAmount(int healAmount){
            this.healAmount = healAmount;
        }

        //METHODS
        @Override
        public void use(AlterMonCreature target) {
            if (target == null) return;
            int before = target.getCurrentHp();
            target.heal(healAmount);
            System.out.println("Tu utilises " + name + " et regagnes " + (target.getCurrentHp() - before) + " PV !");
        }
}
