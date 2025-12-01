package factory;

import entities.AlterMonCreature;
import entities.altermon.Dockeroots;
import entities.altermon.Reactix;
import entities.altermon.WaterFlow;

/**
 * Fabrique les starters prêts à jouer.
 */
public final class StarterFactory {
    private StarterFactory(){}

    public static AlterMonCreature createStarter(String key){
        String k = key == null ? "" : key.trim().toLowerCase();
        return switch (k) {
            case "fire", "reactix"     -> new Reactix();
            case "water", "waterflow"  -> new WaterFlow();
            case "plant", "dockeroots" -> new Dockeroots();
            default -> throw new IllegalArgumentException("Unknown starter: " + key);
        };
    }

    public static AlterMonCreature createReactix(){ return new Reactix(); }
    public static AlterMonCreature createWaterFlow(){ return new WaterFlow(); }
    public static AlterMonCreature createDockeroots(){ return new Dockeroots(); }
}
