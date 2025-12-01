# Altermon

RPG JavaFX inspiré des combats à la Pokémon, avec exploration sur carte (Canvas), système d’équipe, inventaire, PNJ agressifs, stockage et sauvegarde multi-slots.

## Prérequis
- Java 17+
- Maven 3.8+

## Lancer le jeu
```bash
mvn clean javafx:run
```
Le jeu démarre automatiquement sur l’introduction + création de personnage, puis bascule sur l’overworld.

## Fonctionnalités principales

### Exploration
- OverworldScene (Canvas) avec collisions
- PNJ interactifs, marchands, rivaux, boss
- Téléporteurs entre cartes
- Tuiles spéciales :
  - 51 → Centre de soin (soin + respawn)
  - 15 / 29 / 43 → PC de stockage

### Combats
- Moteur complet : battle/, BattleEngine, BattleScene, BattleUI
- Combats sauvages et combats PNJ
- Équipes multi-Altermon
- Switch forcé si KO
- Respawn au dernier centre de soin utilisé

### PNJ
- PNJ agressifs via zones d’aggro (Opponents, Boss, Rival)
- PNJ marchands (GitBall, Café)
- Dialogue + bulle + aggro différée
- Gestion via JSON : resources/dialogues/*.json

### Inventaire
- Sac utilisable hors combat et en combat
- Objets variés (Café utilisable dans le menu équipe)
- Items générés via ItemFactory

### Stockage
- PC pour gérer équipe ↔ stockage
- Filtrage, swap, retrait, ajout
- Persistance dans les sauvegardes

### Sauvegardes
- 3 slots : save_slot1.json, save_slot2.json, save_slot3.json
- Sélection du slot au lancement ou création
- Création automatique des fichiers manquants
- Persistance complète (équipe, stockage, position, paramètres…)

### Paramètres
- Plein écran
- Remap des touches
- Sliders de volumes (placeholder)
- Bindings persistés dans settings.json

### Sélection du starter
- Choix au laboratoire du Pr Antoine
- Le rival choisit automatiquement l’anti-starter

### Rival
- Dialogue/aggro après le choix du starter
- Téléportation au labo si aucun starter n’a été choisi

## Commandes par défaut (remappables)

| Action | Touche |
|--------|--------|
| Déplacement | ZQSD / Flèches |
| Interaction | E ou Entrée |
| Sac | I |
| Équipe | T |
| Menu pause | Échap |
| Sauvegarde rapide | F5 |

Modifiables dans Paramètres → settings.json.

## Structure du code
```
src/main/java/
│
├─ entities/
│   ├─ Player, PNJ, AlterMonCreature, types...
│
├─ items/
│   ├─ Item, Potion, Café, GitBall, CaptureDevice...
│
├─ systems/
│   ├─ OverworldScene, OverworldInputHandler
│   ├─ KeyBindings, SettingsUI, SettingsConfig
│   ├─ GameMenuUI, BagScene, TeamScene, StorageUI
│   ├─ SaveSystem, SaveData
│   ├─ StorageSystem
│   ├─ Factories : PNJFactory, ItemFactory, StarterFactory, AttackFactory
│
├─ battle/
│   ├─ BattleEngine, BattleScene, BattleUI...
│
├─ intro/
│   ├─ CharacterIntroUI, CharacterCreationUI, StarterSelectionUI
```

### Ressources
- dialogues/*.json : PNJ, Boss, Opponents, Rival
- encounters.json : rencontres sauvages par zone
- images/pnj : sprites PNJ
- images/<Altermon>Front/Back : sprites combats

## Cartes et tuiles spéciales
| Fonction | ID |
|----------|----|
| Centre de soin | 51 |
| PC de stockage | 15 / 29 / 43 |

Les zones d’aggro PNJ sont définies dans dialogues/*.json → `aggroZone`.

## Flux de jeu
1. Intro (CharacterIntroUI)
2. Création personnage
3. Maison → PNJ maison
4. Labo du Pr Antoine → choix du starter
5. Le rival récupère l’anti-starter
6. Exploration : Epitown, Route du Git, Grotte
7. Combats sauvages + PNJ
8. Stockage/soins/inventaire
9. Sauvegarde/chargement via pause ou menu principal

## Points notables / limitations actuelles
- Pas d’audio pour l’instant
- Sliders volume non reliés à un SoundManager
- OverworldScene encore monolithique
- Quelques écrans de test encore présents (GameUI, GameTest…)

## Scripts / Tests
Compilation simple :
```bash
mvn -DskipTests compile
```

## Contributions
- Ajouter PNJ dans dialogues/*.json
- Modifier encounters.json
- Ajouter sprites PNJ dans images/pnj puis référencer dans JSON
- Ajouter mécaniques (objets, quêtes, combats…)
