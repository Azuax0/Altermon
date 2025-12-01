package systems;

import entities.Player;
import java.util.List;
import java.util.ArrayList;

public class SaveData {
    public Player player;
    public List<SavedPNJ> pnjs = new ArrayList<>();
    public List<BagItem> bag = new ArrayList<>();
    public List<entities.AlterMonCreature> storage = new ArrayList<>();
    public String lastHealMap;
    public int lastHealX;
    public int lastHealY;
    public long savedAt; // timestamp ms

    public static class SavedPNJ {
        public String name;
        public boolean aggressive;

        public SavedPNJ(String name, boolean aggressive) {
            this.name = name;
            this.aggressive = aggressive;
        }
    }

    public static class BagItem {
        public String id;
        public int quantity;

        public BagItem(String id, int quantity) {
            this.id = id;
            this.quantity = quantity;
        }
    }
}
