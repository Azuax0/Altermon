package systems;

import entities.*;
import javafx.scene.input.KeyEvent;

public class InputHandler {
    
    //ATTRIBUTES
    protected Player player;
    protected MapManager map;
    //CONSTRUCTOR
    public InputHandler(Player player, MapManager map) {
        this.player = player;
        this.map = map;
    }

    public InputHandler(Player player){
        this.player = player;
        this.map = null;
    }

    //METHODS

       public void onKeyPressed(KeyEvent e){
        switch (e.getCode()){
            case Z:
            case UP:
                player.move(Direction.UP, map);
                break;
            case W:
            case DOWN:
                player.move(Direction.DOWN, map);
                break;
            case Q:
            case LEFT:
                player.move(Direction.LEFT, map);
                break;
            case D:
            case RIGHT:
                player.move(Direction.RIGHT, map);
                break;
            case E:
            case ENTER:
                player.interact(e);
                break;
            default :
                break;
        }
    } 
    public void onKeyReleased(KeyEvent e){};

    public void onKeyTyped(KeyEvent e ){};
}

