package entities;

public abstract class Actor {
    
    //ATTRIBUTES
    protected int x;
    protected int y;
   
    //CONSTRUCTOR
    public Actor(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public Actor() {
        this.x = 0;
        this.y = 0;
    }

    //METHODS
        //GETTER
    public int getX(){
        return this.x;
        }
    public int getY(){
        return this.y;
        }
        //SETTER
    public void setPosition(int x, int y) {
    this.x = x;
    this.y = y;
    }
        //METHODS
    public abstract String interact(Object target);

    public void update(){} // Méthode appelée à chaque "tick" du jeu
    //Cette méthode sera géré par une class Gameloop.



    
}
