package com.altermon;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import entities.AlterMonCreature;
import entities.altermon.SpeciesCatalog;
import org.junit.jupiter.api.Test;
import systems.EncounterLoader;
import systems.EncounterSystem;

import javax.imageio.ImageIO;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class EchoesEncounterContentTest {
    private JsonObject encounters() throws Exception {
        try (InputStream in = getClass().getResourceAsStream("/encounters.json")) {
            assertNotNull(in);
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    @Test
    void everyEncounterHasAnInstantiableClassMovesAndBothSpriteViews() throws Exception {
        Set<String> checked = new HashSet<>();
        for (var zone : encounters().entrySet()) {
            for (var tile : zone.getValue().getAsJsonObject().entrySet()) {
                if (!tile.getValue().isJsonArray()) continue;
                int totalWeight = 0;
                for (JsonElement item : tile.getValue().getAsJsonArray()) {
                    JsonObject entry = item.getAsJsonObject();
                    assertTrue(entry.get("weight").getAsInt() > 0);
                    totalWeight += entry.get("weight").getAsInt();
                    String className = entry.get("class").getAsString();
                    if (!checked.add(className)) continue;
                    var creature = (AlterMonCreature) Class.forName("entities.altermon." + className)
                            .getConstructor().newInstance();
                    assertFalse(creature.getAttacks().isEmpty(), className);
                    for (String view : new String[]{"Front", "Back"}) {
                        String resource = "/images/" + SpeciesCatalog.spriteBase(creature.getName()) + view + ".png";
                        try (InputStream sprite = getClass().getResourceAsStream(resource)) {
                            assertNotNull(sprite, className + " missing " + resource);
                            assertNotNull(ImageIO.read(sprite), "Invalid PNG: " + resource);
                        }
                    }
                }
                assertEquals(100, totalWeight, "Pool percentages in " + zone.getKey());
            }
        }
        for (var entry : SpeciesCatalog.entries()) {
            assertTrue(checked.contains(entry.name()), "New species must actually be encounterable: " + entry.name());
        }
    }

    @Test
    void newSpeciesOfferReliableMovesCoverageAndRiskyFinishers() throws Exception {
        assertEquals(6, SpeciesCatalog.entries().size());
        for (var entry : SpeciesCatalog.entries()) {
            var creature = (AlterMonCreature) Class.forName("entities.altermon." + entry.name())
                    .getConstructor().newInstance();
            assertEquals(entry.type(), creature.getType());
            assertFalse(entry.habitat().isBlank());
            assertFalse(entry.description().isBlank());
            assertEquals(4, creature.getAttacks().size());
            var reliable = creature.getAttacks().getFirst();
            var finisher = creature.getAttacks().getLast();
            assertEquals(100, reliable.getAccuracy());
            assertEquals(creature.getType(), reliable.getType());
            assertTrue(finisher.getPower() > reliable.getPower());
            assertTrue(finisher.getAccuracy() < reliable.getAccuracy());
            assertTrue(creature.getAttacks().stream().anyMatch(move -> move.getType() != creature.getType()));
            try (InputStream front = getClass().getResourceAsStream("/images/" + entry.name() + "Front.png");
                 InputStream back = getClass().getResourceAsStream("/images/" + entry.name() + "Back.png")) {
                assertNotNull(front);
                assertNotNull(back);
                assertFalse(java.util.Arrays.equals(front.readAllBytes(), back.readAllBytes()), "Distinct back view");
            }
        }
    }

    @Test
    void newMapPathsAndBareNamesResolveToTheSameEncounterTable() {
        for (String map : new String[]{"PortBoucle", "BoisMemoire", "Clairval"}) {
            var byName = new EncounterLoader(new Random(43));
            var byPath = new EncounterLoader(new Random(43));
            assertEquals(byName.pickEncounter(map, 2944).getName(),
                    byPath.pickEncounter("/maps/" + map + ".json", 2944).getName());
            assertEquals(byName.getZoneInfo(map).maxLevel,
                    byPath.getZoneInfo("\\maps\\" + map + ".json").maxLevel);
            assertNull(byName.pickEncounter(map, 0), "Safe streets must not spawn wild creatures");
        }
        assertNull(new EncounterLoader().pickEncounter("UnknownMap", 2944));
    }

    @Test
    void spawningUsesTheWholeZoneLevelRangeAndStartsAtFullHealth() throws Exception {
        for (var zone : encounters().entrySet()) {
            var content = zone.getValue().getAsJsonObject();
            int min = content.get("minLevel").getAsInt();
            int max = content.get("maxLevel").getAsInt();
            int tile = zone.getKey().equals("CAVE") ? 3496 : 2944;
            var system = new EncounterSystem(new Random(187));
            Set<Integer> levels = new HashSet<>();
            for (int step = 0; step < 900; step++) {
                var creature = system.trySpawnEncounter(zone.getKey(), tile);
                if (creature == null) continue;
                assertTrue(creature.getLevel() >= min && creature.getLevel() <= max);
                assertEquals(creature.getMaxHp(), creature.getCurrentHp());
                levels.add(creature.getLevel());
            }
            assertEquals(max - min + 1, levels.size(), "All configured levels are reachable: " + zone.getKey());
        }
    }

    @Test
    void playersReceiveThreeSafeStepsAfterAnEncounterEvenOnContinuousGrass() {
        // Always roll an encounter so this checks the grace period without chance.
        var system = new EncounterSystem(new Random() {
            @Override public int nextInt(int bound) { return 0; }
        });
        assertNotNull(system.trySpawnEncounter("PortBoucle", 2944));
        for (int step = 0; step < 3; step++) {
            assertNull(system.trySpawnEncounter("PortBoucle", 2944));
        }
        assertNotNull(system.trySpawnEncounter("PortBoucle", 2944));
    }
}
