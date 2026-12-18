package entities;

import java.util.ArrayList;
import java.util.List;
import items.*;
import systems.*;

public class Player extends Actor {

    // ATTRIBUTES
    protected String name;
    protected String gender;
    protected List<AlterMonCreature> team;
    protected AlterMonCreature starter;
    protected transient List<Item> bag;
    protected int tileX;
    protected int tileY;
    protected String currentMap;
    private boolean starterKitGiven = false;
    private String lastHealMap;
    private int lastHealX;
    private int lastHealY;
    private boolean rivalIntroDone = false;
    private systems.AdventureProgress adventure;

    /** Lazy initialization also supports saves made before the Echoes expansion. */
    public systems.AdventureProgress getAdventure() {
        if (adventure == null) adventure = new systems.AdventureProgress();
        return adventure;
    }

    // CONSTRUCTORS
    public Player() {
        this.name = "";
        this.team = new ArrayList<>();
        this.bag = new ArrayList<>();
        this.lastHealMap = systems.TeleportConfig.MAP_PLAYER_HOUSE;
        this.lastHealX = 4;
        this.lastHealY = 8;
        grantStarterKit();
    }

    public Player(String name, int tileX, int tileY) {
        this.name = name;
        this.team = new ArrayList<>();
        this.bag = new ArrayList<>();
        this.tileX = tileX;
        this.tileY = tileY;
        this.x = CoordinateSystem.toPixel(tileX);
        this.y = CoordinateSystem.toPixel(tileY);
        this.lastHealMap = systems.TeleportConfig.MAP_PLAYER_HOUSE;
        this.lastHealX = 4;
        this.lastHealY = 8;
        grantStarterKit();
    }

    // GETTERS
    public String getName() { return this.name; }
    public String getGender() { return this.gender; }
    public AlterMonCreature getStarter() { return this.starter; }
    public List<AlterMonCreature> getTeam() { return this.team; }
    public int getTileX() { return this.tileX; }
    public int getTileY() { return this.tileY; }
    public String getCurrentMap(){ return currentMap;}
    public List<Item> getBag(){ if (bag == null) bag = new ArrayList<>(); return this.bag;}
    public String getLastHealMap() { return lastHealMap; }
    public int getLastHealX() { return lastHealX; }
    public int getLastHealY() { return lastHealY; }
    public boolean isRivalIntroDone() { return rivalIntroDone; }

    // SETTERS
    public void setName(String name) { this.name = name; }
    public void setGender(String gender) { this.gender = gender; }

    public void setStarter(AlterMonCreature starter) {
        this.starter = starter;
        if (starter == null) return;
        if (team.contains(starter)) return;
        if (team.size() >= 6) {
            System.out.println("Équipe pleine (6). Impossible d'ajouter " + starter.getName());
            return;
        }
        team.add(starter);
    }

    public void addAlterMon(AlterMonCreature altermon) {
        if (altermon == null) return;
        if (team.size() >= 6) {
            System.out.println("Équipe pleine (6). Impossible d'ajouter " + altermon.getName());
            return;
        }
        team.add(altermon);
    }

    public void setTilePosition(int tileX, int tileY) {
        this.tileX = tileX;
        this.tileY = tileY;
        this.x = CoordinateSystem.toPixel(tileX);
        this.y = CoordinateSystem.toPixel(tileY);
    }

    public void setCurrentMap(String currentMap){
        this.currentMap = currentMap;
    }
    public void setLastHealLocation(String map, int x, int y) {
        this.lastHealMap = map;
        this.lastHealX = x;
        this.lastHealY = y;
    }
    public void setRivalIntroDone(boolean done) { this.rivalIntroDone = done; }

    //MOVE — avec gestion de collisions via MapManager
    public void move(Direction dir, MapManager map) {
        int nextTileX = tileX;
        int nextTileY = tileY;

        switch (dir) {
            case UP:    nextTileY--; break;
            case DOWN:  nextTileY++; break;
            case LEFT:  nextTileX--; break;
            case RIGHT: nextTileX++; break;
        }

        // Vérifie les collisions via MapManager
        if (!map.isBlocked(nextTileX, nextTileY)) {
            tileX = nextTileX;
            tileY = nextTileY;
            this.x = CoordinateSystem.toPixel(tileX);
            this.y = CoordinateSystem.toPixel(tileY);
        } else {
            System.out.println("Collision détectée !");
        }
    }

    // INTERACTION
    public String interact(Object target) {

        if (target instanceof PNJ) {
            return ((PNJ) target).interact(this);
        }

        if (target instanceof TileEvent) {
            ((TileEvent) target).trigger();
            return null; // ou un petit message si nécessaire
        }

        return this.name + " ne trouve rien à faire ici.";
    }

    // INVENTORY MANAGEMENT
    public void addItem(Item item) {
        getBag();
        if (item != null) {
            for (Item i : bag) {
                if (i.getName().equalsIgnoreCase(item.getName())) {
                    i.addQuantity(item.getQuantity() > 0 ? item.getQuantity() : 1);
                    System.out.println(name + " obtient : " + item.getName());
                    return;
                }
            }
            if (item.getQuantity() <= 0) item.setQuantity(1);
            bag.add(item);
            System.out.println(name + " obtient : " + item.getName());
        }
    }

    // TEAM MANAGEMENT
    public boolean addToTeam(AlterMonCreature mon) {
    if (team.size() < 6) {
        team.add(mon);
        return true;
    }
    StorageSystem.store(mon);
    return false;
    }


    private void grantStarterKit() {
        if (starterKitGiven) return;
        if (bag == null) bag = new ArrayList<>();
        Item fiveBalls = new GitBall(); fiveBalls.setQuantity(5);
        addItem(fiveBalls);
        Item twoCafe = new Cafe(); twoCafe.setQuantity(2);
        addItem(twoCafe);
        starterKitGiven = true;
    }

    public void useItem(int index, AlterMonCreature target) {
        if (index < 0 || index >= bag.size()) {
            System.out.println("Index d'objet invalide !");
            return;
        }
        bag.get(index).use(target);
        bag.remove(index);
    }

    public void displayBag() {
        System.out.println("\n--- Inventaire de " + name + " ---");
        if (bag.isEmpty()) {
            System.out.println("(Vide)");
        } else {
            for (int i = 0; i < bag.size(); i++) {
                System.out.println(i + " - " + bag.get(i).getName() + " : " + bag.get(i).getDescription());
            }
        }
    }

    public void removeItem(int index) {
        if (index >= 0 && index < bag.size()) bag.remove(index);
    }

    public void openMenu() {
        System.out.println("Ouverture du menu principal...");
    }

    public void capture(AlterMonCreature a) {
        System.out.println(this.name + " tente de capturer " + a.getName());
    }

    public void displayTeam() {
        System.out.println("\n--- Équipe de " + name + " ---");
        if (starter != null)
            System.out.println("Starter : " + starter.getName() + " (Type : " + starter.getType() + ")");
        for (AlterMonCreature a : team) {
            if (a != starter)
                System.out.println("- " + a.getName() + " (Type : " + a.getType() + ")");
        }
    }
}
