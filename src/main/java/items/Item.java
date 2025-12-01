package items;

import entities.*;

public abstract class Item {
    
    //ATTRIBUTES
    protected String name;
    protected String description;
    protected String id;
    protected int quantity;

    //CONSTRUCTOR
    public Item(String id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.quantity = 0;
    }


    //METHODS

        //GETTER
    public String getName() {
        return this.name;
    }

    public String getDescription() {
        return this.description;
    }

    public int getQuantity(){
        return this.quantity;
    }
    public String getId(){
        return id;
    }

    public void setQuantity(int qty) {
        this.quantity = Math.max(0, qty);
    }

    public void addQuantity(int delta) {
        this.quantity = Math.max(0, this.quantity + delta);
    }

    /** Consumes one unit if available. @return true if consumed. */
    public boolean consumeOne() {
        if (quantity <= 0) return false;
        quantity -= 1;
        return true;
    }
  
        //METHODS

    // méthode abstraite : chaque objet a son effet spécifique
    public abstract void use(AlterMonCreature target);

    public boolean isDisplay(){
        if(quantity == 0){
            return false;            
        }
        else {
            return true;
        }
    }
}
