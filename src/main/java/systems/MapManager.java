package systems;

import java.io.*;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

public class MapManager {

    //ATTRIBUTES

    protected int[][] mapData;
    protected int tileWidth, tileHeight;
    protected Image tilesetImage;
    protected Set<Integer> blockedTiles = new HashSet<>(Arrays.asList(1, 2, 3, 4, 10, 11, 12));

    //CONSTRUCTOR
    
    public MapManager() {}


    //METHODS

        //GETTER

    public int getWidthInTiles()  { return mapData[0].length; }
    public int getHeightInTiles() { return mapData.length; }

        //METHODS


    // === CHARGEMENT DE LA MAP (.tmx + .tsx + .png) ===
    public Pane loadMap(String resourcePath) {
        Pane mapPane = new Pane();
        System.out.println("🧠 Tentative de chargement de la carte : " + resourcePath);

        String tmxBaseDir = baseDirOf(resourcePath); // ex: /maps/

        try (InputStream input = openResource(resourcePath)) {
            if (input == null)
                throw new IllegalArgumentException("❌ Carte introuvable dans le classpath: " + resourcePath);

            DocumentBuilder builder = secureBuilder();
            Document doc = builder.parse(input);
            doc.getDocumentElement().normalize();

            // === Infos principales ===
            Element mapElement = (Element) doc.getElementsByTagName("map").item(0);
            tileWidth = Integer.parseInt(mapElement.getAttribute("tilewidth"));
            tileHeight = Integer.parseInt(mapElement.getAttribute("tileheight"));
            int width = Integer.parseInt(mapElement.getAttribute("width"));
            int height = Integer.parseInt(mapElement.getAttribute("height"));
            mapData = new int[height][width];

            System.out.println("🧩 Dimensions TMX : " + width + "x" + height + " tuiles (" + tileWidth + "x" + tileHeight + "px chacune)");

            // === Tileset externe (.tsx) ===
            Element tilesetElement = (Element) doc.getElementsByTagName("tileset").item(0);
            String tilesetSource = tilesetElement.getAttribute("source");
            int firstGid = parseIntSafe(tilesetElement.getAttribute("firstgid"), 1);
            System.out.println("🔍 Tileset externe détecté : " + tilesetSource + " - firstgid=" + firstGid);

            String tsxResolvedPath = resolveRelative(tmxBaseDir, tilesetSource);

            try (InputStream tsxStream = openResource(tsxResolvedPath)) {
                if (tsxStream == null)
                    throw new IllegalArgumentException("❌ TSX introuvable: " + tsxResolvedPath);

                System.out.println("✅ TSX trouvé: " + tsxResolvedPath);

                Document tsxDoc = builder.parse(tsxStream);
                tsxDoc.getDocumentElement().normalize();

                Element imageElement = (Element) tsxDoc.getElementsByTagName("image").item(0);
                String imagePath = imageElement.getAttribute("source");
                System.out.println("🧩 Image du tileset (relative au TSX): " + imagePath);

                String tsxBaseDir = baseDirOf(tsxResolvedPath);
                String imageResolvedPath = resolveRelative(tsxBaseDir, imagePath);

                try (InputStream imageStream = openResource(imageResolvedPath)) {
                    if (imageStream == null)
                        throw new IllegalArgumentException("❌ Image de tileset introuvable: " + imageResolvedPath);

                    tilesetImage = new Image(imageStream);
                    if (tilesetImage.isError())
                        throw new IllegalArgumentException("❌ Erreur de chargement image: " + imageResolvedPath);

                    System.out.println("✅ Image tileset chargée: " + imageResolvedPath);
                }
            }

            // === Lecture des calques (CSV) ===
            NodeList layerList = doc.getElementsByTagName("layer");
            int tilesPerRow = (int) (tilesetImage.getWidth() / tileWidth);

            for (int i = 0; i < layerList.getLength(); i++) {
                Element layerElement = (Element) layerList.item(i);
                String layerName = layerElement.getAttribute("name");
                Element dataEl = (Element) layerElement.getElementsByTagName("data").item(0);
                String encoding = dataEl.getAttribute("encoding");
                if (encoding != null && !encoding.isBlank() && !"csv".equalsIgnoreCase(encoding)) {
                    throw new UnsupportedOperationException("❌ Encodage non supporté: " + encoding + " (utilise CSV dans Tiled)");
                }
                String data = dataEl.getTextContent().trim();
                String[] tiles = data.split(",");

                System.out.println("🗺️ Lecture du calque: " + layerName);
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        int gid = parseIntSafe(tiles[y * width + x].trim(), 0);
                        mapData[y][x] = gid;
                        if (gid == 0) continue;

                        int localId = gid - firstGid + 1;
                        if (localId <= 0) continue;

                        int tileX = (localId - 1) % tilesPerRow;
                        int tileY = (localId - 1) / tilesPerRow;

                        ImageView tile = new ImageView(tilesetImage);
                        tile.setViewport(new Rectangle2D(
                                tileX * tileWidth, tileY * tileHeight, tileWidth, tileHeight));
                        tile.setX(x * tileWidth);
                        tile.setY(y * tileHeight);
                        mapPane.getChildren().add(tile);
                    }
                }
            }

            // === Taille réelle (sans zoom) ===
            mapPane.setPrefSize(mapData[0].length * tileWidth, mapData.length * tileHeight);
            mapPane.setScaleX(1.0);
            mapPane.setScaleY(1.0);


            // Centrer dans la fenêtre
            mapPane.setTranslateX(200);
            mapPane.setTranslateY(100);

            System.out.println("✅ Map chargée avec succès : " + mapPane.getChildren().size() + " tuiles affichées.");
            System.out.println("🧱 Taille de la carte : " 
                + (mapData[0].length * tileWidth) + "x" 
                + (mapData.length * tileHeight) + " px");

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("⚠️ Erreur lors du chargement de la carte: " + resourcePath);
        }
        System.out.println("📏 Dimensions logiques map : " + mapData[0].length + "x" + mapData.length + " tuiles (" + tileWidth + "px chacune)");
        return mapPane;
    }

    // === UTILITAIRES ===

    private DocumentBuilder secureBuilder() throws Exception {
        DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
        f.setNamespaceAware(false);
        f.setExpandEntityReferences(false);
        try { f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true); } catch (Exception ignored) {}
        try { f.setFeature("http://xml.org/sax/features/external-general-entities", false); } catch (Exception ignored) {}
        try { f.setFeature("http://xml.org/sax/features/external-parameter-entities", false); } catch (Exception ignored) {}
        return f.newDocumentBuilder();
    }

    private String baseDirOf(String path) {
        String p = normalize(path);
        int idx = p.lastIndexOf('/');
        return (idx >= 0) ? p.substring(0, idx + 1) : "/";
    }

    private String resolveRelative(String baseDir, String relative) {
        String rel = normalize(relative);
        if (rel.startsWith("/")) return rel;
        Deque<String> stack = new ArrayDeque<>();
        for (String part : (baseDir + rel).split("/")) {
            if (part.isEmpty() || part.equals(".")) continue;
            if (part.equals("..")) { if (!stack.isEmpty()) stack.removeLast(); }
            else stack.addLast(part);
        }
        StringBuilder out = new StringBuilder("/");
        Iterator<String> it = stack.iterator();
        while (it.hasNext()) {
            out.append(it.next());
            if (it.hasNext()) out.append("/");
        }
        return out.toString();
    }

    private String normalize(String p) {
        if (p == null) return "/";
        p = p.replace("\\", "/").trim();
        p = p.replaceAll("(?<!:)/{2,}", "/");
        if (!p.startsWith("/")) p = "/" + p;
        return p;
    }

    private InputStream openResource(String absolutePath) {
        InputStream s = getClass().getResourceAsStream(absolutePath);
        if (s != null) return s;
        String encoded = encodePathForClasspath(absolutePath);
        if (!encoded.equals(absolutePath)) {
            s = getClass().getResourceAsStream(encoded);
            if (s != null) return s;
        }
        try {
            Enumeration<URL> roots = getClass().getClassLoader().getResources("");
            while (roots.hasMoreElements()) {
                File dir = new File(URLDecoder.decode(roots.nextElement().getFile(), StandardCharsets.UTF_8));
                File found = searchRecursive(dir, absolutePath.startsWith("/") ? absolutePath.substring(1) : absolutePath);
                if (found == null && !encoded.equals(absolutePath)) {
                    found = searchRecursive(dir, encoded.startsWith("/") ? encoded.substring(1) : encoded);
                }
                if (found != null) return new FileInputStream(found);
            }
        } catch (Exception ignored) {}
        return null;
    }

    private String encodePathForClasspath(String path) {
        path = normalize(path);
        String[] parts = path.split("/");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            String seg = parts[i];
            if (seg.isEmpty()) { sb.append("/"); continue; }
            seg = seg.replace(" ", "%20")
                     .replace("[", "%5B")
                     .replace("]", "%5D")
                     .replace("(", "%28")
                     .replace(")", "%29");
            sb.append(seg);
            if (i < parts.length - 1) sb.append("/");
        }
        return sb.toString();
    }

    private File searchRecursive(File dir, String filenameTail) {
        if (dir == null || !dir.exists()) return null;
        File[] files = dir.listFiles();
        if (files == null) return null;
        for (File f : files) {
            if (f.isDirectory()) {
                File found = searchRecursive(f, filenameTail);
                if (found != null) return found;
            } else {
                String normalized = f.getPath().replace("\\", "/");
                if (normalized.endsWith(filenameTail)) return f;
            }
        }
        return null;
    }

    private int parseIntSafe(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }

        // === Méthodes utiles ===
        public boolean isBlocked(int tileX, int tileY) {
            // Bornes en TŪILES (pas en pixels)
            int h = mapData.length;           // nombre de lignes (Y)
            int w = mapData[0].length;        // nombre de colonnes (X)

            if (tileX < 0 || tileY < 0 || tileX >= w || tileY >= h) {
                // Hors carte -> considéré bloqué
                return true;
            }

            int tileId = mapData[tileY][tileX];   // attention: [y][x]
            return blockedTiles.contains(tileId);
        }


    public int[][] getMapData() {
        return mapData;
    }


}
