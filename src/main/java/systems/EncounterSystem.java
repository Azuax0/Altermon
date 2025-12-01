package systems;

import entities.*;
import java.util.Random;

public class EncounterSystem {

    private final EncounterLoader loader = new EncounterLoader();
    private final Random rng = new Random();

    public AlterMonCreature trySpawnEncounter(String mapName, int tileId) {

        // 1 chance sur 5 de déclenchement
        if (new Random().nextInt(5) != 0) {
            return null;
        }

        AlterMonCreature creature = loader.pickEncounter(mapName, tileId);
        if (creature == null) return null;
        applyZoneLevel(creature, mapName);
        return creature;
    }

    private void applyZoneLevel(AlterMonCreature creature, String mapName) {
    if (creature == null || mapName == null) return;

    // Récupère les infos de la zone depuis EncounterLoader
    EncounterLoader.ZoneInfo info = loader.getZoneInfo(mapName);
    if (info == null) return;

    int min = info.minLevel;
    int max = info.maxLevel;

    // Sécurité
    if (max < min) max = min;

    // Tirage du niveau
    int level = min + rng.nextInt((max - min) + 1);

    creature.setLevelForEncounter(level);
}

}
