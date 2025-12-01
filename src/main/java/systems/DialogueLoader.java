package systems;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import entities.PNJ;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class DialogueLoader {

    public static PNJ loadPNJ(String jsonPath) {
        try (InputStream in = DialogueLoader.class.getResourceAsStream(jsonPath)) {

            if (in == null) {
                throw new IllegalStateException("Fichier PNJ introuvable : " + jsonPath);
            }

            Gson gson = new Gson();
            JsonObject root = gson.fromJson(
                    new InputStreamReader(in, StandardCharsets.UTF_8),
                    JsonObject.class
            );

            // Lecture des champs de base
            String name = root.get("name").getAsString();
            String map = root.get("map").getAsString();
            int x = root.get("x").getAsInt();
            int y = root.get("y").getAsInt();

            // Lecture du sprite (nouveau)
            String sprite = "/images/pnj/default.png";  // sprite par défaut
            if (root.has("sprite")) {
                sprite = root.get("sprite").getAsString();
            }

            // Lecture des dialogues
            List<String> dialogues = new ArrayList<>();
            JsonArray arr = root.getAsJsonArray("dialogues");

            if (arr != null) {
                for (int i = 0; i < arr.size(); i++) {
                    dialogues.add(arr.get(i).getAsString());
                }
            }

            // Création du PNJ avec sprite
            return new PNJ(name, x, y, dialogues, map, sprite);

        } catch (Exception e) {
            throw new RuntimeException("Erreur lors du chargement du PNJ : " + jsonPath, e);
        }
    }

    public static List<PNJ> loadGenericPNJ(String jsonPath) {

        List<PNJ> result = new ArrayList<>();

        try (InputStream in = DialogueLoader.class.getResourceAsStream(jsonPath)) {

            if (in == null) {
                throw new IllegalStateException("Fichier PNJ génériques introuvable : " + jsonPath);
            }

            Gson gson = new Gson();
            JsonObject root = gson.fromJson(
                    new InputStreamReader(in, StandardCharsets.UTF_8),
                    JsonObject.class
            );

            JsonArray arr = root.getAsJsonArray("pnjs");
            if (arr == null) return result;

            for (int i = 0; i < arr.size(); i++) {
                JsonObject p = arr.get(i).getAsJsonObject();

                String name = p.get("name").getAsString();
                String map = p.get("map").getAsString();
                int x = p.get("x").getAsInt();
                int y = p.get("y").getAsInt();

                // Nouveau : sprite spécifique ou fallback
                String sprite = "/images/pnj/default.png";
                if (p.has("sprite")) {
                    sprite = p.get("sprite").getAsString();
                }

                // Dialogues
                List<String> dialogues = new ArrayList<>();
                JsonArray d = p.getAsJsonArray("dialogues");
                if (d != null) {
                    for (int j = 0; j < d.size(); j++) {
                        dialogues.add(d.get(j).getAsString());
                    }
                }

                result.add(new PNJ(name, x, y, dialogues, map, sprite));
            }

            return result;

        } catch (Exception e) {
            throw new RuntimeException("Erreur de chargement PNJ génériques : " + jsonPath, e);
        }
    }
}
