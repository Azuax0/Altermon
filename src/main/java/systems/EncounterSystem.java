package systems;

import entities.AlterMonCreature;

import java.util.Objects;
import java.util.Random;

public class EncounterSystem {
    private static final int SAFE_STEPS_AFTER_ENCOUNTER = 3;
    private final EncounterLoader loader;
    private final Random rng;
    private int safeStepsRemaining;

    public EncounterSystem() { this(new Random()); }

    public EncounterSystem(Random rng) {
        this.rng = Objects.requireNonNull(rng);
        this.loader = new EncounterLoader(rng);
    }

    public AlterMonCreature trySpawnEncounter(String mapName, int tileId) {
        // Allow the player to take a few steps after each battle or escape.
        if (safeStepsRemaining > 0) {
            safeStepsRemaining--;
            return null;
        }
        if (!loader.hasEncounters(mapName, tileId) || rng.nextInt(5) != 0) return null;
        AlterMonCreature creature = loader.pickEncounter(mapName, tileId);
        EncounterLoader.ZoneInfo info = loader.getZoneInfo(mapName);
        if (info != null) {
            creature.setLevelForEncounter(info.minLevel + rng.nextInt(info.maxLevel - info.minLevel + 1));
        }
        safeStepsRemaining = SAFE_STEPS_AFTER_ENCOUNTER;
        return creature;
    }
}
