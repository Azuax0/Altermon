package systems;

import entities.Player;
import items.Item;
import java.util.LinkedHashSet;
import java.util.Set;

/** Saveable adventure state. Rewards and victories are deliberately idempotent. */
public final class AdventureProgress {
    private boolean echoesStarted;
    private Set<String> defeated = new LinkedHashSet<>();
    private Set<String> seen = new LinkedHashSet<>();
    private Set<String> caught = new LinkedHashSet<>();

    private void init() {
        if (defeated == null) defeated = new LinkedHashSet<>();
        if (seen == null) seen = new LinkedHashSet<>();
        if (caught == null) caught = new LinkedHashSet<>();
    }
    public void beginEchoes() { echoesStarted = true; }
    public boolean hasDefeated(String name) { init(); return defeated.contains(name); }
    public void rememberDefeated(String name) { init(); if (name != null) defeated.add(name); }
    public void observe(String name) { init(); if (name != null) seen.add(name); }
    public boolean hasSeen(String name) { init(); return seen.contains(name); }
    public boolean hasCaught(String name) { init(); return caught.contains(name); }
    public void updateCollection(Player player) {
        init();
        java.util.stream.Stream.concat(player.getTeam().stream(), StorageSystem.getStored().stream())
            .filter(java.util.Objects::nonNull).forEach(mon -> {
                seen.add(mon.getName()); caught.add(mon.getName());
            });
    }
    public int chapter() {
        if (hasDefeated("Archiviste Nox")) return 4;
        if (hasDefeated("Elio")) return 3;
        if (hasDefeated("Mira")) return 2;
        return echoesStarted ? 1 : 0;
    }
    public static boolean isEchoTrainer(String name) {
        return "Mira".equals(name) || "Elio".equals(name) || "Archiviste Nox".equals(name);
    }
    public boolean canChallenge(String name) {
        if (hasDefeated(name)) return false;
        return switch (name) {
            case "Mira" -> chapter() >= 1;
            case "Elio" -> hasDefeated("Mira");
            case "Archiviste Nox" -> hasDefeated("Elio");
            default -> true;
        };
    }
    public String objective() {
        return switch (chapter()) {
            case 0 -> "Rencontre la Cartographe Lise à Rheine.";
            case 1 -> "Rejoins Port Boucle et relève le défi de Mira.";
            case 2 -> "Retrouve Elio dans le Bois de la Mémoire.";
            case 3 -> "Rends les Échos à l'Archiviste Nox, à Clairval.";
            default -> "Les Échos sont réunis ! Complète ton bestiaire.";
        };
    }
    public String victory(Player player, String name) {
        if (hasDefeated(name)) return "";
        if (isEchoTrainer(name) && !canChallenge(name)) return "";
        rememberDefeated(name);
        if (!isEchoTrainer(name)) return "";
        int balls = "Archiviste Nox".equals(name) ? 8 : 3;
        Item reward = new items.GitBall(); reward.setQuantity(balls); player.addItem(reward);
        Item cafe = new items.Cafe(); cafe.setQuantity(2); player.addItem(cafe);
        return switch (name) {
            case "Mira" -> "Écho des Marées retrouvé. Elio t'attend dans le Bois de la Mémoire.\n";
            case "Elio" -> "Écho des Racines retrouvé. L'Archiviste de Clairval détient la dernière pièce.\n";
            default -> "Les trois Échos chantent à nouveau. Nox ouvre ses archives aux habitants !\n";
        } + "+" + balls + " GitBalls et 2 Cafés. Progression sauvegardée.";
    }
}
