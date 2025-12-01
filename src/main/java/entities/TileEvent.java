package entities;

/**
 * Placeholder TileEvent pour satisfaire les appels dans entities.Joueur.
 * A remplacer par la vraie gestion d'événements de tuiles (collision, triggers, etc.).
 */
public class TileEvent {

    private String id;

    public TileEvent() {
        this("event");
    }

    public TileEvent(String id) {
        this.id = id;
    }

    /** Appelé par Joueur lorsqu'il marche sur une tuile à événement. */
    public void trigger() {
        // TODO: injecter la logique d'évènement réelle (changement de scène, combat, dialogue, etc.)
        System.out.println("TileEvent '" + id + "' triggered.");
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
}
