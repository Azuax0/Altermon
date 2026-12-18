package factory;

import com.google.gson.*;
import entities.AlterMonCreature;
import entities.PNJ;
import entities.Type;
import attacks.Attack;
import factory.AttackFactory;
import items.Item;
import javafx.geometry.Rectangle2D;
import systems.*;
import entities.AltermonState;
import factory.StarterFactory;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class PNJFactory {

    private static List<PNJ> loadedPNJs = new ArrayList<>();

    public static List<PNJ> getLoadedPNJs() {
        return loadedPNJs;
    }


    public static List<PNJ> loadAllPNJ() {
        List<PNJ> pnjs = new ArrayList<>();

        // Chargement depuis fichiers JSON individuels (ProfAntoine, Rival, etc.)
        pnjs.add(DialogueLoader.loadPNJ("/dialogues/ProfAntoine.json"));
        pnjs.addAll(loadPNJsFromJson("/dialogues/HomeNPCs.json"));

        // Chargement des PNJ agressif listés dans Opponents.json
        pnjs.addAll(loadPNJsFromJson("/dialogues/Opponents.json"));
        // The arena boss is already defined in Opponents.json.
        pnjs.addAll(loadPNJsFromJson("/dialogues/Rival.json"));

        
        //Chargement des PNJ marchant listés dans Merchants.json
        pnjs.addAll(loadPNJsFromJson("/dialogues/Merchants.json"));
        pnjs.addAll(loadPNJsFromJson("/dialogues/Echoes.json"));
        pnjs.removeIf(Objects::isNull);
        var player = AltermonState.getPlayer();
        if (player != null) {
            for (PNJ p : pnjs) {
                if (player.getAdventure().hasDefeated(p.getName())) p.setAggressive(false);
            }
        }
        
        System.out.println("PNJs chargés : " + pnjs.size());
        for (PNJ p : pnjs) System.out.println(" - " + p.getName());

        loadedPNJs = pnjs;

        return pnjs;
    }

    public static List<PNJ> loadPNJsFromJson(String path) {
        List<PNJ> list = new ArrayList<>();

        try (InputStream in = PNJFactory.class.getResourceAsStream(path)) {
            if (in == null) {
                System.err.println("Fichier PNJ introuvable : " + path);
                return list;
            }

            JsonElement parsed = JsonParser.parseReader(
                    new InputStreamReader(in, StandardCharsets.UTF_8)
            );
            JsonArray arr = new JsonArray();
            if (parsed.isJsonArray()) arr = parsed.getAsJsonArray();
            else arr.add(parsed);

            for (JsonElement elem : arr) {
                JsonObject obj = elem.getAsJsonObject();
                PNJ p = createPNJFromJson(obj);
                if (p != null) list.add(p);
            }

        } catch (Exception e) {
            System.err.println("Erreur chargement PNJ JSON : " + path);
            e.printStackTrace();
        }

        return list;
    }

    private static PNJ createPNJFromJson(JsonObject obj) {

        String name = obj.get("name").getAsString();
        String map = obj.get("map").getAsString();
        int x = obj.get("x").getAsInt();
        int y = obj.get("y").getAsInt();
        int rivalLevelHint = 10;

        // --- SPRITE ---
        String sprite = "/images/pnj/default.png";
        if (obj.has("sprite")) {
            sprite = obj.get("sprite").getAsString();
        }

        // --- DIALOGUES ---
        List<String> dialogues = new ArrayList<>();
        if (obj.has("dialogues")) {
            obj.getAsJsonArray("dialogues").forEach(l -> dialogues.add(l.getAsString()));
        }

        // Création du PNJ avec sprite
        PNJ p = new PNJ(name, x, y, dialogues, map, sprite);

        // --- INVENTAIRE (marchand) ---
        if (obj.has("bag")) {
            List<Item> bag = new ArrayList<>();
            for (JsonElement itemName : obj.getAsJsonArray("bag")) {
                Item it = ItemFactory.create(itemName.getAsString());
                if (it != null) bag.add(it);
            }
            p.setBag(bag);
        }

        // --- ÉQUIPE (dresseur) ---
        if (obj.has("team")) {
            List<AlterMonCreature> team = new ArrayList<>();
            for (JsonElement monEl : obj.getAsJsonArray("team")) {
                JsonObject monObj = monEl.getAsJsonObject();
                AlterMonCreature creature = loadAltermon(monObj);
                team.add(creature);
                if (monObj.has("level")) rivalLevelHint = monObj.get("level").getAsInt();
            }
            p.setTeam(team);
        }
        applyRivalStarterTeam(p, rivalLevelHint);

        // --- PNJ AGRESSIF ---
        if (obj.has("aggressive")) {
            p.setAggressive(obj.get("aggressive").getAsBoolean());
        }

        // --- AGGRO ZONE ---
        if (obj.has("aggroZone")) {
            JsonObject z = obj.getAsJsonObject("aggroZone");
            p.setAggroZone(new Rectangle2D(
                    z.get("x").getAsDouble(),
                    z.get("y").getAsDouble(),
                    z.get("w").getAsDouble(),
                    z.get("h").getAsDouble()
            ));
        }

        return p;
    }

    // --- Charger un AlterMon depuis le JSON ---
    private static AlterMonCreature loadAltermon(JsonObject data) {
        String name = data.get("name").getAsString();
        String type = data.get("type").getAsString();
        int level = data.get("level").getAsInt();
        int maxHp = data.get("maxHp").getAsInt();

        Type t = Type.valueOf(type.toUpperCase());

        try {
            AlterMonCreature species = (AlterMonCreature) Class.forName("entities.altermon." + name)
                .getDeclaredConstructor().newInstance();
            species.setLevelForEncounter(level);
            giveDefaultAttacks(species);
            return species;
        } catch (ReflectiveOperationException ignored) {
            // Older narrative opponents may not be catalog species.
        }

        AlterMonCreature creature = new AlterMonCreature(name, t, level, maxHp);
        giveDefaultAttacks(creature);
        return creature;
    }

    private static void giveDefaultAttacks(AlterMonCreature creature) {
        if (creature == null || creature.getAttacks() == null || !creature.getAttacks().isEmpty()) return;
        for (Attack a : defaultAttacksFor(creature.getType())) {
            creature.learnAttack(a);
        }
    }

    private static void applyRivalStarterTeam(PNJ p, int levelHint) {
        if (p == null) return;
        String n = p.getName() == null ? "" : p.getName().toLowerCase();
        if (!n.contains("matteo") && !n.contains("rival")) return;

        var player = AltermonState.getPlayer();
        if (player == null || player.getStarter() == null) return;

        Type playerType = player.getStarter().getType();
        AlterMonCreature rivalStarter = null;
        if (playerType == Type.PLANTE) {
            rivalStarter = StarterFactory.createReactix();
        } else if (playerType == Type.EAU) {
            rivalStarter = StarterFactory.createDockeroots();
        } else if (playerType == Type.FEU) {
            rivalStarter = StarterFactory.createWaterFlow();
        }

        if (rivalStarter != null) {
            rivalStarter.setLevelForEncounter(levelHint > 0 ? levelHint : player.getStarter().getLevel());
            giveDefaultAttacks(rivalStarter);
            List<AlterMonCreature> team = new ArrayList<>();
            team.add(rivalStarter);
            p.setTeam(team);
        }
    }

    private static List<Attack> defaultAttacksFor(Type type) {
        if (type == null) return AttackFactory.normalTechKit();
        return switch (type) {
            case FEU -> AttackFactory.fireTechKit();
            case EAU -> AttackFactory.waterTechKit();
            case PLANTE -> AttackFactory.plantTechKit();
            case ELECTRIQUE -> AttackFactory.electricTechKit();
            case PSY -> AttackFactory.psyTechKit();
            case LEGENDAIRE -> AttackFactory.legendTechKit();
            default -> AttackFactory.normalTechKit();
        };
    }

    public static PNJ findPNJByName(String name) {
        if (loadedPNJs == null) return null;
        for (PNJ p : loadedPNJs) {
            if (p.getName().equals(name)) return p;
        }
        return null;
    }

}
