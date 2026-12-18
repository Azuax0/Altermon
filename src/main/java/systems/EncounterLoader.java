package systems;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import entities.AlterMonCreature;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

/** Weighted, resource-driven encounters, shared by original and Echoes maps. */
public class EncounterLoader {
    private final Map<String, Map<Integer, List<Entry>>> data = new HashMap<>();
    private final Map<String, ZoneInfo> zoneLevels = new HashMap<>();
    private final Random rng;

    public static class Entry {
        public String className;
        public int weight;
    }

    public static class ZoneInfo {
        public int minLevel = 1;
        public int maxLevel = 1;
    }

    public EncounterLoader() { this(new Random()); }

    public EncounterLoader(Random rng) {
        this.rng = Objects.requireNonNull(rng);
        loadJSON();
    }

    private void loadJSON() {
        try (InputStream stream = getClass().getResourceAsStream("/encounters.json")) {
            if (stream == null) throw new IllegalStateException("Missing encounters.json");
            JsonObject zones = JsonParser.parseReader(
                    new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            for (var zone : zones.entrySet()) {
                JsonObject content = zone.getValue().getAsJsonObject();
                ZoneInfo info = new ZoneInfo();
                info.minLevel = content.get("minLevel").getAsInt();
                info.maxLevel = content.get("maxLevel").getAsInt();
                if (info.minLevel < 1 || info.maxLevel < info.minLevel || info.maxLevel > 100) {
                    throw new IllegalArgumentException("Invalid encounter levels: " + zone.getKey());
                }
                Map<Integer, List<Entry>> tiles = new HashMap<>();
                for (var tile : content.entrySet()) {
                    if (tile.getKey().equals("minLevel") || tile.getKey().equals("maxLevel")) continue;
                    List<Entry> entries = new ArrayList<>();
                    for (JsonElement element : tile.getValue().getAsJsonArray()) {
                        JsonObject value = element.getAsJsonObject();
                        Entry entry = new Entry();
                        entry.className = value.get("class").getAsString();
                        entry.weight = value.get("weight").getAsInt();
                        if (entry.weight <= 0 || entry.className.isBlank()) {
                            throw new IllegalArgumentException("Invalid encounter: " + zone.getKey());
                        }
                        entries.add(entry);
                    }
                    if (entries.isEmpty()) throw new IllegalArgumentException("Empty encounter pool: " + zone.getKey());
                    tiles.put(Integer.parseInt(tile.getKey()), List.copyOf(entries));
                }
                data.put(zone.getKey(), Map.copyOf(tiles));
                zoneLevels.put(zone.getKey(), info);
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to load encounters.json", exception);
        }
    }

    public boolean hasEncounters(String mapName, int tileId) {
        Map<Integer, List<Entry>> tiles = data.get(normalizeMapName(mapName));
        return tiles != null && tiles.containsKey(tileId);
    }

    public AlterMonCreature pickEncounter(String mapName, int tileId) {
        Map<Integer, List<Entry>> tiles = data.get(normalizeMapName(mapName));
        if (tiles == null) return null;
        List<Entry> entries = tiles.get(tileId);
        if (entries == null) return null;
        int roll = rng.nextInt(entries.stream().mapToInt(entry -> entry.weight).sum());
        for (Entry entry : entries) {
            roll -= entry.weight;
            if (roll < 0) return createCreature(entry.className);
        }
        throw new IllegalStateException("Invalid encounter weights");
    }

    private AlterMonCreature createCreature(String className) {
        try {
            return Class.forName("entities.altermon." + className)
                    .asSubclass(AlterMonCreature.class).getConstructor().newInstance();
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unknown encounter species: " + className, exception);
        }
    }

    public ZoneInfo getZoneInfo(String mapName) { return zoneLevels.get(normalizeMapName(mapName)); }

    private static String normalizeMapName(String mapName) {
        if (mapName == null) return "";
        String base = mapName.replace('\\', '/');
        base = base.substring(base.lastIndexOf('/') + 1);
        return base.endsWith(".json") ? base.substring(0, base.length() - 5) : base;
    }
}
