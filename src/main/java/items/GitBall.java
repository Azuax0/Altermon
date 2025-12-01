package items;

public class GitBall extends CaptureDevice {

    public GitBall() {
        super(
            "gitball",                    // ID unique pour la sauvegarde
            "GitBall",                    // Nom affiché
            "Une balle de capture inspirée du workflow Git.",
            0.35                          // catchRate
        );
        this.quantity = 2;  // Optionnel : déjà géré par Item si tu veux
    }
}

