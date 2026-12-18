package systems;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import entities.AlterMonCreature;
import entities.PNJ;
import javafx.animation.AnimationTimer;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.beans.binding.Bindings;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import systems.InputManager;
import systems.GameMenuUI;
import systems.TeleportConfig;
import systems.TeleportConfig.TeleportDestination;
import systems.KeyBindings;
import systems.StarterSelectionUI;
import systems.OverworldInputHandler;
import systems.battle.BattleOutcome;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;
import javafx.stage.Stage;
import javafx.scene.shape.FillRule;
import javafx.util.Duration;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Objects;

import factory.PNJFactory;

import static systems.TeleportConfig.MAP_CAVE;
import static systems.TeleportConfig.MAP_EPITOWN;
import static systems.TeleportConfig.MAP_LAB;
import static systems.TeleportConfig.MAP_MARKET;
import static systems.TeleportConfig.MAP_RENNES;
import static systems.TeleportConfig.MAP_ROUTE;
import static systems.TeleportConfig.MAP_PLAYER_HOUSE;
import static systems.TeleportConfig.MAP_RIVAL_HOUSE;
import static systems.TeleportConfig.MAP_RENNES_AHR;
import static systems.TeleportConfig.MAP_RENNES_CENTER;
import static systems.TeleportConfig.MAP_RENNES_HOUSE_1;
import static systems.TeleportConfig.MAP_RENNES_HOUSE_2;
import static systems.TeleportConfig.MAP_RENNES_HOUSE_3;

/**
 * Nouvelle version d'OverworldScene basée sur un rendu Canvas afin
 * d'obtenir le même comportement de caméra/zoom que la scène de référence.
 */
public class OverworldScene extends Scene {

    private static final double ZOOM = 4.0;
    private static final double MOVE_SPEED_TILES_PER_SECOND = 3.0;
    private static final String DEFAULT_TILESET_IMAGE = "/maps/BigTileset.png";
    private static final int DEFAULT_SPAWN_TILE_X = 18;
    private static final int DEFAULT_SPAWN_TILE_Y = 28;
    private static final int PLAYER_HOME_RESPAWN_X = 4;
    private static final int PLAYER_HOME_RESPAWN_Y = 8;
    private static final double MAX_DELTA_TIME = 0.05; // limite pour éviter les micro-freezes
    private static final double FIXED_TIME_STEP = 1.0 / 120.0; // update physique cohérente
    private static final double TRANSITION_CLOSE_DURATION = 0.7;
    private static final double TRANSITION_HOLD_DURATION = 0.4;
    private static final double TRANSITION_OPEN_DURATION = 0.7;
    private static final String[] OVERLAY_KEYWORDS = {
            "overlay", "arbres", "arche", "arbre", "arbretop", "treetop", "tree", "trees",
            "top", "roof", "house", "maison", "building", "objet", "objects", "above",
            "grotte", "entreegrotte", "entréegrotte", "entree", "entrance", "entrer"
    };
    private static final Set<String> FORCE_BASE_LAYER_NAMES = stringSet(
            "entrermaisonjoueur",
            "entrermaisonrival",
            "entrerlaboratoire",
            "entrergrotte",
            "entrergrottepassage",
            "entrercave",
            "entrercavepassage"
    );
    private static final Map<String, Set<String>> FORCE_OVERLAY_LAYER_NAMES = buildForceOverlayMap();
    private static final Map<String, Set<Integer>> UNDER_PLAYER_TILE_IDS_BY_TILESET = buildUnderPlayerTileMap();

    private static final Point2D DIR_UP = new Point2D(0, -1);
    private static final Point2D DIR_DOWN = new Point2D(0, 1);
    private static final Point2D DIR_LEFT = new Point2D(-1, 0);
    private static final Point2D DIR_RIGHT = new Point2D(1, 0);
    private enum TransitionPhase { NONE, CLOSING, HOLD, OPENING }

    private final Stage stage;
    private final entities.Player player;
    private final Canvas canvas;
    private final GraphicsContext gc;
    private final Affine cameraTransform = new Affine();
    //private final Set<KeyCode> keys = new HashSet<>();
    private final Map<String, int[][]> teleportLayers = new HashMap<>();
    private double accumulator = 0.0;

    private String currentMapPath = MAP_EPITOWN;
    private int mapWidth;
    private int mapHeight;
    private int tileWidth;
    private int tileHeight;
    private final List<TilesetInfo> tilesets = new ArrayList<>();
    private final List<int[][]> baseLayers = new ArrayList<>();
    private final List<int[][]> overlayLayers = new ArrayList<>();
    private final List<String> overlayLayerNames = new ArrayList<>();
    private int[][] collisionLayer;

    private Point2D lastMoveDirection = DIR_DOWN;
    private Point2D teleportEntryDirection = DIR_DOWN;
    private int pendingTeleportOffsetX = 0;
    private int pendingTeleportOffsetY = 0;
    private int pendingTeleportCoordIndex = -1;
    private int pendingTeleportLayerSize = 0;
    private int pendingTeleportLayerWidth = 1;
    private double playerTileX;
    private double playerTileY;
    private double targetTileX;
    private double targetTileY;
    private boolean moving = false;
    private Image playerImage;
    protected Image [][] walkSprites; //[4 directions] [3 frames]
    protected int walkFrame = 0; // 0, 1 ou 2
    protected boolean footToggle = false;
    protected double animTimer = 0;
    protected static final double ANIM_SPEED = 0.15;
    protected int currentDirection = 1;
    private TransitionPhase transitionPhase = TransitionPhase.NONE;
    private double transitionTimer = 0.0;
    private double transitionAmount = 0.0;
    private TeleportDestination pendingTeleport = null;
    private final EncounterSystem encounterSystem = new EncounterSystem();
    private int [][] grassLayer;
    private String battleReturnMapPath;
    private int battleReturnTileX;
    private int battleReturnTileY;
    private int lastAggroCheckX = Integer.MIN_VALUE;
    private int lastAggroCheckY = Integer.MIN_VALUE;
    private double aggroCheckTimer = 0.0;
    private String lastHealMapPath = MAP_PLAYER_HOUSE;
    private int lastHealTileX = PLAYER_HOME_RESPAWN_X;
    private int lastHealTileY = PLAYER_HOME_RESPAWN_Y;
    private String previousMapPath = null;

    // --- PNJ & Dialogue ---
    private List<PNJ> pnjs = new ArrayList<>();
    protected StackPane uiLayer;
    protected Label dialogueLabel;
    private Label aggroLabel;
    protected boolean dialogueActive = false;
    protected PNJ currentPNJ = null;
    private StackPane bannerPane;
    private Label bannerLabel;
    private Timeline bannerTimer;
    private String pendingBannerText;
    private boolean bossBattleActive = false;
    protected PNJ pnjWhoAttacked = null;
    private PNJ pendingAggroPNJ = null;
    private int pendingAggroDialogueIndex = 0;
    private double lastTranslateX = 0.0;
    private double lastTranslateY = 0.0;
    private PNJ rivalIntroPNJ = null;
    private boolean pendingRivalBattle = false;
    private boolean pendingRivalTeleport = false;
    private GameMenuUI gameMenu;
    private AnimationTimer worldLoop;
    private javafx.beans.value.ChangeListener<Scene> sceneListener;
    private Label objectiveLabel;
    private double worldTime;


    public OverworldScene(Stage stage, entities.Player player) {
        super(new StackPane(), stage.getWidth(), stage.getHeight());
        this.stage = stage;
        stage.setMaximized(true);
        stage.setResizable(true);
        this.player = player;
        entities.AltermonState.setPlayer(player);
        if (player != null) {
            lastHealMapPath = player.getLastHealMap();
            lastHealTileX = player.getLastHealX();
            lastHealTileY = player.getLastHealY();
        }

        setFill(Color.BLACK);
        StackPane root = (StackPane) getRoot();
        this.canvas = new Canvas(getWidth(), getHeight());

        // Input manager
        InputManager.registerScene(this);
        this.gc = canvas.getGraphicsContext2D();
        this.gc.setImageSmoothing(false);
        canvas.widthProperty().bind(widthProperty());
        canvas.heightProperty().bind(heightProperty());
        root.getChildren().add(canvas);

        // --- UI Dialogue ---
        uiLayer = new StackPane();
        uiLayer.setPickOnBounds(false); // laisse passer les clics si nécessaire

        dialogueLabel = new Label("");
        dialogueLabel.setStyle(
            "-fx-background-color: rgba(0,0,0,0.7);" +
            "-fx-text-fill: white;" +
            "-fx-padding: 10;" +
            "-fx-font-size: 16;"
        );
        dialogueLabel.setVisible(false);
        dialogueLabel.setWrapText(true);
        dialogueLabel.setMaxWidth(880);
        dialogueLabel.setStyle("-fx-background-color: #102b3a; -fx-text-fill: #f3eedb; -fx-font-size: 19; -fx-padding: 22; -fx-background-radius: 12; -fx-border-color: #8cb8b1; -fx-border-radius: 12;");
        StackPane.setMargin(dialogueLabel, new Insets(20));

        // Place le texte en bas
        StackPane.setAlignment(dialogueLabel, Pos.BOTTOM_CENTER);

        aggroLabel = new Label("");
        aggroLabel.setStyle(
            "-fx-background-color: rgba(0,0,0,0.8);" +
            "-fx-text-fill: white;" +
            "-fx-padding: 6 10;" +
            "-fx-font-size: 14;" +
            "-fx-background-radius: 8;"
        );
        aggroLabel.setVisible(false);
        StackPane.setAlignment(aggroLabel, Pos.TOP_LEFT);

        uiLayer.getChildren().addAll(dialogueLabel, aggroLabel);
        root.getChildren().add(uiLayer);

        initBanner(root);

        String mapToLoad = player.getCurrentMap();
        if (mapToLoad == null || mapToLoad.isEmpty()) {
            mapToLoad = MAP_PLAYER_HOUSE; // fallback maison de départ
            player.setCurrentMap(mapToLoad);
        }
        loadMap(mapToLoad);

        // Chargement des PNJ
        pnjs = PNJFactory.loadAllPNJ();

        loadPlayerSprite();

        GameMenuUI menu = new GameMenuUI(root,
            () -> SaveSystem.saveGame(),
            () -> System.exit(0),
            () -> {
                worldLoop.stop();
                stage.sceneProperty().removeListener(sceneListener);
                stage.setMaximized(false);      // IMPORTANT
                stage.setFullScreen(false);     // au cas où
                stage.setResizable(true);
                Scene mainMenuScene = MainMenu.createMainMenu(stage);
                stage.setScene(mainMenuScene);
                stage.sizeToScene();            // remet une taille correcte
                stage.centerOnScreen();         // recentre
            },

            () -> SettingsUI.open(stage),
            this::showAltermons,
            this::showBag
        );
        gameMenu = menu;
        // OverworldInputHandler is the single owner of menu shortcuts.
        InputManager.onEscape(null);
        InputManager.onMenu(null);
        initAdventureHUD(root);

        loadWalkingSprites(); //Ajout des sprites d'animations
        initPlayerPosition();
        
        startLoop();

        OverworldInputHandler.register(
            this,
            menu::toggle,
            () -> { SaveSystem.saveGame(); displayBannerNow("Partie sauvegardée"); },
            this::showBag,
            this::showAltermons,
            this::handleInteractInput
        );
        addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.J && !dialogueActive && pendingAggroPNJ == null && !moving) {
                showJournal(); event.consume();
            }
        });

        checkRivalIntroTrigger();

        root.setOnMouseClicked(e -> root.requestFocus());
        root.requestFocus();
    }

    private void initAdventureHUD(StackPane root) {
        objectiveLabel = new Label();
        objectiveLabel.setWrapText(true);
        objectiveLabel.setStyle("-fx-text-fill: #f1eedb; -fx-font-size: 15; -fx-font-weight: bold;");
        Label controls = new Label("ZQSD / Flèches : marcher  ·  Maj : courir  ·  E : parler  ·  J : carnet");
        controls.setWrapText(true);
        controls.setStyle("-fx-text-fill: #b4d7cf; -fx-font-size: 12;");
        Button journal = new Button("Carnet  J");
        journal.setStyle("-fx-background-color: #eedba3; -fx-text-fill: #17333a; -fx-font-size: 15; -fx-padding: 10 18; -fx-background-radius: 8;");
        journal.setOnAction(e -> showJournal());
        VBox info = new VBox(5, objectiveLabel, controls);
        javafx.scene.layout.HBox hud = new javafx.scene.layout.HBox(22, info, journal);
        javafx.scene.layout.HBox.setHgrow(info, javafx.scene.layout.Priority.ALWAYS);
        hud.setAlignment(Pos.CENTER_LEFT); hud.setMaxSize(900, 88); hud.setPadding(new Insets(12, 18, 12, 18));
        hud.setStyle("-fx-background-color: rgba(14,38,47,0.93); -fx-background-radius: 12; -fx-border-color: #547c79; -fx-border-radius: 12;");
        StackPane.setAlignment(hud, Pos.TOP_CENTER); StackPane.setMargin(hud, new Insets(14));
        root.getChildren().add(hud);
        refreshObjective();
    }

    private void refreshObjective() {
        if (objectiveLabel == null) return;
        objectiveLabel.setText(player.getStarter() == null ? "Premiers pas · Retrouve le Professeur Antoine au laboratoire d'Epitown."
            : "Les Échos du réseau · " + player.getAdventure().objective());
    }

    private void showJournal() {
        if (dialogueActive || pendingAggroPNJ != null || moving || transitionPhase != TransitionPhase.NONE) return;
        gameMenu.hide(); InputManager.clearKeys();
        stage.setScene(AdventureJournal.create(stage, player, () -> {
            stage.setScene(this); InputManager.clearKeys(); getRoot().requestFocus();
        }));
    }

    private void showMessage(String message) {
        currentPNJ = null; dialogueActive = true;
        dialogueLabel.setText(message + "\n\n[E / Entrée pour continuer]");
        dialogueLabel.setVisible(true);
    }

    private boolean isEchoMap() {
        return currentMapPath.contains("PortBoucle") || currentMapPath.contains("BoisMemoire") || currentMapPath.contains("Clairval");
    }

    private void drawAmbientMotes(int minX, int maxX, int minY, int maxY) {
        if (!isEchoMap()) return;
        boolean forest = currentMapPath.contains("BoisMemoire");
        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                if (Math.floorMod(x * 31 + y * 17, 23) != 0) continue;
                double phase = worldTime * 0.8 + x * 1.7 + y;
                double glow = 0.18 + 0.35 * Math.max(0, Math.sin(phase));
                gc.setFill(forest ? Color.rgb(210, 244, 135, glow) : Color.rgb(218, 239, 252, glow));
                gc.fillRect(x * tileWidth + 7 + Math.sin(phase) * 4, y * tileHeight + 5 + Math.cos(phase * .7) * 3, 1, 1);
            }
        }
    }

    private void loadMap(String jsonPath) {
        previousMapPath = currentMapPath;
        try (InputStream in = getClass().getResourceAsStream(jsonPath)) {
            if (in == null) {
                throw new IllegalStateException("Map JSON introuvable: " + jsonPath);
            }

        Gson gson = new Gson();
        JsonObject obj = gson.fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), JsonObject.class);
        currentMapPath = jsonPath;

        mapWidth = obj.get("width").getAsInt();
        mapHeight = obj.get("height").getAsInt();
        tileWidth = obj.get("tilewidth").getAsInt();
        tileHeight = obj.get("tileheight").getAsInt();

        // ---- Tilesets ----
        tilesets.clear();
        JsonArray tilesetArray = obj.getAsJsonArray("tilesets");
        if (tilesetArray != null) {
            for (JsonElement tsElement : tilesetArray) {
                JsonObject tilesetObj = tsElement.getAsJsonObject();
                int firstGid = tilesetObj.get("firstgid").getAsInt();

                TilesetInfo info = null;
                if (tilesetObj.has("source")) {
                    String tsx = tilesetObj.get("source").getAsString();
                    info = loadTilesetFromTsx(tsx, firstGid);
                } else if (tilesetObj.has("image")) {
                    info = loadTilesetFromJson(tilesetObj, firstGid);
                }

                if (info == null) info = loadFallbackTileset(firstGid);
                if (info != null) tilesets.add(info);
            }
        }
        if (tilesets.isEmpty()) {
            TilesetInfo fallback = loadFallbackTileset(1);
            if (fallback != null) tilesets.add(fallback);
        }

        checkRivalIntroTrigger();

        // ---- Layers ----
        baseLayers.clear();
        overlayLayers.clear();
        overlayLayerNames.clear();
        teleportLayers.clear();
        collisionLayer = null;
        grassLayer = null;

        JsonArray layers = obj.getAsJsonArray("layers");
        if (layers != null) {

            for (JsonElement element : layers) {
                JsonObject layerObj = element.getAsJsonObject();
                if (!"tilelayer".equals(layerObj.get("type").getAsString())) continue;

                boolean collision = isCollisionLayer(layerObj);
                boolean teleport = isTeleportLayer(layerObj);
                boolean visible = !layerObj.has("visible") || layerObj.get("visible").getAsBoolean();
                if (!collision && !teleport && !visible) continue;

                JsonArray data = layerObj.getAsJsonArray("data");
                int[][] layerTiles = new int[mapHeight][mapWidth];

                for (int i = 0; i < data.size(); i++) {
                    int x = i % mapWidth;
                    int y = i / mapWidth;
                    layerTiles[y][x] = data.get(i).getAsInt();
                }

                String layerName = layerObj.get("name").getAsString();

                if (collision) {
                    collisionLayer = layerTiles;

                } else if (teleport) {
                    teleportLayers.put(layerName, layerTiles);

                } else if (isOverlayLayer(layerObj)) {
                    overlayLayers.add(layerTiles);
                    overlayLayerNames.add(layerName);

                } else if (layerName.equalsIgnoreCase("HAUTE_HERBE")) {
                    grassLayer = layerTiles;

                } else if (layerName.equals("SOIN_ALTERMON")
                        || layerName.equals("STOCK_ALTERMON")) {

                    // 🔥 AJOUT COUCHES SPÉCIALES EN OVERLAY
                    overlayLayers.add(layerTiles);
                    overlayLayerNames.add(layerName);

                } else {
                    baseLayers.add(layerTiles);
                }
            } // <-- FIN DU FOR
        }

        // ---- Application des téléporteurs custom ----
        TeleportConfig.applyManualLayers(currentMapPath, teleportLayers, mapWidth, mapHeight);

        // ---- Collision fallback si aucune couche collision détectée ----
        if (collisionLayer == null) {
            int[][] manual = TeleportConfig.manualCollisionFor(currentMapPath, mapWidth, mapHeight);
            if (manual != null) collisionLayer = manual;
        }

        // ---- Afficher le nom du lieu ----
        showLocationBanner(locationNameForMap(currentMapPath));

    } catch (Exception e) {
        throw new RuntimeException("Erreur de chargement de la map", e);
    }
}


    private TilesetInfo loadTilesetFromTsx(String tsxRelativePath, int firstGid) {
        String normalizedResource = tsxRelativePath.startsWith("/") ? tsxRelativePath : "/maps/" + tsxRelativePath;
        try (InputStream tsxIn = getClass().getResourceAsStream(normalizedResource)) {
            if (tsxIn == null) {
                return loadFallbackTileset(firstGid);
            }
            String tsxText = new String(tsxIn.readAllBytes(), StandardCharsets.UTF_8);
            String imageFile = extractAttribute(tsxText, "image source");
            int tsTileWidth = parseIntOrDefault(extractAttribute(tsxText, "tilewidth"), tileWidth > 0 ? tileWidth : 16);
            int tsTileHeight = parseIntOrDefault(extractAttribute(tsxText, "tileheight"), tileHeight > 0 ? tileHeight : 16);
            int columns = parseIntOrDefault(extractAttribute(tsxText, "columns"), 0);
            int tileCount = parseIntOrDefault(extractAttribute(tsxText, "tilecount"), 0);
            int imageWidth = parseIntOrDefault(extractAttribute(tsxText, "imagewidth"), 0);
            int imageHeight = parseIntOrDefault(extractAttribute(tsxText, "imageheight"), 0);
            if (columns == 0 && imageWidth > 0 && tsTileWidth > 0) {
                columns = imageWidth / tsTileWidth;
            }
            if (tileCount == 0 && columns > 0 && imageHeight > 0 && tsTileHeight > 0) {
                tileCount = columns * (imageHeight / tsTileHeight);
            }
            String imagePath = imageFile != null ? imageFile : "BigTileset.png";
            Image image = loadTilesetImage("/maps/" + imagePath);
            if (image == null) {
                return loadFallbackTileset(firstGid);
            }
            if (columns == 0) {
                columns = (int) (image.getWidth() / tsTileWidth);
            }
            if (tileCount == 0 && columns > 0) {
                tileCount = columns * (int) (image.getHeight() / tsTileHeight);
            }
            return new TilesetInfo(firstGid, tsTileWidth, tsTileHeight, columns, tileCount, image, normalizeTilesetId(tsxRelativePath));
        } catch (Exception e) {
            return loadFallbackTileset(firstGid);
        }
    }

    private TilesetInfo loadTilesetFromJson(JsonObject tilesetObj, int firstGid) {
        String imagePath = tilesetObj.get("image").getAsString();
        int tsTileWidth = tilesetObj.get("tilewidth").getAsInt();
        int tsTileHeight = tilesetObj.get("tileheight").getAsInt();
        int columns = tilesetObj.has("columns") ? tilesetObj.get("columns").getAsInt() : 0;
        int tileCount = tilesetObj.has("tilecount") ? tilesetObj.get("tilecount").getAsInt() : 0;
        Image image = loadTilesetImage("/maps/" + imagePath);
        if (image == null) {
            return loadFallbackTileset(firstGid);
        }
        if (columns == 0 && tsTileWidth > 0) {
            columns = (int) (image.getWidth() / tsTileWidth);
        }
        if (tileCount == 0 && columns > 0 && tsTileHeight > 0) {
            tileCount = columns * (int) (image.getHeight() / tsTileHeight);
        }
        String identifier = tilesetObj.has("name") ? tilesetObj.get("name").getAsString() : imagePath;
        return new TilesetInfo(firstGid, tsTileWidth, tsTileHeight, columns, tileCount, image, normalizeTilesetId(identifier));
    }

    private Image loadTilesetImage(String path) {
        try (InputStream imageIn = getClass().getResourceAsStream(path)) {
            if (imageIn == null) {
                return null;
            }
            return new Image(imageIn);
        } catch (Exception e) {
            return null;
        }
    }

    private TilesetInfo loadFallbackTileset(int firstGid) {
        try (InputStream imageIn = getClass().getResourceAsStream(DEFAULT_TILESET_IMAGE)) {
            if (imageIn == null) {
                return null;
            }
            Image image = new Image(imageIn);
            int tsw = tileWidth > 0 ? tileWidth : 16;
            int tsh = tileHeight > 0 ? tileHeight : 16;
            int columns = (int) (image.getWidth() / tsw);
            int rows = (int) (image.getHeight() / tsh);
            int tileCount = Math.max(1, columns * rows);
            return new TilesetInfo(firstGid, tsw, tsh, columns, tileCount, image, normalizeTilesetId(DEFAULT_TILESET_IMAGE));
        } catch (Exception e) {
            throw new RuntimeException("Impossible de charger le tileset par défaut", e);
        }
    }

    private String extractAttribute(String tsxText, String attribute) {
        String token = attribute + "=\"";
        int start = tsxText.indexOf(token);
        if (start < 0) return null;
        int end = tsxText.indexOf('"', start + token.length());
        if (end < 0) return null;
        return tsxText.substring(start + token.length(), end);
    }

    private int parseIntOrDefault(String value, int defaultValue) {
        if (value == null) return defaultValue;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private void loadPlayerSprite() {
        String spritePath = "/images/Male.png";
        if (player != null && player.getGender() != null) {
            String gender = player.getGender().toLowerCase(Locale.ROOT);
            if (gender.contains("f")) {
                spritePath = "/images/Female.png";
            } else if (gender.contains("m")) {
                spritePath = "/images/Male.png";
            }
        }
        try (InputStream spriteStream = getClass().getResourceAsStream(spritePath)) {
            if (spriteStream != null) {
                playerImage = new Image(spriteStream);
            } else {
                playerImage = new Image(getClass().getResourceAsStream("/images/ReactixBack.png"));
            }
        } catch (Exception ex) {
            playerImage = new Image(getClass().getResourceAsStream("/images/ReactixBack.png"));
        }
    }

    protected void loadWalkingSprites() {
        walkSprites = new Image[4][3];

        // Détermine le genre pour choisir le bon dossier
        String genderFolder = "male";
        if (player != null && player.getGender() != null) {
            String g = player.getGender().toLowerCase();
            if (g.contains("f")) genderFolder = "female";
        }

        // UP
        walkSprites[0][0] = loadSafe("/images/player/" + genderFolder + "/up_0.png");
        walkSprites[0][1] = loadSafe("/images/player/" + genderFolder + "/up_1.png");
        walkSprites[0][2] = loadSafe("/images/player/" + genderFolder + "/up_2.png");

        // DOWN
        walkSprites[1][0] = loadSafe("/images/player/" + genderFolder + "/down_0.png");
        walkSprites[1][1] = loadSafe("/images/player/" + genderFolder + "/down_1.png");
        walkSprites[1][2] = loadSafe("/images/player/" + genderFolder + "/down_2.png");

        // LEFT
        walkSprites[2][0] = loadSafe("/images/player/" + genderFolder + "/left_0.png");
        walkSprites[2][1] = loadSafe("/images/player/" + genderFolder + "/left_1.png");
        walkSprites[2][2] = loadSafe("/images/player/" + genderFolder + "/left_2.png");

        // RIGHT
        walkSprites[3][0] = loadSafe("/images/player/" + genderFolder + "/right_0.png");
        walkSprites[3][1] = loadSafe("/images/player/" + genderFolder + "/right_1.png");
        walkSprites[3][2] = loadSafe("/images/player/" + genderFolder + "/right_2.png");
    }
    
    protected Image loadSafe(String path){
        try(InputStream is = getClass().getResourceAsStream(path)){
            if (is != null){
                return new Image(is);
            }
            else {
                System.out.println("Sprite introuvoable : " + path);
            }
        }
        catch (Exception e){
            System.out.println("Erreur chargement sprite : " + path);
        }
        return playerImage;     
    }

    private static class TilesetInfo {
        final int firstGid;
        final int tileWidth;
        final int tileHeight;
        final int columns;
        final int tileCount;
        final Image image;
        final String tilesetId;

        TilesetInfo(int firstGid, int tileWidth, int tileHeight, int columns, int tileCount, Image image, String tilesetId) {
            this.firstGid = firstGid;
            this.tileWidth = tileWidth;
            this.tileHeight = tileHeight;
            this.columns = columns;
            this.tileCount = tileCount;
            this.image = image;
            this.tilesetId = tilesetId;
        }

        boolean contains(int gid) {
            if (tileCount <= 0) return gid >= firstGid;
            return gid >= firstGid && gid < firstGid + tileCount;
        }
    }

    private void initPlayerPosition() {
        int startX = DEFAULT_SPAWN_TILE_X;
        int startY = DEFAULT_SPAWN_TILE_Y;
        if (player != null) {
            if (player.getTileX() != 0 || player.getTileY() != 0) {
                startX = player.getTileX();
                startY = player.getTileY();
            }
        }
        // Pour une nouvelle partie, spawner dans la maison du joueur
        if (MAP_PLAYER_HOUSE.equals(currentMapPath)) {
            startX = PLAYER_HOME_RESPAWN_X;
            startY = PLAYER_HOME_RESPAWN_Y;
        }
        if (!isWalkableTile(startX, startY)) {
            startX = DEFAULT_SPAWN_TILE_X;
            startY = DEFAULT_SPAWN_TILE_Y;
        }
        setPlayerPosition(startX, startY);
    }

    private void setPlayerPosition(int tileX, int tileY) {
        playerTileX = tileX;
        playerTileY = tileY;
        targetTileX = tileX;
        targetTileY = tileY;
        moving = false;
        if (player != null) {
            player.setTilePosition(tileX, tileY);
        }
    }

    private void startLoop() {
        worldLoop = new AnimationTimer() {
            private long last = 0;

            @Override
            public void handle(long now) {
                if (stage.getScene() != OverworldScene.this || !stage.isShowing()) { last = 0; return; }
                if (last == 0) {
                    last = now;
                    return;
                }
                double dt = (now - last) / 1_000_000_000.0;
                last = now;
                accumulator += Math.min(dt, MAX_DELTA_TIME);
                while (accumulator >= FIXED_TIME_STEP) {
                    update(FIXED_TIME_STEP);
                    accumulator -= FIXED_TIME_STEP;
                }
                render();
            }
        };
        sceneListener = (observable, previous, next) -> {
            InputManager.clearKeys();
            accumulator = 0;
            if (next == this) { refreshObjective(); worldLoop.start(); }
            else worldLoop.stop();
        };
        stage.sceneProperty().addListener(sceneListener);
        stage.focusedProperty().addListener((observable, previous, focused) -> { if (!focused) InputManager.clearKeys(); });
        stage.addEventHandler(javafx.stage.WindowEvent.WINDOW_HIDDEN, event -> worldLoop.stop());
        worldLoop.start();
    }

    private void update(double dt) {
        worldTime += dt;
        if (stage.getScene() != this || !stage.isFocused() || (gameMenu != null && gameMenu.isVisible())) return;
        if (handleTransition(dt)) {
            return;
        }

        // Bloque le mouvement pendant un dialogue
        if (dialogueActive) {
            return;
        }

        // Bloque le contrôle si un combat agressif est en attente
        if (pendingAggroPNJ != null) {
            moving = false;
            return;
        }

        if (!moving) {
            Point2D dir = readDirectionInput();
            if (dir != null) {
                lastMoveDirection = dir;
                double nextX = playerTileX + dir.getX();
                double nextY = playerTileY + dir.getY();
                if (isWalkableTile((int) nextX, (int) nextY)) {
                    moving = true;
                    targetTileX = nextX;
                    targetTileY = nextY;
                    lastMoveDirection = dir;
                }
            }
        }

        if (moving) {
            // --- Déplacement comme avant ---
            double dx = targetTileX - playerTileX;
            double dy = targetTileY - playerTileY;
            double dist = Math.sqrt(dx * dx + dy * dy);
            double step = MOVE_SPEED_TILES_PER_SECOND * (InputManager.isPressed(KeyCode.SHIFT) ? 1.7 : 1.0) * dt;

            if (dist <= step || dist == 0) {
                playerTileX = targetTileX;
                playerTileY = targetTileY;
                moving = false;

                if (player != null) {
                    player.setTilePosition((int) Math.round(playerTileX), (int) Math.round(playerTileY));
                }
                // ---------------------------
                //  CHECK RENCONTRES SAUVAGES
                // ---------------------------
                int tileX = (int) Math.round(playerTileX);
                int tileY = (int) Math.round(playerTileY);

                int tileId = getGrassTileIdAt(tileX, tileY);

                AlterMonCreature wild = encounterSystem.trySpawnEncounter(
                        getCurrentMapName(),
                        tileId
                );

                if (wild != null) {
                    System.out.println("Un " + wild.getName() + " sauvage apparaît !");
                    startBattle(wild);
                    return; // IMPORTANT pour stopper l'update ici
                }

            } 
            else {
                double inv = step / dist;
                playerTileX += dx * inv;
                playerTileY += dy * inv;
            }

            // --- Animation de marche (3 frames : idle, gauche, droit) ---
            animTimer += dt * (InputManager.isPressed(KeyCode.SHIFT) ? 1.7 : 1.0);
            if (animTimer >= ANIM_SPEED) {
                animTimer = 0;

                if (walkFrame == 0) {
                    walkFrame = footToggle ? 1 : 2;  // left or right
                    footToggle = !footToggle;
                } else {
                    walkFrame = 0; // retour idle entre chaque pas
                }
            }

        } else {
            // Quand le joueur est immobile → frame idle
            walkFrame = 0;
        }
        // Gestion des agressions par PNJ — throttle pour éviter le lag et sécuriser le combat
        aggroCheckTimer += dt;
        int px = player.getTileX();
        int py = player.getTileY();
        boolean tileMoved = (px != lastAggroCheckX || py != lastAggroCheckY);
        if (tileMoved && aggroCheckTimer >= 0.15) {
            aggroCheckTimer = 0.0;
            lastAggroCheckX = px;
            lastAggroCheckY = py;
            for (PNJ p : pnjs) {
                if (pendingAggroPNJ != null) break; // déjà un combat agressif en attente
                if (!p.isAggressive()) continue;
                if (!player.getAdventure().canChallenge(p.getName())) continue;
                if (!sameMap(p.getCurrentMap(), currentMapPath)) continue;
                if (p.getAggroZone() == null) continue;
                if (!p.isTrainer()) continue;
                if (p.getTeam() == null || p.getTeam().isEmpty() || p.getTeam().get(0) == null) continue;
                if (p.getAggroZone().contains(px, py)) {
                    System.out.println(p.getName() + " t'a repéré !");
                    if (isRival(p)) {
                        if (player == null || player.getStarter() == null) {
                            teleportToProfessorLab();
                            return;
                        } else {
                            pendingRivalBattle = true;
                        }
                    }
                    pendingAggroPNJ = p;
                    pendingAggroDialogueIndex = 0;
                    showAggroDialogueLine();
                    return;
                }
            }
        }
        if (!moving) {
            checkTeleporters();
        }
    }

    private Point2D readDirectionInput() {
        Point2D dir = OverworldInputHandler.readDirection();
        if (dir == null) return null;

        // Met à jour la direction affichée selon le vecteur
        if (dir.getY() < 0) currentDirection = 0;       // UP
        else if (dir.getY() > 0) currentDirection = 1;  // DOWN
        else if (dir.getX() < 0) currentDirection = 2;  // LEFT
        else if (dir.getX() > 0) currentDirection = 3;  // RIGHT

        return dir;
    }

    private boolean isWalkableTile(int tileX, int tileY) {
        if (tileX < 0 || tileY < 0 || tileX >= mapWidth || tileY >= mapHeight) return false;
        // Vérifier la collision avec un PNJ
        for (PNJ p : pnjs) {
            if (sameMap(p.getCurrentMap(), currentMapPath)) {
                if (p.getX() == tileX && p.getY() == tileY) {
                    return false; // PNJ bloque la route
                }
            }
        }

        if (collisionLayer == null) return true;

        return collisionLayer[tileY][tileX] == 0;
    }

    private void checkTeleporters() {
        if (transitionPhase != TransitionPhase.NONE || teleportLayers.isEmpty()) return;
        int tileX = (int) Math.round(playerTileX);
        int tileY = (int) Math.round(playerTileY);
        if (tileX < 0 || tileY < 0 || tileX >= mapWidth || tileY >= mapHeight) return;
        for (Map.Entry<String, int[][]> entry : teleportLayers.entrySet()) {
            int[][] layer = entry.getValue();
            if (tileY >= layer.length || tileX >= layer[0].length) continue;
            if (layer[tileY][tileX] != 0) {
                triggerTeleport(entry.getKey());
                break;
            }
        }
    }

    private void triggerTeleport(String layerName) {
        Map<String, TeleportDestination> mapTeleporters = TeleportConfig.destinationsFor(currentMapPath);
        if (mapTeleporters == null) return;
        TeleportDestination destination = mapTeleporters.get(layerName);
        if (destination == null) return;
        captureTeleportEntryState(layerName);
        pendingTeleport = destination;
        transitionPhase = TransitionPhase.CLOSING;
        transitionTimer = 0.0;
        transitionAmount = 0.0;
        moving = false;
    }

    private void performTeleport(TeleportDestination destination) {
        if (destination == null) return;

        if (player != null){
            player.setCurrentMap(destination.mapPath);
        }
        loadMap(destination.mapPath);
        TilePos spawn = determineSpawnPosition(destination);
        setPlayerPosition(spawn.x, spawn.y);
        if (destination.advanceAfterTeleport) {
            stepAwayFromTeleport(destination.arrivalLayerName);
        }
        pendingTeleport = null;
        pendingTeleportOffsetX = 0;
        pendingTeleportOffsetY = 0;
        pendingTeleportCoordIndex = -1;
        pendingTeleportLayerSize = 0;
        pendingTeleportLayerWidth = 1;
    }

    private TilePos determineSpawnPosition(TeleportDestination destination) {
        if (destination.arrivalLayerName != null) {
            int[][] arrivalLayer = teleportLayers.get(destination.arrivalLayerName);
            TilePos arrival = pickArrivalFromLayer(arrivalLayer);
            if (arrival != null) {
                if (isLabInteriorEntrance(destination)) {
                    return applyLabEntranceOffset(destination);
                }
                return arrival;
            }
        }
        int spawnX = destination.spawnX;
        int spawnY = destination.spawnY;
        if (pendingTeleportLayerSize > 0) {
            spawnX += computeAlignedOffsetX(destination.spawnWidth);
        }
        return new TilePos(spawnX, spawnY);
    }

    private TilePos pickArrivalFromLayer(int[][] layer) {
        List<TilePos> coords = collectLayerPositions(layer);
        if (!coords.isEmpty()) {
            if (pendingTeleportCoordIndex >= 0) {
                int idx = Math.min(pendingTeleportCoordIndex, coords.size() - 1);
                return coords.get(idx);
            }
        }
        LayerBounds bounds = computeLayerBounds(layer);
        if (bounds == null) return null;
        int width = bounds.getWidth();
        int height = bounds.getHeight();
        int offsetX = computeAlignedOffsetX(width);
        int offsetY = clamp(pendingTeleportOffsetY, 0, Math.max(0, height - 1));
        return new TilePos(bounds.minX + offsetX, bounds.minY + offsetY);
    }

    private boolean isLabInteriorEntrance(TeleportDestination destination) {
        return MAP_LAB.equals(destination.mapPath)
                && "TP_SORTIE_LABO".equals(destination.arrivalLayerName);
    }

    private TilePos applyLabEntranceOffset(TeleportDestination destination) {
        int offsetX = clamp(pendingTeleportOffsetX, 0, 1);
        return new TilePos(destination.spawnX + offsetX, destination.spawnY);
    }

    private void stepAwayFromTeleport(String arrivalLayerName) {
        int[][] layer = arrivalLayerName != null ? teleportLayers.get(arrivalLayerName) : null;
        int currentX = (int) Math.round(playerTileX);
        int currentY = (int) Math.round(playerTileY);
        if (layer != null && !isTileInLayer(layer, currentX, currentY)) {
            return;
        }

        boolean hasArrivalLayer = layer != null;
        Point2D primaryDir = hasArrivalLayer ? oppositeDirection(teleportEntryDirection) : teleportEntryDirection;
        Point2D secondaryDir = hasArrivalLayer ? teleportEntryDirection : oppositeDirection(teleportEntryDirection);

        Point2D[] preferred = {
                primaryDir,
                secondaryDir,
                DIR_UP,
                DIR_DOWN,
                DIR_LEFT,
                DIR_RIGHT
        };
        Set<Point2D> tried = new HashSet<>();
        for (Point2D dir : preferred) {
            if (dir == null || tried.contains(dir)) continue;
            tried.add(dir);
            int targetX = currentX + (int) dir.getX();
            int targetY = currentY + (int) dir.getY();
            if (isWalkableTile(targetX, targetY) && !isTileInLayer(layer, targetX, targetY)) {
                setPlayerPosition(targetX, targetY);
                lastMoveDirection = dir;
                return;
            }
        }
    }

    private boolean isTileInLayer(int[][] layer, int x, int y) {
        if (layer == null || layer.length == 0) {
            return false;
        }
        int width = layer[0].length;
        if (width == 0) {
            return false;
        }
        if (y < 0 || y >= layer.length || x < 0 || x >= width) {
            return false;
        }
        return layer[y][x] != 0;
    }

    private void captureTeleportEntryState(String layerName) {
        teleportEntryDirection = lastMoveDirection;
        pendingTeleportOffsetX = 0;
        pendingTeleportOffsetY = 0;
        pendingTeleportCoordIndex = -1;
        pendingTeleportLayerSize = 0;
        int[][] layer = teleportLayers.get(layerName);
        if (layer == null) {
            return;
        }
        int tileX = (int) Math.round(playerTileX);
        int tileY = (int) Math.round(playerTileY);
        List<TilePos> coords = collectLayerPositions(layer);
        pendingTeleportLayerSize = coords.size();
        if (!coords.isEmpty()) {
            for (int i = 0; i < coords.size(); i++) {
                TilePos pos = coords.get(i);
                if (pos.x == tileX && pos.y == tileY) {
                    pendingTeleportCoordIndex = i;
                    break;
                }
            }
        }
        LayerBounds bounds = computeLayerBounds(layer);
        if (bounds == null) {
            return;
        }
        pendingTeleportLayerWidth = bounds.getWidth();
        pendingTeleportOffsetX = clamp(tileX - bounds.minX, 0, Math.max(0, bounds.getWidth() - 1));
        pendingTeleportOffsetY = clamp(tileY - bounds.minY, 0, Math.max(0, bounds.getHeight() - 1));
    }

    private LayerBounds computeLayerBounds(int[][] layer) {
        if (layer == null) return null;
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        boolean found = false;
        for (int y = 0; y < layer.length; y++) {
            for (int x = 0; x < layer[y].length; x++) {
                if (layer[y][x] == 0) continue;
                found = true;
                if (x < minX) minX = x;
                if (x > maxX) maxX = x;
                if (y < minY) minY = y;
                if (y > maxY) maxY = y;
            }
        }
        if (!found) return null;
        return new LayerBounds(minX, maxX, minY, maxY);
    }

    private List<TilePos> collectLayerPositions(int[][] layer) {
        List<TilePos> coords = new ArrayList<>();
        if (layer == null) {
            return coords;
        }
        for (int y = 0; y < layer.length; y++) {
            int[] row = layer[y];
            if (row == null) continue;
            for (int x = 0; x < row.length; x++) {
                if (row[x] != 0) {
                    coords.add(new TilePos(x, y));
                }
            }
        }
        return coords;
    }

    private int computeAlignedOffsetX(int targetWidth) {
        if (targetWidth <= 1 || pendingTeleportLayerWidth <= 1) {
            return 0;
        }
        double ratio = (double) pendingTeleportOffsetX / (pendingTeleportLayerWidth - 1);
        int target = (int) Math.round(ratio * (targetWidth - 1));
        return clamp(target, 0, Math.max(0, targetWidth - 1));
    }

    private Point2D oppositeDirection(Point2D dir) {
        if (dir == DIR_UP) return DIR_DOWN;
        if (dir == DIR_DOWN) return DIR_UP;
        if (dir == DIR_LEFT) return DIR_RIGHT;
        if (dir == DIR_RIGHT) return DIR_LEFT;
        if (dir == null) return null;
        return new Point2D(-dir.getX(), -dir.getY());
    }

    private int clamp(int value, int min, int max) {
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }

    private static final class LayerBounds {
        final int minX;
        final int maxX;
        final int minY;
        final int maxY;

        LayerBounds(int minX, int maxX, int minY, int maxY) {
            this.minX = minX;
            this.maxX = maxX;
            this.minY = minY;
            this.maxY = maxY;
        }

        int getWidth() {
            return (maxX - minX) + 1;
        }

        int getHeight() {
            return (maxY - minY) + 1;
        }
    }

    private static final class TilePos {
        final int x;
        final int y;

        TilePos(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    private boolean handleTransition(double dt) {
        if (transitionPhase == TransitionPhase.NONE) {
            return false;
        }
        transitionTimer += dt;
        switch (transitionPhase) {
            case CLOSING: {
                double progress = Math.min(1.0, transitionTimer / TRANSITION_CLOSE_DURATION);
                transitionAmount = progress;
                if (progress >= 1.0) {
                    performTeleport(pendingTeleport);
                    transitionPhase = TransitionPhase.HOLD;
                    transitionTimer = 0.0;
                }
                break;
            }
            case HOLD: {
                transitionAmount = 1.0;
                if (transitionTimer >= TRANSITION_HOLD_DURATION) {
                    transitionPhase = TransitionPhase.OPENING;
                    transitionTimer = 0.0;
                }
                break;
            }
            case OPENING: {
                double progress = Math.min(1.0, transitionTimer / TRANSITION_OPEN_DURATION);
                transitionAmount = 1.0 - progress;
                if (progress >= 1.0) {
                    transitionPhase = TransitionPhase.NONE;
                    transitionTimer = 0.0;
                    transitionAmount = 0.0;
                    if (pendingBannerText != null) {
                        displayBannerNow(pendingBannerText);
                        pendingBannerText = null;
                    }
                }
                break;
            }
            default:
                break;
        }
        return true;
    }

    private boolean isCollisionLayer(JsonObject layerObj) {
        String layerName = layerObj.has("name") ? layerObj.get("name").getAsString() : "";
        String normalized = layerName.replaceAll("\\s+", "").toLowerCase(Locale.ROOT);
        if (normalized.contains("collision") || normalized.contains("colision")) {
            return true;
        }
        if (layerObj.has("properties")) {
            JsonArray props = layerObj.getAsJsonArray("properties");
            if (props != null) {
                for (JsonElement element : props) {
                    JsonObject prop = element.getAsJsonObject();
                    String propName = prop.has("name") ? prop.get("name").getAsString() : "";
                    if ("collision".equalsIgnoreCase(propName) || "isCollision".equalsIgnoreCase(propName)) {
                        if (prop.has("value") && prop.get("value").getAsBoolean()) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private boolean isOverlayLayer(JsonObject layerObj) {
        Boolean propertyOverride = readBooleanLayerProperty(layerObj, "overlay", "overplayer");
        if (propertyOverride != null) {
            return propertyOverride;
        }
        String normalized = normalizeLayerName(layerObj);
        if (currentMapPath != null && currentMapPath.contains("Rheine")) {
            if (normalized.contains("batiment") || normalized.contains("batiments")
                    || normalized.contains("vegetation") || normalized.contains("deco")) {
                return true;
            }
        }
        Set<String> forced = FORCE_OVERLAY_LAYER_NAMES.get(currentMapPath);
        if (FORCE_BASE_LAYER_NAMES.contains(normalized)) {
            return false;
        }
        if (forced != null && forced.contains(normalized)) {
            return true;
        }
        for (String keyword : OVERLAY_KEYWORDS) {
            if (normalized.contains(keyword)) return true;
        }
        return false;
    }

    private static Map<String, Set<Integer>> buildUnderPlayerTileMap() {
        Map<String, Set<Integer>> map = new HashMap<>();
        map.put(normalizeTilesetId("Intérieur.tsx"), setOf(47, 48, 61, 62, 75, 76));
        return map;
    }

    private static Map<String, Set<String>> buildForceOverlayMap() {
        Map<String, Set<String>> map = new HashMap<>();
        map.put(MAP_ROUTE, stringSet(
                "vegetation", "vegetationdeco", "neige", "decor", "objets", "objet"
        ));
        map.put(MAP_CAVE, stringSet(
                "entrercave", "entrercavepassage", "entrergrotte", "entrergrottepassage"
        ));
        map.put(MAP_EPITOWN, stringSet(
                "entrergrotte", "entrergrottepassage"
        ));
        return map;
    }

    private static Set<Integer> setOf(int... values) {
        Set<Integer> set = new HashSet<>();
        for (int value : values) {
            set.add(value);
        }
        return set;
    }

    private static Set<String> stringSet(String... values) {
        Set<String> set = new HashSet<>();
        if (values == null) return set;
        for (String value : values) {
            if (value != null) {
                set.add(value.toLowerCase(Locale.ROOT));
            }
        }
        return set;
    }

    private static String normalizeTilesetId(String raw) {
        if (raw == null) return "";
        return raw.replace("\\", "/").toLowerCase(Locale.ROOT);
    }

    private boolean isTeleportLayer(JsonObject layerObj) {
        if (layerObj.has("properties")) {
            JsonArray props = layerObj.getAsJsonArray("properties");
            if (props != null) {
                for (JsonElement element : props) {
                    JsonObject prop = element.getAsJsonObject();
                    String propName = prop.has("name") ? prop.get("name").getAsString() : "";
                    if ("teleport".equalsIgnoreCase(propName) && prop.has("value") && prop.get("value").getAsBoolean()) {
                        return true;
                    }
                }
            }
        }
        if (layerObj == null || !layerObj.has("name")) {
            return false;
        }
        String ascii = Normalizer.normalize(layerObj.get("name").getAsString(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        String lowered = ascii.toLowerCase(Locale.ROOT);
        return lowered.contains("tp_");
    }

    private static String normalizeLayerName(JsonObject layerObj) {
        if (layerObj == null || !layerObj.has("name")) {
            return "";
        }
        return normalizeLayerName(layerObj.get("name").getAsString());
    }

    private static String normalizeLayerName(String raw) {
        if (raw == null) return "";
        String noAccent = Normalizer.normalize(raw, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        return noAccent.replaceAll("[^a-zA-Z0-9]", "").toLowerCase(Locale.ROOT);
    }

    private Boolean readBooleanLayerProperty(JsonObject layerObj, String... names) {
        if (!layerObj.has("properties")) return null;
        JsonArray props = layerObj.getAsJsonArray("properties");
        if (props == null) return null;
        for (JsonElement element : props) {
            JsonObject prop = element.getAsJsonObject();
            String propName = prop.has("name") ? prop.get("name").getAsString() : "";
            for (String name : names) {
                if (name.equalsIgnoreCase(propName) && prop.has("value") && prop.get("value").isJsonPrimitive()) {
                    if (prop.get("value").getAsJsonPrimitive().isBoolean()) {
                        return prop.get("value").getAsBoolean();
                    }
                }
            }
        }
        return null;
    }

    private void render() {
        gc.setTransform(new Affine());
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        cameraTransform.setToIdentity();
        double camX = playerTileX * tileWidth + tileWidth / 2.0;
        double camY = playerTileY * tileHeight + tileHeight / 2.0;
        double halfViewWidth = canvas.getWidth() / (2 * ZOOM);
        double halfViewHeight = canvas.getHeight() / (2 * ZOOM);
        double translateX = snapToPixel(-(camX - halfViewWidth));
        double translateY = snapToPixel(-(camY - halfViewHeight));
        lastTranslateX = translateX;
        lastTranslateY = translateY;

        cameraTransform.appendScale(ZOOM, ZOOM);
        cameraTransform.appendTranslation(translateX, translateY);
        gc.save();
        gc.setTransform(cameraTransform);

        int visibleMinX = Math.max(0, (int) Math.floor((camX - halfViewWidth) / tileWidth) - 1);
        int visibleMaxX = Math.min(mapWidth - 1, (int) Math.ceil((camX + halfViewWidth) / tileWidth) + 1);
        int visibleMinY = Math.max(0, (int) Math.floor((camY - halfViewHeight) / tileHeight) - 1);
        int visibleMaxY = Math.min(mapHeight - 1, (int) Math.ceil((camY + halfViewHeight) / tileHeight) + 1);

        drawLayers(baseLayers, visibleMinX, visibleMaxX, visibleMinY, visibleMaxY);
        boolean forceBelowAll = currentMapPath != null && currentMapPath.contains("CentreSoins");

        drawConditionalOverlay(overlayLayers, overlayLayerNames, false, visibleMinX, visibleMaxX, visibleMinY, visibleMaxY, forceBelowAll);

        // AFFICHAGE DES PNJ (sur la couche "entité", avec le joueur)
        for (PNJ p : pnjs) {
            if (p.getCurrentMap().equals(currentMapPath)) {
                Image pnjSprite = p.getSprite();
                if (pnjSprite != null) {
                    double breath = Math.sin(worldTime * 2.4 + p.getX()) * 0.25;
                    gc.drawImage(
                        pnjSprite,
                        p.getX() * tileWidth,
                        p.getY() * tileHeight + breath,
                        tileWidth,
                        tileHeight - breath
                    );
                }
            }
        }

        double drawX = playerTileX * tileWidth;
        double drawY = playerTileY * tileHeight;
        double breath = moving ? -Math.abs(Math.sin(worldTime * 15)) * 0.6 : Math.sin(worldTime * 2.6) * 0.25;
        gc.setFill(Color.rgb(15, 38, 34, 0.23));
        gc.fillOval(drawX + 3, drawY + tileHeight - 3, tileWidth - 6, 3);
        if (playerImage != null) {
                Image frame = walkSprites[currentDirection][walkFrame];

                gc.drawImage(
                    frame,
                    0, 0, frame.getWidth(), frame.getHeight(),
                    drawX, drawY + breath,
                    tileWidth, tileHeight - breath
                );
        }

        // Ne pas redessiner au-dessus du joueur si on force tout sous le joueur (centre de soin)
        if (!forceBelowAll) {
            drawConditionalOverlay(overlayLayers, overlayLayerNames, true, visibleMinX, visibleMaxX, visibleMinY, visibleMaxY, false);
        }
        drawAmbientMotes(visibleMinX, visibleMaxX, visibleMinY, visibleMaxY);
        gc.restore();
        renderTransitionOverlay();

        updateAggroBubblePosition();
    }

    private void renderTransitionOverlay() {
        if (transitionPhase == TransitionPhase.NONE && transitionAmount <= 0.0) return;
        gc.save();
        gc.setTransform(new Affine());
        double width = canvas.getWidth();
        double height = canvas.getHeight();
        double maxRadius = Math.hypot(width, height) / 2.0;
        double radius = maxRadius * (1.0 - Math.min(1.0, transitionAmount));
        gc.setFill(Color.BLACK);
        if (radius <= 0) {
            gc.fillRect(0, 0, width, height);
        } else {
            gc.setFillRule(FillRule.EVEN_ODD);
            gc.beginPath();
            gc.rect(0, 0, width, height);
            double centerX = width / 2.0;
            double centerY = height / 2.0;
            gc.arc(centerX, centerY, radius, radius, 0, 360);
            gc.fill();
            gc.setFillRule(FillRule.NON_ZERO);
        }
        gc.restore();
    }

    private void drawLayers(List<int[][]> layers, int minX, int maxX, int minY, int maxY) {
        if (tilesets.isEmpty()) return;
        for (int[][] layer : layers) {
            for (int y = minY; y <= maxY; y++) {
                for (int x = minX; x <= maxX; x++) {
                    int gid = layer[y][x];
                    if (gid == 0) continue;
                    TilesetInfo tileset = findTilesetForGid(gid);
                    if (tileset == null || tileset.image == null || tileset.columns <= 0) continue;
                    int localId = gid - tileset.firstGid;
                    if (localId < 0) continue;
                    int sx = (localId % tileset.columns) * tileset.tileWidth;
                    int sy = (localId / tileset.columns) * tileset.tileHeight;
                    gc.drawImage(
                            tileset.image,
                            sx, sy, tileset.tileWidth, tileset.tileHeight,
                            x * tileWidth, y * tileHeight,
                            tileWidth, tileHeight);
                }
            }
        }
    }

    private void drawConditionalOverlay(List<int[][]> layers, List<String> layerNames, boolean drawAbovePlayer,
                                        int minX, int maxX, int minY, int maxY, boolean forceBelowAll) {
        if (tilesets.isEmpty()) return;
        for (int idx = 0; idx < layers.size(); idx++) {
            int[][] layer = layers.get(idx);
            String layerName = (layerNames != null && idx < layerNames.size()) ? layerNames.get(idx) : "";
            boolean isRheine = currentMapPath != null && currentMapPath.contains("Rheine");
            RheineLayerPriority rheinePrio = isRheine ? rheinePriority(layerName) : RheineLayerPriority.NONE;
            for (int y = minY; y <= maxY; y++) {
                for (int x = minX; x <= maxX; x++) {
                    int gid = layer[y][x];
                    if (gid == 0) continue;
                    TilesetInfo tileset = findTilesetForGid(gid);
                    if (tileset == null || tileset.image == null || tileset.columns <= 0) continue;
                    if (isRheine) {
                        if (rheinePrio == RheineLayerPriority.BELOW && drawAbovePlayer) continue;
                        if (rheinePrio == RheineLayerPriority.ABOVE && !drawAbovePlayer) continue;
                    }
                    boolean tileAbove = forceBelowAll ? false : shouldTileRenderAbovePlayer(tileset, gid);
                    if (isRheine) {
                        if (rheinePrio == RheineLayerPriority.BELOW) tileAbove = false; // entrées/sol/route/eau/pont : sous le joueur
                        if (rheinePrio == RheineLayerPriority.ABOVE) tileAbove = true;  // bâtiments/végétation/déco : au-dessus du joueur
                    }
                    if (tileAbove != drawAbovePlayer) continue;
                    int localId = gid - tileset.firstGid;
                    if (localId < 0) continue;
                    int sx = (localId % tileset.columns) * tileset.tileWidth;
                    int sy = (localId / tileset.columns) * tileset.tileHeight;
                    gc.drawImage(
                            tileset.image,
                            sx, sy, tileset.tileWidth, tileset.tileHeight,
                            x * tileWidth, y * tileHeight,
                            tileWidth, tileHeight);
                }
            }
        }
    }

    private boolean shouldTileRenderAbovePlayer(TilesetInfo tileset, int gid) {
        if (tileset == null) return true;
        String tilesetId = tileset.tilesetId;
        if (tilesetId == null) return true;
        Set<Integer> underIds = UNDER_PLAYER_TILE_IDS_BY_TILESET.get(tilesetId);
        if (underIds == null) {
            return true;
        }
        int localId = gid - tileset.firstGid;
        if (localId < 0) return true;
        return !underIds.contains(localId);
    }

    private boolean shouldStayUnderPlayer(String layerName) {
        if (layerName == null) return false;
        String norm = layerName.replaceAll("\\s+", "").toLowerCase(Locale.ROOT);
        return norm.equals("objet") || norm.equals("objetsurobjet") || norm.equals("soin_altermon") || norm.equals("soinaltermon");
    }

    private RheineLayerPriority rheinePriority(String layerName) {
        if (layerName == null) return RheineLayerPriority.NONE;
        String norm = layerName.replaceAll("\\s+", "").toLowerCase(Locale.ROOT);
        if (norm.startsWith("entrer")) return RheineLayerPriority.BELOW; // player above
        if (norm.contains("sol") || norm.contains("route") || norm.contains("eau") || norm.contains("pont")) {
            return RheineLayerPriority.BELOW; // player above
        }
        if (norm.contains("batiment") || norm.contains("batiments") || norm.contains("vegetation") || norm.contains("deco")) {
            return RheineLayerPriority.ABOVE;
        }
        return RheineLayerPriority.NONE;
    }

    private enum RheineLayerPriority { ABOVE, BELOW, NONE }

    private void showEndGameScreen() {
        StackPane endRoot = new StackPane();
        endRoot.setStyle("-fx-background-color: linear-gradient(to bottom, #0b0c1a, #131a2f);");

        Label title = new Label("Félicitations !");
        title.setStyle("-fx-text-fill: #f4f7ff; -fx-font-size: 36px; -fx-font-weight: bold;");

        Label subtitle = new Label("L'arène de Rheine est vaincue ! Lise t'attend en ville : les Échos du réseau restent à découvrir.");
        subtitle.setWrapText(true);
        subtitle.setMaxWidth(760);
        subtitle.setStyle("-fx-text-fill: #dbe6ff; -fx-font-size: 18px;");

        Button cont = new Button("Continuer à explorer");
        cont.setStyle("-fx-font-size: 16px; -fx-padding: 10 18; -fx-background-radius: 10;");
        cont.setOnAction(e -> {
            stage.setScene(this);
            StackPane root = (StackPane) getRoot();
            root.requestFocus();
        });

        VBox box = new VBox(12, title, subtitle, cont);
        box.setAlignment(Pos.CENTER);
        endRoot.getChildren().add(box);
        Scene endScene = new Scene(endRoot, stage.getWidth(), stage.getHeight());
        stage.setScene(endScene);
        stage.setFullScreen(true);
    }

    private TilesetInfo findTilesetForGid(int gid) {
        TilesetInfo candidate = null;
        for (TilesetInfo info : tilesets) {
            if (info.contains(gid)) {
                candidate = info;
            }
        }
        if (candidate != null) {
            return candidate;
        }
        // fallback to the last tileset whose first gid is less than gid
        TilesetInfo best = null;
        for (TilesetInfo info : tilesets) {
            if (gid >= info.firstGid) {
                if (best == null || info.firstGid > best.firstGid) {
                    best = info;
                }
            }
        }
        return best;
    }

    private void initBanner(StackPane root) {
        bannerPane = new StackPane();
        bannerPane.setVisible(false);
        bannerPane.setMouseTransparent(true);
        bannerPane.setStyle("""
            -fx-background-color: linear-gradient(to right, rgba(0,180,200,0.82), rgba(0,220,240,0.72));
            -fx-padding: 10 18;
            -fx-background-radius: 14;
            -fx-border-radius: 14;
            -fx-border-color: rgba(255,255,255,0.22);
            -fx-border-width: 1.5;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 12, 0.15, 0, 2);
        """);

        bannerLabel = new Label();
        bannerLabel.setStyle("""
            -fx-text-fill: #e8faff;
            -fx-font-size: 20;
            -fx-font-weight: bold;
        """);

        bannerPane.getChildren().add(bannerLabel);
        bannerPane.setPrefWidth(380);
        bannerPane.setMaxWidth(420);
        bannerPane.setMinWidth(220);
        bannerPane.setPrefHeight(54);
        bannerPane.setMaxHeight(60);
        bannerPane.setMinHeight(44);
        bannerPane.setPickOnBounds(false);
        StackPane.setAlignment(bannerPane, Pos.BOTTOM_CENTER);
        StackPane.setMargin(bannerPane, new Insets(0, 0, 14, 0));

        root.getChildren().add(bannerPane);
    }

    private void showLocationBanner(String text) {
        if (text == null || text.isBlank() || bannerPane == null || bannerLabel == null) return;
        if (transitionPhase != TransitionPhase.NONE) {
            pendingBannerText = text;
            return;
        }
        displayBannerNow(text);
    }

    private void displayBannerNow(String text) {
        bannerLabel.setText(text);
        bannerPane.setOpacity(0.0);
        bannerPane.setVisible(true);
        if (bannerTimer != null) bannerTimer.stop();
        bannerTimer = new Timeline(
                new KeyFrame(Duration.ZERO, new javafx.animation.KeyValue(bannerPane.opacityProperty(), 0.0)),
                new KeyFrame(Duration.seconds(0.25), new javafx.animation.KeyValue(bannerPane.opacityProperty(), 1.0)),
                new KeyFrame(Duration.seconds(3.0), new javafx.animation.KeyValue(bannerPane.opacityProperty(), 1.0)),
                new KeyFrame(Duration.seconds(3.5), e -> bannerPane.setVisible(false), new javafx.animation.KeyValue(bannerPane.opacityProperty(), 0.0))
        );
        bannerTimer.play();
    }

    private String locationNameForMap(String mapPath) {
        if (mapPath == null) return null;
        if (mapPath.contains("Maison") || mapPath.contains("House") || mapPath.contains("Labo") || mapPath.contains("Market") || mapPath.contains("Centre")) {
            return null; // pas de bandeau en intérieur/bâtiments
        }
        if (mapPath.contains("Epitown")) return "Epitown";
        if (mapPath.contains("RouteDuGit")) return "Route du Git";
        if (mapPath.contains("Rheine")) return "Rheine";
        if (mapPath.contains("CAVE")) return "Chiapa Cave";
        if (mapPath.contains("PortBoucle")) return "Port Boucle · Le chant des marées";
        if (mapPath.contains("BoisMemoire")) return "Bois de la Mémoire · Les racines du réseau";
        if (mapPath.contains("Clairval")) return "Clairval · La cité des archives";
        return null;
    }

    private double snapToPixel(double value) {
        return Math.round(value * ZOOM) / ZOOM;
    }

    private int getTileIdAt(int x, int y) {
        if (baseLayers.isEmpty()) return 0;
        if (y < 0 || y >= mapHeight || x < 0 || x >= mapWidth) return 0;
        return baseLayers.get(0)[y][x];
    }

private int getAnyTileIdAt(int x, int y) {
    if (x < 0 || y < 0 || x >= mapWidth || y >= mapHeight) return 0;

    for (int[][] layer : overlayLayers) {
        int gid = layer[y][x];
        System.out.println("DEBUG overlay: (" + x + "," + y + ") = " + gid);
        if (gid != 0) return gid;
    }

    for (int[][] layer : baseLayers) {
        int gid = layer[y][x];
        System.out.println("DEBUG base: (" + x + "," + y + ") = " + gid);
        if (gid != 0) return gid;
    }

    return 0;
}


    private String getCurrentMapName() {
        if (currentMapPath.contains("CAVE")) return "CAVE";
        if (currentMapPath.contains("Epitown")) return "Epitown";
        if (currentMapPath.contains("RouteDuGit")) return "RouteDuGit";
        return currentMapPath;
    }

    private void startBattle(AlterMonCreature wild) {
        startBattle(List.of(wild));
    }

    private void startBattle(List<AlterMonCreature> enemyTeam) {
        if (player == null || player.getTeam().isEmpty()) {
            System.out.println("Impossible de lancer un combat: l'équipe est vide.");
            return;
        }
        AlterMonCreature firstEnemy = enemyTeam == null || enemyTeam.isEmpty() ? null : enemyTeam.stream().filter(Objects::nonNull).findFirst().orElse(null);
        if (firstEnemy == null) {
            System.out.println("Pas d'ennemi pour ce combat.");
            return;
        }
        AlterMonCreature playerMon = player.getTeam().stream()
                .filter(m -> m != null && !m.isKO())
                .findFirst()
                .orElse(null);
        if (playerMon == null) {
            System.out.println("Tous les Altermon du joueur sont KO, combat annulé.");
            return;
        }
        System.out.println("COMBAT ! " + firstEnemy.getName());
        captureBattleReturnState();

        bossBattleActive = MAP_RENNES_AHR.equals(currentMapPath);
        boolean trainerBattle = pnjWhoAttacked != null;
        enemyTeam.stream().filter(Objects::nonNull).forEach(mon -> player.getAdventure().observe(mon.getName()));
        if (trainerBattle) enemyTeam.stream().filter(Objects::nonNull).forEach(mon -> mon.setCurrentHp(mon.getMaxHp()));
        BattleScene battleScene = new BattleScene(this::handleBattleOutcome, player, playerMon, enemyTeam, trainerBattle);
        InputManager.clearKeys();
        stage.setScene(battleScene);
        stage.setFullScreen(true);
        stage.sizeToScene();
    }

    private void captureBattleReturnState() {
        battleReturnMapPath = currentMapPath;
        battleReturnTileX = (int) Math.round(playerTileX);
        battleReturnTileY = (int) Math.round(playerTileY);
    }

    private void handleBattleOutcome(BattleOutcome outcome) {
        if (stage != null) {
            stage.setScene(this);
        }
        InputManager.clearKeys();
        StackPane root = (StackPane) getRoot();
        root.requestFocus();
        BattleOutcome result = outcome == null ? BattleOutcome.IN_PROGRESS : outcome;
        if (result == BattleOutcome.DEFEAT) {
            respawnPlayerAtLastHeal();
        } else {
            restorePlayerAfterBattle();
        }
        // --- Marquer le PNJ comme non agressif après victoire ---
        if (result == BattleOutcome.VICTORY && pnjWhoAttacked != null) {
            String reward = player.getAdventure().victory(player, pnjWhoAttacked.getName());
            pnjWhoAttacked.setAggressive(false);
            System.out.println(pnjWhoAttacked.getName() + " n'est plus agressif !");
            
            // Sauvegarde immédiate
            SaveSystem.saveGame();
            if (!reward.isEmpty()) showMessage(reward);
        }
        player.getAdventure().updateCollection(player);
        refreshObjective();
        if (result == BattleOutcome.VICTORY && bossBattleActive) {
            bossBattleActive = false;
            pnjWhoAttacked = null;
            battleReturnMapPath = null;
            showEndGameScreen();
            return;
        }
        pnjWhoAttacked = null;

        battleReturnMapPath = null;
        System.out.println("Retour dans l'Overworld");
    }

    private void restorePlayerAfterBattle() {
        if (battleReturnMapPath == null) return;
        if (!battleReturnMapPath.equals(currentMapPath)) {
            loadMap(battleReturnMapPath);
        }
        setPlayerPosition(battleReturnTileX, battleReturnTileY);
        if (player != null) {
            player.setCurrentMap(currentMapPath);
        }
    }

    private void respawnPlayerAtLastHeal() {
        if (player != null) {
            lastHealMapPath = player.getLastHealMap();
            lastHealTileX = player.getLastHealX();
            lastHealTileY = player.getLastHealY();
        }
        String destMap = lastHealMapPath != null ? lastHealMapPath : MAP_PLAYER_HOUSE;
        int tx = lastHealTileX > 0 ? lastHealTileX : PLAYER_HOME_RESPAWN_X;
        int ty = lastHealTileY > 0 ? lastHealTileY : PLAYER_HOME_RESPAWN_Y;
        loadMap(destMap);
        setPlayerPosition(tx, ty);
        if (player != null) {
            player.setCurrentMap(destMap);
            healPlayerTeam();
        }
        checkRivalIntroTrigger();
    }

    private void healPlayerTeam() {
        if (player == null || player.getTeam() == null) return;
        for (entities.AlterMonCreature mon : player.getTeam()) {
            if (mon == null) continue;
            mon.setCurrentHp(mon.getMaxHp());
        }
    }

    private void handleInteractInput() {
        if (moving || transitionPhase != TransitionPhase.NONE || gameMenu.isVisible()) return;
        if (pendingAggroPNJ != null) {
            advanceAggroDialogueOrBattle();
            return;
        }
        checkInteraction();
    }

    private int getGrassTileIdAt(int x, int y) {
        if (grassLayer == null) return 0;
        if (x < 0 || y < 0 || x >= mapWidth || y >= mapHeight) return 0;
        return grassLayer[y][x];
    }

    // -----------------------
    //  INTERACTION AVEC PNJ
    // -----------------------
private void checkInteraction() {
    if (dialogueActive && currentPNJ == null) {
        dialogueActive = false;
        dialogueLabel.setVisible(false);
        return;
    }

    // Si on vient de finir le dialogue final → fermer proprement
    if (!dialogueActive && dialogueLabel.isVisible()) {
        dialogueLabel.setVisible(false);
        return;
    }

    // Si un dialogue est actif → on avance dans le dialogue
    if (dialogueActive && currentPNJ != null) {
        currentPNJ.interact(player);   // avance dans la liste
        updateDialogueText();
        return;
    }

    // Détecter la case devant le joueur
    int x = (int) playerTileX;
    int y = (int) playerTileY;

    int dx = 0, dy = 0;
    switch (currentDirection) {
        case 0: dy = -1; break; // UP
        case 1: dy = 1; break;  // DOWN
        case 2: dx = -1; break; // LEFT
        case 3: dx = 1; break;  // RIGHT
    }

    int frontX = x + dx;
    int frontY = y + dy;
    int twoAheadX = x + 2 * dx;
    int twoAheadY = y + 2 * dy;

    // Vérifier PNJ juste devant
    PNJ target = findPNJAt(frontX, frontY);
    if (target != null) {
        if (target.getName().startsWith("Soigneuse ") || target.getName().startsWith("Soigneur ")) {
            healPlayerTeam();
            player.setLastHealLocation(currentMapPath, player.getTileX(), player.getTileY());
            SaveSystem.saveGame();
            showMessage(target.getName() + " : Ton équipe est en pleine forme. Tu reviendras ici en cas de défaite. Bon voyage !");
            return;
        }
        if ("Cartographe Lise".equals(target.getName())) {
            player.getAdventure().beginEchoes(); refreshObjective(); SaveSystem.saveGame();
        }
        if (AdventureProgress.isEchoTrainer(target.getName())) {
            if (player.getAdventure().hasDefeated(target.getName())) {
                showMessage(target.getName() + " : Merci d'avoir écouté nos Altermons. " + player.getAdventure().objective());
                return;
            }
            if (!player.getAdventure().canChallenge(target.getName())) {
                showMessage(target.getName() + " : Chaque Écho mène au suivant. " + player.getAdventure().objective());
                return;
            }
            if (player.getTeam().stream().noneMatch(mon -> mon != null && !mon.isKO())) {
                showMessage("Il te faut un Altermon en forme. Visite le laboratoire ou un soigneur."); return;
            }
        }
        if (isProfessor(target) && (player == null || player.getStarter() == null)) {
            openStarterSelectionFromLab();
            return;
        }
        if (isRival(target)) {
            if (player == null || player.getStarter() == null) {
                teleportToProfessorLab();
                return;
            }
            pendingRivalTeleport = false;
            pendingRivalBattle = !player.getAdventure().hasDefeated(target.getName());
        } else {
            pendingRivalTeleport = false;
            pendingRivalBattle = false;
        }
        if (target.isMerchant()) {
            MerchantUI.open(player, target.getName());
            return;
        }

        currentPNJ = target;
        dialogueActive = true;

        target.interact(player); // première ligne
        updateDialogueText();
        return;
    }

    // Vérifier PNJ à deux cases (pour interagir à travers un comptoir)
    PNJ distant = findPNJAt(twoAheadX, twoAheadY);
    if (distant != null && distant.isMerchant()) {
        MerchantUI.open(player, distant.getName());
        return;
    }

    int tileId = getAnyTileIdAt(frontX, frontY);
    System.out.println("DEBUG ANY tile at: " + frontX + "," + frontY + " = " + tileId);

    // Machine de soin
    if (tileId == 51 && !isEchoMap()) {
        healPlayerTeam();
        lastHealMapPath = currentMapPath;
        lastHealTileX = (int) Math.round(playerTileX);
        lastHealTileY = (int) Math.round(playerTileY);
        if (player != null) player.setLastHealLocation(lastHealMapPath, lastHealTileX, lastHealTileY);
        displayBannerNow("Vos Altermon ont été soignés !");
        return;
    }

    // PC Stockage
    if ((tileId == 15 || tileId == 29 || tileId == 43) && !isEchoMap()) {
        systems.StorageUI.open(player);
        return;
    }

}

    private void updateDialogueText() {
        if (currentPNJ == null) return;

        List<String> lines = currentPNJ.getDialogues();
        int index = currentPNJ.getDialogueIndex();

        // Si on revient à 0 → fin du dialogue
        if (index == 0) {
            if (AdventureProgress.isEchoTrainer(currentPNJ.getName()) && player.getAdventure().canChallenge(currentPNJ.getName())) {
                PNJ trainer = currentPNJ;
                currentPNJ = null; dialogueActive = false; dialogueLabel.setVisible(false);
                pnjWhoAttacked = trainer; startBattle(trainer.getTeam()); return;
            }
            // AFFICHER le message final une dernière fois
            dialogueLabel.setText(
                currentPNJ.getName() + " : " + currentPNJ.getCurrentDialogueLine()
            );
            dialogueLabel.setVisible(false);

            // Et fermer APRÈS (au prochain E)
            dialogueActive = false;
            if (currentPNJ == rivalIntroPNJ && player != null) {
                player.setRivalIntroDone(true);
                pnjs.remove(rivalIntroPNJ);
                rivalIntroPNJ = null;
            }
            if (currentPNJ != null && isRival(currentPNJ)) {
                if (pendingRivalTeleport) {
                    pendingRivalTeleport = false;
                    teleportToProfessorLab();
                } else if (pendingRivalBattle) {
                    pendingRivalBattle = false;
                    pnjWhoAttacked = currentPNJ;
                    startBattle(currentPNJ.getTeam());
                    currentPNJ = null;
                    return;
                }
            }
            currentPNJ = null;

            return;
        }


        // Sinon on affiche la phrase courante
        dialogueLabel.setText(
            currentPNJ.getName() + " : " + currentPNJ.getCurrentDialogueLine()
        );
        dialogueLabel.setVisible(true);
    }

    private PNJ findPNJAt(int tx, int ty) {
        for (PNJ p : pnjs) {
            if (sameMap(p.getCurrentMap(), currentMapPath) && p.getX() == tx && p.getY() == ty) {
                return p;
            }
        }
        return null;
    }

    private boolean isProfessor(PNJ p) {
        if (p == null) return false;
        String n = p.getName();
        return n != null && n.toLowerCase(Locale.ROOT).contains("antoine");
    }

    private boolean isRival(PNJ p) {
        if (p == null) return false;
        String n = p.getName();
        return n != null && (n.toLowerCase(Locale.ROOT).contains("rival") || n.toLowerCase(Locale.ROOT).contains("matteo"));
    }

    private void openStarterSelectionFromLab() {
        if (stage == null || player == null) return;
        Scene selection = StarterSelectionUI.createStarterSelectionScene(stage, player, () -> {
            stage.setScene(this);
            stage.setFullScreen(true);
            stage.setResizable(true);
            stage.sizeToScene();
            StackPane root = (StackPane) getRoot();
            root.requestFocus();
            InputManager.clearKeys();
            dialogueActive = false;
            currentPNJ = null;
        });
        stage.setScene(selection);
        stage.setFullScreen(true);
        stage.setResizable(true);
        stage.sizeToScene();
    }

    private void teleportToProfessorLab() {
        loadMap(MAP_LAB);
        setPlayerPosition(5, 6);
        if (player != null) {
            player.setCurrentMap(MAP_LAB);
        }
        StackPane root = (StackPane) getRoot();
        root.requestFocus();
        InputManager.clearKeys();
    }

    private void checkRivalIntroTrigger() {
        if (player == null) return;
        if (player.isRivalIntroDone()) return;
        if (!sameMap(currentMapPath, MAP_EPITOWN)) return;
        if (previousMapPath == null || sameMap(previousMapPath, currentMapPath)) return;
        if (!sameMap(previousMapPath, MAP_PLAYER_HOUSE)) return;

        rivalIntroPNJ = new PNJ("Rival", 10, 14, List.of(
            "Hé, tu sors enfin ?",
            "Le Professeur Antoine t'attend au labo.",
            "Arrive vite, j'ai déjà choisi mon Altermon !"
        ), currentMapPath, "/images/pnj/matteo_up_0.png");
        pnjs.add(rivalIntroPNJ);

        currentPNJ = rivalIntroPNJ;
        dialogueActive = true;
        currentPNJ.interact(player);
        updateDialogueText();
    }

    private boolean sameMap(String a, String b) {
        if (a == null || b == null) return false;
        String na = a.replace("\\", "/").trim().toLowerCase(Locale.ROOT);
        String nb = b.replace("\\", "/").trim().toLowerCase(Locale.ROOT);
        return na.equals(nb);
    }

    private void showAggroDialogueLine() {
        if (pendingAggroPNJ == null) return;
        String msg;
        var lines = pendingAggroPNJ.getDialogues();
        if (lines != null && pendingAggroDialogueIndex < lines.size()) {
            msg = pendingAggroPNJ.getName() + " : " + lines.get(pendingAggroDialogueIndex);
        } else {
            msg = pendingAggroPNJ.getName() + " veut se battre !";
        }
        aggroLabel.setText(msg);
        aggroLabel.setVisible(true);
        updateAggroBubblePosition();
    }

    private void hideAggroMessage() {
        aggroLabel.setVisible(false);
    }

    private void updateAggroBubblePosition() {
        if (pendingAggroPNJ == null || !aggroLabel.isVisible()) return;
        double worldX = pendingAggroPNJ.getX() * tileWidth + tileWidth / 2.0;
        double worldY = pendingAggroPNJ.getY() * tileHeight - 4;
        double screenX = (worldX + lastTranslateX) * ZOOM;
        double screenY = (worldY + lastTranslateY) * ZOOM;
        aggroLabel.setTranslateX(screenX - aggroLabel.getWidth() / 2.0);
        aggroLabel.setTranslateY(screenY - aggroLabel.getHeight());
    }

    private void launchAggroBattle() {
        if (pendingAggroPNJ == null) return;
        PNJ p = pendingAggroPNJ;
        pendingAggroPNJ = null;
        pendingAggroDialogueIndex = 0;
        hideAggroMessage();
        pnjWhoAttacked = p;
        startBattle(p.getTeam());
    }

    private void advanceAggroDialogueOrBattle() {
        if (pendingAggroPNJ == null) return;
        var lines = pendingAggroPNJ.getDialogues();
        if (lines != null && pendingAggroDialogueIndex + 1 < lines.size()) {
            pendingAggroDialogueIndex++;
            showAggroDialogueLine();
            return;
        }
        launchAggroBattle();
    }
        // -----------------------
        //  MENU ÉQUIPE & SAC
        // -----------------------
        private void showAltermons() {
            if (dialogueActive || pendingAggroPNJ != null || moving || transitionPhase != TransitionPhase.NONE) return;
            if (player == null) {
                System.out.println("Pas de joueur → impossible d'afficher l'équipe.");
                return;
            }

            TeamScene teamScene = new TeamScene(stage, player, () -> {
                // Callback de fermeture : on revient sur l'Overworld
                stage.setScene(this);
                StackPane root = (StackPane) getRoot();
                root.requestFocus();
                InputManager.clearKeys();
            });

            stage.setScene(teamScene);
        }

        private void showBag() {
            if (dialogueActive || pendingAggroPNJ != null || moving || transitionPhase != TransitionPhase.NONE) return;
            if (player == null) {
                System.out.println("Pas de joueur → sac indisponible.");
                return;
            }

            BagScene bagScene = new BagScene(stage, player, () -> {
                stage.setScene(this);
                StackPane root = (StackPane) getRoot();
                root.requestFocus();
                InputManager.clearKeys();
            });

            stage.setScene(bagScene);
        }
}
