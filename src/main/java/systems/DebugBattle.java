package systems;

import attacks.Attack;
import entities.AlterMonCreature;
import entities.Type;
import entities.battle.AttackResult;
import factory.StarterFactory;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * DebugBattle
 * - Lance une scène JavaFX de combat (BattleScene) avec sprites et menu 4 cases.
 * - Conserve le smoke test textuel (runSmokeTest) utilisable en CI/console.
 *
 * Choix du starter via propriété système optionnelle :
 *   mvn clean javafx:run -Dstarter=fire     (ou: water, plant)
 */
public final class DebugBattle extends Application {

    // --- Lancement JavaFX ---
    @Override
    public void start(Stage stage) {
        // 1) Récupère un starter depuis la StarterFactory (par défaut "fire", surchargeable avec -Dstarter=xxx)
        String starterKey = System.getProperty("starter", "fire").trim().toLowerCase();
        AlterMonCreature starter = safeCreateStarter(starterKey);

        // 2) Pick ennemi selon le type du starter (même logique que le smoke test)
        AlterMonCreature enemy = pickEnemyFor(starter);

        // 3) Log console rapide (smoke test textuel) — non bloquant pour l’UI
        runSmokeTest(starter);

        // 4) Installe la scène UI (sprites dos/face + menu 4 cases + anim de translation)
        stage.setTitle("Altermon – Debug Battle UI");
        stage.setResizable(false);
        stage.setScene(new BattleScene(starter, enemy));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

    // =====================================================================================
    // =========================  Smoke test textuel existant  =============================
    // =====================================================================================

    /**
     * Exécute un mini combat texte (3 tours max) pour valider accuracy/dégâts/messages.
     * Affiche aussi le résultat dans la console. Renvoie le log.
     */
    public static String runSmokeTest(AlterMonCreature starter) {
        if (starter == null) return "No starter.";

        AlterMonCreature enemy = pickEnemyFor(starter);
        StringBuilder log = new StringBuilder();
        log.append("=== Smoke Test AlterMon ===\n");
        log.append("Starter: ").append(starter.getName()).append(" [").append(starter.getType()).append("]\n");
        log.append("Enemy: ").append(enemy.getName()).append(" [").append(enemy.getType()).append("]\n\n");

        for (int turn = 1; turn <= 3; turn++) {
            if (starter.isKO() || enemy.isKO()) break;

            if (!starter.getAttacks().isEmpty()) {
                Attack atk = starter.getAttacks().get(0);
                AttackResult res = starter.attackDetailed(enemy, atk);
                res.apply();
                log.append("Tour ").append(turn).append(" — ").append(res.getMessage())
                   .append(" ").append(enemy.getName()).append(" HP=")
                   .append(enemy.getCurrentHp()).append("/").append(enemy.getMaxHp())
                   .append("\n");
            }

            if (enemy.isKO()) {
                log.append("\n").append(enemy.getName()).append(" est KO. ")
                   .append(starter.getName()).append(" gagne le test !\n");
                break;
            }

            if (!enemy.getAttacks().isEmpty()) {
                Attack atk2 = enemy.getAttacks().get(0);
                AttackResult res2 = enemy.attackDetailed(starter, atk2);
                res2.apply();
                log.append("Riposte — ").append(res2.getMessage())
                   .append(" ").append(starter.getName()).append(" HP=")
                   .append(starter.getCurrentHp()).append("/").append(starter.getMaxHp())
                   .append("\n");
            }

            if (starter.isKO()) {
                log.append("\n").append(starter.getName()).append(" est KO. ")
                   .append(enemy.getName()).append(" gagne le test.\n");
                break;
            }
        }

        String out = log.toString();
        System.out.println(out);
        return out;
    }

    /**
     * Choisit un ennemi “désavantage/avantage” simple selon le type du starter.
     */
    private static AlterMonCreature pickEnemyFor(AlterMonCreature starter) {
        Type t = starter.getType();
        if (t == Type.FEU)    return StarterFactory.createStarter("plant");
        if (t == Type.EAU)    return StarterFactory.createStarter("fire");
        if (t == Type.PLANTE) return StarterFactory.createStarter("water");
        return StarterFactory.createStarter("fire");
    }

    /**
     * Crée un starter en gérant les clés attendues par StarterFactory.
     * Tolère des alias courants (fire/water/plant).
     */
    private static AlterMonCreature safeCreateStarter(String key) {
        // normalise quelques alias
        switch (key) {
            case "fire":
            case "feu":
                return StarterFactory.createStarter("fire");
            case "water":
            case "eau":
                return StarterFactory.createStarter("water");
            case "plant":
            case "plante":
                return StarterFactory.createStarter("plant");
            default:
                // défaut "fire" pour éviter NullPointer si mauvaise clé
                return StarterFactory.createStarter("fire");
        }
    }
}
