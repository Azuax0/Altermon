package systems;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import entities.AlterMonCreature;

import java.io.InputStreamReader;
import java.lang.reflect.Constructor;
import java.lang.reflect.Type;
import java.util.*;

public class EncounterLoader {

    // Rencontres par map → tileId → list<Entry>
    private final Map<String, Map<Integer, List<Entry>>> data = new HashMap<>();

    // Niveaux min/max par map
    private final Map<String, ZoneInfo> zoneLevels = new HashMap<>();

    // Structure des entrées d'une tuile
    public static class Entry {
        public String className;
        public int weight;
    }

    // Structure du min/max level par zone
    public static class ZoneInfo {
        public int minLevel = 1;
        public int maxLevel = 1;
    }

    public EncounterLoader() {
        loadJSON();
    }

    private void loadJSON() {
        try {
            InputStreamReader reader =
                    new InputStreamReader(getClass().getResourceAsStream("/encounters.json"));

            // JSON = Map<mapName, Map<key, Object>>
            Type type = new TypeToken<Map<String, Map<String, Object>>>(){}.getType();

            Map<String, Map<String, Object>> raw =
                    new Gson().fromJson(reader, type);

            for (String mapName : raw.keySet()) {

                Map<Integer, List<Entry>> tileMap = new HashMap<>();
                ZoneInfo info = new ZoneInfo();

                Map<String, Object> mapContent = raw.get(mapName);

                for (String key : mapContent.keySet()) {

                    // Gestion min/max level
                    if (key.equals("minLevel")) {
                        info.minLevel = ((Number) mapContent.get(key)).intValue();
                        continue;
                    }
                    if (key.equals("maxLevel")) {
                        info.maxLevel = ((Number) mapContent.get(key)).intValue();
                        continue;
                    }

                    // Sinon c’est un tileId avec une liste d’altermon
                    int tileId = Integer.parseInt(key);

                    List<Map<String, Object>> rawEntries =
                            (List<Map<String, Object>>) mapContent.get(key);

                    List<Entry> entries = new ArrayList<>();

                    for (Map<String, Object> obj : rawEntries) {
                        Entry e = new Entry();
                        e.className = (String) obj.get("class");
                        e.weight = ((Number) obj.get("weight")).intValue();
                        entries.add(e);
                    }

                    tileMap.put(tileId, entries);
                }

                data.put(mapName, tileMap);
                zoneLevels.put(mapName, info);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Tirage de l'espèce */
    public AlterMonCreature pickEncounter(String mapName, int tileId) {

        if (!data.containsKey(mapName)) return null;
        if (!data.get(mapName).containsKey(tileId)) return null;

        List<Entry> entries = data.get(mapName).get(tileId);

        int total = entries.stream().mapToInt(e -> e.weight).sum();
        int roll = new Random().nextInt(total);
        int sum = 0;

        for (Entry e : entries) {
            sum += e.weight;
            if (roll < sum) {
                return createCreature(e.className);
            }
        }
        return null;
    }

    /** Création dynamiques des Altermon */
    private AlterMonCreature createCreature(String className) {
        try {
            String fullPath = "entities.altermon." + className;
            Class<?> clazz = Class.forName(fullPath);
            Constructor<?> ctor = clazz.getConstructor();
            return (AlterMonCreature) ctor.newInstance();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /** Permet d'obtenir min/max level depuis EncounterSystem */
    public ZoneInfo getZoneInfo(String mapName) {
        return zoneLevels.get(mapName);
    }
}
