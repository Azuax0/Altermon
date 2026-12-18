package entities.altermon;

import entities.Type;

import java.util.List;
import java.util.Optional;

/** Shared journal content and resource names for the Echoes expansion. */
public final class SpeciesCatalog {
    public record Entry(String name, Type type, String habitat, String description) { }

    private static final List<Entry> ENTRIES = List.of(
            new Entry("Sylvram", Type.PLANTE, "Bois-Mémoire · Route du Git",
                    "Les bourgeons de ses bois gardent la mémoire des sentiers. "
                            + "Il guide les voyageurs égarés vers une clairière sûre."),
            new Entry("Coralune", Type.EAU, "Port-Boucle · bassins côtiers",
                    "Sa coquille en croissant résonne au rythme des marées. "
                            + "Les marins l'écoutent pour retrouver le chemin du port."),
            new Entry("Pyrolink", Type.FEU, "Grotte d'Épitown · Bois-Mémoire",
                    "Ses plaques dorsales emmagasinent la chaleur des pierres. "
                            + "Il réchauffe les racines endormies sans jamais les brûler."),
            new Entry("Lumindice", Type.PSY, "Clairval · lisière du Bois-Mémoire",
                    "Ses ailes décomposent la lumière en souvenirs colorés. "
                            + "Il se pose sur les livres dont une page a été oubliée."),
            new Entry("Voltige", Type.ELECTRIQUE, "Port-Boucle · Route du Git",
                    "Sa queue en spirale accumule l'électricité de l'air marin. "
                            + "Ses bonds lumineux annoncent le retour du beau temps."),
            new Entry("Rocobus", Type.NORMAL, "Grotte d'Épitown · Clairval",
                    "Sous ses plaques d'ardoise brillent d'anciens fossiles. "
                            + "Il protège les vestiges en les transportant dans sa carapace.")
    );

    private SpeciesCatalog() { }

    public static List<Entry> entries() { return ENTRIES; }

    public static Optional<Entry> find(String name) {
        if (name == null) return Optional.empty();
        return ENTRIES.stream().filter(entry -> entry.name().equalsIgnoreCase(name)).findFirst();
    }

    /** Some original artwork predates the spelling used by the creature classes. */
    public static String spriteBase(String name) {
        if (name == null) return "";
        return switch (name.replaceAll("[^A-Za-z0-9]", "")) {
            case "Pixelbyte" -> "Pixebyte";
            case "Sveltorch" -> "Svletorch";
            case "Terraformoss" -> "Terraformos";
            case "Istiojet" -> "Itsiojet";
            case "Denozap" -> "DenoZap";
            default -> name.replaceAll("[^A-Za-z0-9]", "");
        };
    }
}
