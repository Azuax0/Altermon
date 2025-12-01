package items;

public class Cafe extends Potion {

    public Cafe() {
        super(
            "cafe",                 // ID pour la sauvegarde
            "Café",                 // Nom affiché
            "Un bon café qui restaure l'énergie de ton Altermon.",
            25                      // healAmount
        );
        setQuantity(2);
    }
}
