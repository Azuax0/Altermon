/*  
package systems;

import entities.*;
import java.util.Scanner;

public class GameTest {

    private static final int MAP_SIZE = 5;

    public static void main(String[] args) {

        // Création du joueur et d’un PNJ
        Player joueur = new Player("Davy");
        joueur.setPosition(2, 2); // milieu de la map

        PNJ profAntoine = new PNJ("Pr Antoine", 2, 3, "Bienvenue dans le monde d’Altermon !");
        ActionSystem actionSystem = new ActionSystem();

        Scanner scanner = new Scanner(System.in);
        System.out.println("Contrôles : Z = haut | S = bas | Q = gauche | D = droite | E = interagir | X = quitter\n");

        boolean running = true;
        while (running) {
            afficherCarte(joueur, profAntoine);

            System.out.print("> ");
            String input = scanner.nextLine().trim().toUpperCase();

            switch (input) {
                case "Z":
                    joueur.move(Direction.UP);
                    break;
                case "S":
                    joueur.move(Direction.DOWN);
                    break;
                case "Q":
                    joueur.move(Direction.LEFT);
                    break;
                case "D":
                    joueur.move(Direction.RIGHT);
                    break;
                case "E":
                    // Si le joueur est à côté du PNJ
                    if (sontAdjacents(joueur, profAntoine)) {
                        actionSystem.executeInteraction(joueur, profAntoine);
                    } else {
                        System.out.println("Personne à qui parler ici...");
                    }
                    break;
                case "X":
                    running = false;
                    break;
                default:
                    System.out.println("Commande inconnue !");
            }

            // Garde le joueur dans la carte (bornes)
            clampPosition(joueur);
        }

        scanner.close();
        System.out.println("Fin du test.");
    }

    // --- Méthodes utilitaires ---

    private static void afficherCarte(Player joueur, PNJ pnj) {
        System.out.println("\n=== CARTE ===");
        for (int y = 0; y < MAP_SIZE; y++) {
            for (int x = 0; x < MAP_SIZE; x++) {
                if (joueur.getX() == x && joueur.getY() == y)
                    System.out.print(" P ");
                else if (pnj.getX() == x && pnj.getY() == y)
                    System.out.print(" N ");
                else
                    System.out.print(" . ");
            }
            System.out.println();
        }
        System.out.println("==============\n");
    }

    private static boolean sontAdjacents(Actor a1, Actor a2) {
        return Math.abs(a1.getX() - a2.getX()) + Math.abs(a1.getY() - a2.getY()) == 1;
    }

    private static void clampPosition(Player p) {
        int x = p.getX();
        int y = p.getY();
        if (x < 0) x = 0;
        if (y < 0) y = 0;
        if (x >= MAP_SIZE) x = MAP_SIZE - 1;
        if (y >= MAP_SIZE) y = MAP_SIZE - 1;
        p.setPosition(x, y);
    }
}
*/