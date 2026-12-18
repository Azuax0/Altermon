package factory;

import attacks.Attack;
import entities.Type;

import java.util.ArrayList;
import java.util.List;

public final class AttackFactory {
    private AttackFactory(){}

    public static List<Attack> reactixAttacks(){
        List<Attack> list = new ArrayList<>();
        list.add(new Attack("Ember Code",  Type.FEU,   12, 95));
        list.add(new Attack("Stack Blaze", Type.FEU,   18, 90));
        list.add(new Attack("Render Roar", Type.FEU,   16, 85));
        return list;
    }

    public static List<Attack> waterFlowAttacks(){
        List<Attack> list = new ArrayList<>();
        list.add(new Attack("Flow Hit",       Type.EAU,    12, 95));
        list.add(new Attack("Stream Burst",   Type.EAU,    18, 90));
        list.add(new Attack("Endpoint Crush", Type.EAU,    20, 85));
        return list;
    }

    public static List<Attack> dockerootsAttacks(){
        List<Attack> list = new ArrayList<>();
        list.add(new Attack("Mega Root",   Type.PLANTE, 14, 95));
        list.add(new Attack("System Vine", Type.PLANTE, 16, 90));
        list.add(new Attack("Docker Surge",Type.PLANTE, 20, 85));
        return list;
    }

    public static List<Attack> ratusMaximusAttacks(){
        List<Attack> list = new ArrayList<>();
        list.add(new Attack("Coup de boules",    Type.NORMAL, 12, 85));
        list.add(new Attack("Queue Charge", Type.NORMAL, 16, 95));
        list.add(new Attack("Morsure Sale", Type.NORMAL, 20, 90));
        return list;
    }

    // --- Kits génériques inspirés des technos par type ---
    public static List<Attack> fireTechKit(){
        List<Attack> list = new ArrayList<>();
        list.add(new Attack("Hot Reload", Type.FEU, 16, 95));
        list.add(new Attack("Flame Build", Type.FEU, 20, 90));
        list.add(new Attack("Cache Burn", Type.FEU, 22, 85));
        return list;
    }

    public static List<Attack> waterTechKit(){
        List<Attack> list = new ArrayList<>();
        list.add(new Attack("Container Splash", Type.EAU, 16, 95));
        list.add(new Attack("Kube Surge", Type.EAU, 20, 90));
        list.add(new Attack("Helm Wave", Type.EAU, 22, 85));
        return list;
    }

    public static List<Attack> plantTechKit(){
        List<Attack> list = new ArrayList<>();
        list.add(new Attack("Branch Bash", Type.PLANTE, 16, 95));
        list.add(new Attack("Leaf Merge", Type.PLANTE, 20, 90));
        list.add(new Attack("Root Commit", Type.PLANTE, 22, 85));
        return list;
    }

    public static List<Attack> electricTechKit(){
        List<Attack> list = new ArrayList<>();
        list.add(new Attack("Lambda Bolt", Type.ELECTRIQUE, 18, 95));
        list.add(new Attack("Cloud Shock", Type.ELECTRIQUE, 22, 90));
        list.add(new Attack("Circuit Break", Type.ELECTRIQUE, 24, 85));
        return list;
    }

    public static List<Attack> psyTechKit(){
        List<Attack> list = new ArrayList<>();
        list.add(new Attack("Tensor Blast", Type.PSY, 18, 95));
        list.add(new Attack("Neural Wave", Type.PSY, 22, 90));
        list.add(new Attack("Async Dream", Type.PSY, 24, 85));
        return list;
    }

    public static List<Attack> normalTechKit(){
        List<Attack> list = new ArrayList<>();
        list.add(new Attack("CLI Strike", Type.NORMAL, 14, 90));
        list.add(new Attack("Log Slam", Type.NORMAL, 18, 95));
        list.add(new Attack("Patch Hit", Type.NORMAL, 20, 90));
        return list;
    }

    public static List<Attack> legendTechKit(){
        List<Attack> list = new ArrayList<>();
        list.add(new Attack("GAFAM Pulse", Type.LEGENDAIRE, 26, 95));
        list.add(new Attack("Trillion Burst", Type.LEGENDAIRE, 32, 90));
        list.add(new Attack("Cloud Empire", Type.LEGENDAIRE, 36, 85));
        return list;
    }

    // The Echoes species each have a dependable move, coverage and a risky finisher.
    // Fresh Attack objects keep each creature's move set independent.
    public static List<Attack> sylvramAttacks() {
        return List.of(
                new Attack("Liane vive", Type.PLANTE, 15, 100),
                new Attack("Sabot agile", Type.NORMAL, 14, 100),
                new Attack("Pollen mental", Type.PSY, 19, 90),
                new Attack("Sylve ancienne", Type.PLANTE, 28, 75));
    }

    public static List<Attack> coraluneAttacks() {
        return List.of(
                new Attack("Écume", Type.EAU, 15, 100),
                new Attack("Pince corail", Type.NORMAL, 14, 100),
                new Attack("Arc des marées", Type.ELECTRIQUE, 19, 90),
                new Attack("Grande marée", Type.EAU, 29, 75));
    }

    public static List<Attack> pyrolinkAttacks() {
        return List.of(
                new Attack("Flamme vive", Type.FEU, 16, 100),
                new Attack("Fouet de queue", Type.NORMAL, 14, 100),
                new Attack("Court-circuit", Type.ELECTRIQUE, 19, 90),
                new Attack("Fournaise", Type.FEU, 31, 72));
    }

    public static List<Attack> lumindiceAttacks() {
        return List.of(
                new Attack("Rayon prisme", Type.PSY, 16, 100),
                new Attack("Battement", Type.NORMAL, 14, 100),
                new Attack("Poudre vivante", Type.PLANTE, 19, 90),
                new Attack("Rêve fractal", Type.PSY, 28, 78));
    }

    public static List<Attack> voltigeAttacks() {
        return List.of(
                new Attack("Étincelle", Type.ELECTRIQUE, 16, 100),
                new Attack("Coup de patte", Type.NORMAL, 14, 100),
                new Attack("Sillage d'eau", Type.EAU, 18, 90),
                new Attack("Orage pulsé", Type.ELECTRIQUE, 29, 75));
    }

    public static List<Attack> rocobusAttacks() {
        return List.of(
                new Attack("Heurt solide", Type.NORMAL, 17, 100),
                new Attack("Racine fossile", Type.PLANTE, 18, 92),
                new Attack("Braise minérale", Type.FEU, 18, 92),
                new Attack("Éboulement", Type.NORMAL, 30, 75));
    }
}
