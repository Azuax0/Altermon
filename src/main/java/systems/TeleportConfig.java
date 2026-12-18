package systems;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Central registry for teleport destinations and manual teleporter triggers.
 * Keeping this information here avoids spreading raw coordinates and map paths
 * all over {@link OverworldScene}, making it easier to reason about.
 */
public final class TeleportConfig {
    private TeleportConfig() {}

    public static final String MAP_EPITOWN = "/maps/Epitown.json";
    public static final String MAP_CAVE = "/maps/CAVE.json";
    public static final String MAP_PLAYER_HOUSE = "/maps/MaisonJoueur.json";
    public static final String MAP_RIVAL_HOUSE = "/maps/MaisonRival.json";
    public static final String MAP_ROUTE = "/maps/RouteDuGit.json";
    public static final String MAP_LAB = "/maps/LaboPrAntoine.json";
    public static final String MAP_MARKET = "/maps/Market.json";
    public static final String MAP_RENNES = "/maps/Rheine.json";
    public static final String MAP_RENNES_HOUSE_1 = "/maps/MaisonRheine1.json";
    public static final String MAP_RENNES_HOUSE_2 = "/maps/MaisonRheine2.json";
    public static final String MAP_RENNES_HOUSE_3 = "/maps/MaisonRheine3.json";
    public static final String MAP_RENNES_AHR = "/maps/AHRheine.json";
    public static final String MAP_RENNES_CENTER = "/maps/CentreSoins.json";
    public static final String MAP_EGLISE = "/maps/EGLISE.json";
    public static final String MAP_PORT_BOUCLE = "/maps/PortBoucle.json";
    public static final String MAP_BOIS_MEMOIRE = "/maps/BoisMemoire.json";
    public static final String MAP_CLAIRVAL = "/maps/Clairval.json";

    private static final Map<String, Map<String, TeleportDestination>> DESTINATIONS = buildDestinations();

    public static Map<String, TeleportDestination> destinationsFor(String mapPath) {
        Map<String, TeleportDestination> map = DESTINATIONS.get(mapPath);
        return map == null ? Map.of() : map;
    }

    private static Map<String, Map<String, TeleportDestination>> buildDestinations() {
        Map<String, Map<String, TeleportDestination>> map = new HashMap<>();

        Map<String, TeleportDestination> epitown = new HashMap<>();
        epitown.put("TP_GROTTE", new TeleportDestination(MAP_CAVE, 2, 7, "TP_GROTTE", true));
        epitown.put("TP_MAISON_JOUEUR", new TeleportDestination(MAP_PLAYER_HOUSE, 4, 8, "TP_SORTIE_MAISON_JOUEUR", true));
        epitown.put("TP_MAISON_RIVAL", new TeleportDestination(MAP_RIVAL_HOUSE, 4, 8, "TP_SORTIE_MAISON_RIVAL", true));
        epitown.put("TP_SORTIE_EPITOWN", new TeleportDestination(MAP_ROUTE, 16, 3, "TP_RETOUR_EPITOWN", true));
        epitown.put("TP_LABO_PROFESSEUR", new TeleportDestination(MAP_LAB, 5, 9, "TP_SORTIE_LABO", true));
        epitown.put("TP_EGLISE", new TeleportDestination(MAP_EGLISE, 12, 28, "TP_SORTIE_EGLISE", true));

        Map<String, TeleportDestination> cave = new HashMap<>();
        cave.put("TP_GROTTE", new TeleportDestination(MAP_EPITOWN, 31, 8, "TP_GROTTE", true));

        Map<String, TeleportDestination> playerHouse = new HashMap<>();
        playerHouse.put("TP_SORTIE_MAISON_JOUEUR", new TeleportDestination(MAP_EPITOWN, 10, 13, "TP_MAISON_JOUEUR", true));

        Map<String, TeleportDestination> rivalHouse = new HashMap<>();
        rivalHouse.put("TP_SORTIE_MAISON_RIVAL", new TeleportDestination(MAP_EPITOWN, 25, 13, "TP_MAISON_RIVAL", true));

        Map<String, TeleportDestination> lab = new HashMap<>();
        lab.put("TP_SORTIE_LABO", new TeleportDestination(MAP_EPITOWN, 26, 26, null, true, 2));

        Map<String, TeleportDestination> route = new HashMap<>();
        route.put("TP_RETOUR_EPITOWN", new TeleportDestination(MAP_EPITOWN, 15, 36, "TP_SORTIE_EPITOWN", true));
        route.put("TP_RHEINE", new TeleportDestination(MAP_RENNES, 30, 4, "TP_RETOUR_ROUTE_DU_GIT", true));

        Map<String, TeleportDestination> rennes = new HashMap<>();
        rennes.put("TP_RETOUR_ROUTE_DU_GIT", new TeleportDestination(MAP_ROUTE, 17, 66, "TP_RHEINE", true));
        rennes.put("TP_MARKET", new TeleportDestination(MAP_MARKET, 4, 3, "TP_SORTIE_MARKET", true));
        rennes.put("TP_CENTRE_DE_SOIN", new TeleportDestination(MAP_RENNES_CENTER, 3, 9, "TP_Rheine", true));
        rennes.put("TP_AHRheine", new TeleportDestination(MAP_RENNES_AHR, 7, 14, "TP_Rheine", true));
        rennes.put("TP_MAISON_1", new TeleportDestination(MAP_RENNES_HOUSE_1, 4, 7, "TP_Rheine_Maison1", true));
        rennes.put("TP_MAISON_2", new TeleportDestination(MAP_RENNES_HOUSE_2, 4, 7, "TP_Rheine_Maison2", true));
        rennes.put("TP_MAISON_3", new TeleportDestination(MAP_RENNES_HOUSE_3, 4, 11, "TP_Rheine_Maison3", true));
        rennes.put("TP_EGLISE", new TeleportDestination(MAP_EGLISE, 12, 28, "TP_SORTIE_EGLISE", true));
        rennes.put("TP_RHEINE", new TeleportDestination(MAP_EGLISE, 12, 28, "TP_SORTIE_EGLISE", true));
        rennes.put("TP_PORT_BOUCLE", new TeleportDestination(MAP_PORT_BOUCLE, 37, 14, null, false));

        Map<String, TeleportDestination> port = Map.of(
            "TP_RHEINE", new TeleportDestination(MAP_RENNES, 3, 28, null, false),
            "TP_BOIS_MEMOIRE", new TeleportDestination(MAP_BOIS_MEMOIRE, 20, 33, null, false));
        Map<String, TeleportDestination> woods = Map.of(
            "TP_PORT_BOUCLE", new TeleportDestination(MAP_PORT_BOUCLE, 20, 2, null, false),
            "TP_CLAIRVAL", new TeleportDestination(MAP_CLAIRVAL, 20, 29, null, false));
        Map<String, TeleportDestination> clairval = Map.of(
            "TP_BOIS_MEMOIRE", new TeleportDestination(MAP_BOIS_MEMOIRE, 20, 2, null, false));

        Map<String, TeleportDestination> market = new HashMap<>();
        market.put("TP_SORTIE_MARKET", new TeleportDestination(MAP_RENNES, 12, 26, "TP_MARKET", true));

        Map<String, TeleportDestination> center = new HashMap<>();
        center.put("TP_Rheine", new TeleportDestination(MAP_RENNES, 43, 24, "TP_CENTRE_DE_SOIN", true));

        Map<String, TeleportDestination> ahr = new HashMap<>();
        ahr.put("TP_Rheine", new TeleportDestination(MAP_RENNES, 44, 41, "TP_AHRheine", true));

        Map<String, TeleportDestination> eglise = new HashMap<>();
        eglise.put("TP_SORTIE_EGLISE", new TeleportDestination(MAP_RENNES, 24, 24, "TP_RHEINE", true));

        Map<String, TeleportDestination> maison1 = new HashMap<>();
        maison1.put("TP_Rheine_Maison1", new TeleportDestination(MAP_RENNES, 38, 12, "TP_MAISON_1", true));

        Map<String, TeleportDestination> maison2 = new HashMap<>();
        maison2.put("TP_Rheine_Maison2", new TeleportDestination(MAP_RENNES, 44, 26, "TP_MAISON_2", true));

        Map<String, TeleportDestination> maison3 = new HashMap<>();
        maison3.put("TP_Rheine_Maison3", new TeleportDestination(MAP_RENNES, 42, 45, "TP_MAISON_3", true));

        map.put(MAP_EPITOWN, epitown);
        map.put(MAP_CAVE, cave);
        map.put(MAP_PLAYER_HOUSE, playerHouse);
        map.put(MAP_RIVAL_HOUSE, rivalHouse);
        map.put(MAP_LAB, lab);
        map.put(MAP_ROUTE, route);
        map.put(MAP_RENNES, rennes);
        map.put(MAP_MARKET, market);
        map.put(MAP_RENNES_CENTER, center);
        map.put(MAP_RENNES_AHR, ahr);
        map.put(MAP_EGLISE, eglise);
        map.put(MAP_RENNES_HOUSE_1, maison1);
        map.put(MAP_RENNES_HOUSE_2, maison2);
        map.put(MAP_RENNES_HOUSE_3, maison3);
        map.put(MAP_PORT_BOUCLE, port);
        map.put(MAP_BOIS_MEMOIRE, woods);
        map.put(MAP_CLAIRVAL, clairval);
        return map;
    }

    public static void applyManualLayers(String mapPath, Map<String, int[][]> teleportLayers, int mapWidth, int mapHeight) {
        switch (mapPath) {
            case MAP_EPITOWN -> {
                teleportLayers.putIfAbsent(
                        "TP_SORTIE_EPITOWN",
                        fillRect(teleportLayers, 14, 36, 15, 36, mapWidth, mapHeight)
                );
                teleportLayers.putIfAbsent(
                        "TP_GROTTE",
                        fillRect(teleportLayers, 28, 7, 30, 8, mapWidth, mapHeight)
                );
            }
            case MAP_ROUTE -> {
                teleportLayers.putIfAbsent(
                        "TP_RETOUR_EPITOWN",
                        fillRect(teleportLayers, 15, 0, 16, 0, mapWidth, mapHeight)
                );
                teleportLayers.putIfAbsent(
                        "TP_RHEINE",
                        fillRect(teleportLayers, 16, mapHeight - 1, 17, mapHeight - 1, mapWidth, mapHeight)
                );
            }
            case MAP_RENNES -> {
                teleportLayers.putIfAbsent("TP_PORT_BOUCLE",
                        fillRect(teleportLayers, 0, 27, 0, 30, mapWidth, mapHeight));
                teleportLayers.putIfAbsent(
                        "TP_RETOUR_ROUTE_DU_GIT",
                        fillRect(teleportLayers, 29, 0, 30, 0, mapWidth, mapHeight)
                );
                teleportLayers.putIfAbsent(
                        "TP_MARKET",
                        fillRect(teleportLayers, 12, 25, 13, 25, mapWidth, mapHeight)
                );
                teleportLayers.putIfAbsent(
                        "TP_CENTRE_DE_SOIN",
                        fillRect(teleportLayers, 43, 24, 44, 24, mapWidth, mapHeight)
                );
                teleportLayers.putIfAbsent(
                        "TP_AHRheine",
                        fillRect(teleportLayers, 44, 41, 45, 41, mapWidth, mapHeight)
                );
                teleportLayers.putIfAbsent(
                        "TP_MAISON_1",
                        fillPoints(new int[][]{{38, 12}}, mapWidth, mapHeight)
                );
                teleportLayers.putIfAbsent(
                        "TP_MAISON_2",
                        fillPoints(new int[][]{{44, 26}, {42, 31}}, mapWidth, mapHeight)
                );
                teleportLayers.putIfAbsent(
                        "TP_MAISON_3",
                        fillPoints(new int[][]{{42, 45}, {41, 46}, {42, 46}}, mapWidth, mapHeight)
                );
                teleportLayers.putIfAbsent(
                        "TP_RHEINE",
                        fillRect(teleportLayers, 24, 23, 25, 23, mapWidth, mapHeight)
                );
            }
            case MAP_MARKET -> teleportLayers.putIfAbsent(
                    "TP_SORTIE_MARKET",
                    fillRect(teleportLayers, 7, 5, 8, 5, mapWidth, mapHeight)
            );
            case MAP_RENNES_CENTER -> teleportLayers.putIfAbsent(
                    "TP_Rheine",
                    fillRect(teleportLayers, 2, 9, 4, 9, mapWidth, mapHeight)
            );
            case MAP_EGLISE -> teleportLayers.putIfAbsent(
                    "TP_SORTIE_EGLISE",
                    fillRect(teleportLayers, 12, mapHeight - 1, 12, mapHeight - 1, mapWidth, mapHeight)
            );
            case MAP_CAVE -> teleportLayers.putIfAbsent(
                    "TP_GROTTE",
                    fillRect(teleportLayers, 4, 0, 6, 2, mapWidth, mapHeight)
            );
            case MAP_PLAYER_HOUSE -> teleportLayers.putIfAbsent(
                    "TP_SORTIE_MAISON_JOUEUR",
                    fillRect(teleportLayers, 4, 9, 5, 9, mapWidth, mapHeight)
            );
            case MAP_RIVAL_HOUSE -> teleportLayers.putIfAbsent(
                    "TP_SORTIE_MAISON_RIVAL",
                    fillRect(teleportLayers, 4, 9, 5, 9, mapWidth, mapHeight)
            );
            case MAP_LAB -> teleportLayers.putIfAbsent(
                    "TP_SORTIE_LABO",
                    fillRect(teleportLayers, 5, 9, 6, 9, mapWidth, mapHeight)
            );
            default -> {
                // no manual overrides
            }
        }
    }

    private static int[][] fillRect(Map<String, int[][]> cache, int minX, int minY, int maxX, int maxY, int mapWidth, int mapHeight) {
        int[][] layer = new int[mapHeight][mapWidth];
        for (int y = Math.max(0, minY); y <= Math.min(mapHeight - 1, maxY); y++) {
            for (int x = Math.max(0, minX); x <= Math.min(mapWidth - 1, maxX); x++) {
                layer[y][x] = 1;
            }
        }
        return layer;
    }

    private static int[][] fillPoints(int[][] coords, int mapWidth, int mapHeight) {
        int[][] layer = new int[mapHeight][mapWidth];
        if (coords == null) return layer;
        for (int[] pos : coords) {
            if (pos == null || pos.length < 2) continue;
            int x = pos[0];
            int y = pos[1];
            if (x < 0 || y < 0 || x >= mapWidth || y >= mapHeight) continue;
            layer[y][x] = 1;
        }
        return layer;
    }

    /** Génère une couche de collision par défaut pour certaines cartes sans collision explicite. */
    public static int[][] manualCollisionFor(String mapPath, int mapWidth, int mapHeight) {
        if (mapPath == null) return null;
        return switch (mapPath) {
            case MAP_EGLISE -> buildBorderCollision(mapWidth, mapHeight, 12, mapHeight - 1);
            default -> null;
        };
    }

    private static int[][] buildBorderCollision(int mapWidth, int mapHeight, int exitX, int exitY) {
        int[][] layer = new int[mapHeight][mapWidth];
        for (int y = 0; y < mapHeight; y++) {
            for (int x = 0; x < mapWidth; x++) {
                boolean border = x == 0 || y == 0 || x == mapWidth - 1 || y == mapHeight - 1;
                if (border) layer[y][x] = 1;
            }
        }
        if (exitY >= 0 && exitY < mapHeight && exitX >= 0 && exitX < mapWidth) {
            layer[exitY][exitX] = 0;
        }
        return layer;
    }

    public static final class TeleportDestination {
        public final String mapPath;
        public final int spawnX;
        public final int spawnY;
        public final String arrivalLayerName;
        public final boolean advanceAfterTeleport;
        public final int spawnWidth;

        public TeleportDestination(String mapPath, int spawnX, int spawnY, String arrivalLayerName, boolean advanceAfterTeleport) {
            this(mapPath, spawnX, spawnY, arrivalLayerName, advanceAfterTeleport, 1);
        }

        public TeleportDestination(String mapPath, int spawnX, int spawnY, String arrivalLayerName, boolean advanceAfterTeleport, int spawnWidth) {
            this.mapPath = mapPath;
            this.spawnX = spawnX;
            this.spawnY = spawnY;
            this.arrivalLayerName = arrivalLayerName;
            this.advanceAfterTeleport = advanceAfterTeleport;
            this.spawnWidth = Math.max(1, spawnWidth);
        }
    }
}
