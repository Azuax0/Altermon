package systems;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import entities.AltermonState;
import entities.Player;
import items.*;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class SaveSystem {


    //ATTRIBUTES
    private static final int MAX_SLOTS = 3;
    private static final String SAVE_FILE_PATTERN = "save_slot%d.json";
    private static int currentSlot = 1;
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    public record SlotSummary(int slot, boolean exists, String playerName, long savedAt) {}

    //METHODS
        
        //Sauvegarde
    public static void saveGame() { saveGame(currentSlot); }

    public static void saveGame(int slot) {
        try {
            int targetSlot = sanitizeSlot(slot);
            Player player = AltermonState.getPlayer();
            if (player == null) {
                System.out.println("Aucun joueur, impossible de sauvegarder.");
                return;
            }

            if (targetSlot <= 0) {
                targetSlot = firstAvailableSlot();
                if (targetSlot <= 0) {
                    targetSlot = MAX_SLOTS; // par défaut on écrase le dernier
                    System.out.println("Tous les slots sont pleins, écrasement du slot " + targetSlot);
                } else {
                    System.out.println("Utilisation du slot libre " + targetSlot);
                }
            }
            currentSlot = targetSlot;
            String saveFile = saveFileName(targetSlot);

            // ---- Construire l'objet complet de sauvegarde ----
            SaveData data = new SaveData();
            data.player = player;
            data.lastHealMap = player.getLastHealMap();
            data.lastHealX = player.getLastHealX();
            data.lastHealY = player.getLastHealY();
            data.savedAt = System.currentTimeMillis();
            if (player.getBag() != null) {
                for (Item it : player.getBag()){
                    data.bag.add(new SaveData.BagItem(it.getId(), it.getQuantity()));
                }
            }
            // Stockage d'Altermon
            if (systems.StorageSystem.getStored() != null) {
                data.storage.addAll(systems.StorageSystem.getStored());
            }

            // Sauvegarder seulement PNJ → aggressive
            for (entities.PNJ p : factory.PNJFactory.getLoadedPNJs())
                data.pnjs.add(new SaveData.SavedPNJ(p.getName(), p.isAggressive()));

            ensureFileExists(saveFile);

            try (FileWriter writer = new FileWriter(saveFile)) {
                gson.toJson(data, writer);
            }

            System.out.println("Sauvegarde effectuée dans le slot " + targetSlot + " (" + saveFile + ")");
        } catch (Exception e) {
            System.out.println("Erreur lors de la sauvegarde :");
            e.printStackTrace();
        }
    }

        //Chargement
    public static boolean loadGame() { return loadGame(currentSlot); }

    public static boolean loadGame(int slot) {
    try {
        int targetSlot = sanitizeSlot(slot);
        if (targetSlot <= 0) {
            targetSlot = firstExistingSlot();
            if (targetSlot <= 0) targetSlot = 1;
        }
        String saveFile = saveFileName(targetSlot);
        currentSlot = targetSlot;

        if (!Files.exists(Path.of(saveFile))) {
            System.out.println("Aucun fichier " + saveFile + " trouvé.");
            return false;
        }

        SaveData data;
        try (FileReader reader = new FileReader(saveFile)) {
            data = gson.fromJson(reader, SaveData.class);
        }

        if (data == null || data.player == null) {
            System.out.println("Fichier de sauvegarde vide ou corrompu.");
            return false;
        }

        AltermonState.setPlayer(data.player);
        data.player.setTilePosition(data.player.getTileX(), data.player.getTileY());
        if (data.lastHealMap != null) {
            data.player.setLastHealLocation(data.lastHealMap, data.lastHealX, data.lastHealY);
        }
        restoreBag(data);
        restoreStorage(data);

        // ------ Appliquer agressivité PNJ ------
        if (data.pnjs != null) {
            for (SaveData.SavedPNJ saved : data.pnjs) {
                entities.PNJ p = factory.PNJFactory.findPNJByName(saved.name);
                if (p != null) {
                    p.setAggressive(saved.aggressive);
                }
            }
        }

        System.out.println("Sauvegarde chargée depuis le slot " + targetSlot + " (" + saveFile + ")");
        return true;

    } catch (Exception e) {
        System.out.println("Erreur lors du chargement :");
        e.printStackTrace();
        return false;
    }
}

    public static boolean hasSave() { return hasSave(currentSlot); }

    public static boolean hasSave(int slot) {
        File f = new File(saveFileName(sanitizeSlotDefault(slot)));
        return f.exists() && f.length() > 10;
    }

    public static boolean hasAnySave() {
        for (int i = 1; i <= MAX_SLOTS; i++) {
            if (hasSave(i)) return true;
        }
        return false;
    }

    public static void setCurrentSlot(int slot) {
        currentSlot = sanitizeSlotDefault(slot);
    }

    public static int getCurrentSlot() { return currentSlot; }

    public static int maxSlots() { return MAX_SLOTS; }

    public static int firstAvailableSlotOrDefault() {
        int s = firstAvailableSlot();
        return s > 0 ? s : MAX_SLOTS;
    }

    public static SlotSummary getSlotSummary(int slot) {
        int s = sanitizeSlotDefault(slot);
        String file = saveFileName(s);
        if (!hasSave(s)) return new SlotSummary(s, false, "Vide", 0);
        try (FileReader reader = new FileReader(file)) {
            SaveData data = gson.fromJson(reader, SaveData.class);
            String name = data != null && data.player != null && data.player.getName() != null
                    ? data.player.getName()
                    : "Partie " + s;
            long ts = data != null ? data.savedAt : 0;
            return new SlotSummary(s, true, name, ts);
        } catch (Exception e) {
            return new SlotSummary(s, true, "Invalide", 0);
        }
    }

    private static void restoreBag(SaveData data) {
        try {
            Player p = data.player;
            if (p == null) return;
            if (p.getBag() != null) p.getBag().clear();
            if (data.bag == null) return;
            for (SaveData.BagItem entry : data.bag) {
                if (entry == null || entry.id == null) continue;
                items.Item item = factory.ItemFactory.create(entry.id);
                if (item == null) continue;
                item.setQuantity(Math.max(1, entry.quantity));
                p.addItem(item);
            }
        } catch (Exception e) {
            System.out.println("Erreur restauration sac : " + e.getMessage());
        }
    }

    private static void restoreStorage(SaveData data) {
        try {
            if (data.storage != null) {
                systems.StorageSystem.setStored(data.storage);
            }
        } catch (Exception e) {
            System.out.println("Erreur restauration stockage : " + e.getMessage());
        }
    }

    private static String saveFileName(int slot) {
        int s = sanitizeSlotDefault(slot);
        return String.format(SAVE_FILE_PATTERN, s);
    }

    private static int sanitizeSlot(int slot) {
        if (slot >= 1 && slot <= MAX_SLOTS) return slot;
        return -1;
    }

    private static int sanitizeSlotDefault(int slot) {
        int s = sanitizeSlot(slot);
        return s > 0 ? s : 1;
    }

    public static int firstAvailableSlot() {
        for (int i = 1; i <= MAX_SLOTS; i++) {
            if (!hasSave(i)) return i;
        }
        return -1;
    }

    private static int firstExistingSlot() {
        for (int i = 1; i <= MAX_SLOTS; i++) {
            if (hasSave(i)) return i;
        }
        return -1;
    }

    private static void ensureFileExists(String fileName) {
        try {
            Path p = Paths.get(fileName);
            if (p.getParent() != null) {
                Files.createDirectories(p.getParent());
            }
            if (!Files.exists(p)) {
                Files.createFile(p);
            }
        } catch (Exception e) {
            System.out.println("Impossible de créer le fichier de sauvegarde " + fileName + " : " + e.getMessage());
        }
    }
}
