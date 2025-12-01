package entities;

import java.util.List;

import items.Item;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;

public class PNJ extends Actor {

    //ATTRIBUTES
    protected String name;
    protected String dialogue; 
    protected List<String> dialogues; // Liste de dialogues
    protected int dialogueIndex=0; // index du dialogue dans le cas de multidialogue
    protected String currentMap;  //Position dans le jeu
    protected List<Item> bag = null;               // Inventaire d’un marchand
    protected List<AlterMonCreature> team = null;  // Équipe d'un dresseur
    protected boolean aggressive = false;          // PNJ agressif (combat automatique)
    protected Rectangle2D aggroZone = null;        // Zone de détection
    protected String spritePath; // Chemin de chargement des sprites
    protected transient Image spriteCache; // Cache du sprite pour éviter rechargements continus


    //CONSTRUCTOR

    public PNJ (String name, int x, int y, List<String> dialogues, String currentMap, String spritPath){
        super(x, y);
        this.name = name;
        this.currentMap = currentMap;
        this.dialogues = dialogues;
        this.spritePath = spritPath;
    }

    public PNJ(PNJ other) {
        super(other.x, other.y);
        this.name = other.name;
        this.dialogues = other.dialogues;
        this.currentMap = other.currentMap;
        this.spritePath = other.spritePath;
        this.dialogueIndex = 0;
    }
    //METHODS

        //GETTER
        public String getName(){
            return this.name;
        }
        public List<String> getDialogues(){
            return this.dialogues;
        }
        public String getCurrentMap(){
            return this.currentMap;
        }

        public int getDialogueIndex() {
            return this.dialogueIndex;
        }
        public String getCurrentDialogueLine() {
        if (dialogues == null || dialogues.isEmpty()) return null;

        // Quand dialogueIndex vient juste d’être remis à 0 → on garde la dernière phrase "finale"
        if (dialogueIndex == 0) {
            return "Je n'ai plus rien à te dire, reviens me voir plus tard...";
        }

        // Sinon on affiche la phrase précédente (car interact incremente avant)
        return dialogues.get(dialogueIndex - 1);
        }

        public List<Item> getBag() { return this.bag; }

        public List<AlterMonCreature> getTeam() { return this.team; }

        public boolean isAggressive() { return this.aggressive; }

        public Rectangle2D getAggroZone() { return this.aggroZone; }

        public Image getSprite() {
            if (spriteCache != null) return spriteCache;
            if (spritePath == null) return null;
            try {
                spriteCache = new Image(getClass().getResourceAsStream(spritePath));
                if (spriteCache == null || spriteCache.isError()) {
                    spriteCache = new Image(getClass().getResourceAsStream("/images/pnj/Opponent_1.png"));
                }
                return spriteCache;
            } catch (Exception e) {
                System.out.println("Sprite PNJ introuvable : " + spritePath);
                try {
                    spriteCache = new Image(getClass().getResourceAsStream("/images/pnj/Opponent_1.png"));
                    return spriteCache;
                } catch (Exception ignored) {
                    return null;
                }
            }
        }


        public boolean isMerchant() { return bag != null && !bag.isEmpty(); }
        public boolean isTrainer() { return team != null && !team.isEmpty(); }

        //SETTER

        public void setCurrentMap(String currentMap){
            this.currentMap = currentMap;
        }
        public void setBag(List<Item> bag) { this.bag = bag; }
        public void setTeam(List<AlterMonCreature> team) { this.team = team; }
        public void setAggressive(boolean aggressive) { this.aggressive = aggressive; }
        public void setAggroZone(Rectangle2D zone) { this.aggroZone = zone; }
        public void setSpritePath(String spritePath) { this.spritePath = spritePath; this.spriteCache = null; }

        //METHODS

        @Override
        public String interact(Object target) {

            if (dialogues == null || dialogues.isEmpty()) {
                return null;
            }

            // 1) Cas : dernière phrase réelle (index == size - 1)
            if (dialogueIndex == dialogues.size() - 1) {
                String line = this.name + " : " + dialogues.get(dialogueIndex);
                dialogueIndex++; // passe à dialogues.size()
                return line;
            }

            // 2) Cas : après la dernière vraie phrase → message final
            if (dialogueIndex >= dialogues.size()) {
                dialogueIndex = 0;
                return this.name + " : Je n'ai plus rien à te dire, reviens me voir plus tard...";
            }

            // 3) Cas normal
            String line = this.name + " : " + dialogues.get(dialogueIndex);
            dialogueIndex++;
            return line;
        }

}
