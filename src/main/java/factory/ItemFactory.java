package factory;

import items.*;

public class ItemFactory {

    /**
     * Instancie un Item à partir de son identifiant texte (depuis le JSON)
     */
    public static Item create(String id) {

        if (id == null) return null;

        String key = id.trim().toLowerCase();

        switch (key) {

            case "potion":
                // Potion(String nom, String description, int healAmount)
                return new Potion("potion", "Potion", "Soigne de 20 PV", 20);
            case "superpotion":
            case "super_potion":
                return new Potion("superpotion", "Super Potion", "Soigne de 50 PV", 50);
            case "hyperpotion":
            case "hyper_potion":
                return new Potion("hyperpotion", "Hyper Potion", "Soigne de 120 PV", 120);
            case "capturix":
            case "capturedevice":
            case "capture_device":
                // CaptureDevice(String name, String description, double catchRate)
                return new CaptureDevice("captrix", "Captrix", "Dispositif de capture standard", 0.5);

            case "captrixplus":
            case "capturedeviceplus":
                return new CaptureDevice("captrix", "Captrix", "Dispositif de capture standard", 0.5);

            case "gitball":
                return new GitBall();

            case "cafe":
            case "café":
                return new Cafe();

            default:
                System.err.println("Item inconnu dans ItemFactory : " + id);
                return null;
        }
    }
}
