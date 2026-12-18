---
name: altermon-zone-jouable
description: Construire ou ajuster la zone 3D d'Épitown dans Altermon3D en traitant ensemble chemins, volumes, collisions, commandes et cadrage.
---

# Construire une zone jouable

## Prérequis

- Godot 4.5.1, projet importable, GUT 9.5.0 déjà installé dans `addons/gut/`.
- Lire la [direction et les limites du prototype](../../design.md). La carte est une nouvelle proposition : ne pas reproduire le plan d'une ancienne version.
- Identifier `scripts/world.gd`, `geometry.gd`, `player.gd` et `camera.gd`. La scène initiale est assemblée par `game.gd`, pas par une ancienne carte importée.

## Étapes

1. Définir le trajet utile : arrivée sur la place, atelier du Pr Antoine, rampe du jardin, Reactix. Garder les repères visibles depuis la caméra de trois quarts et travailler d'abord les volumes et les largeurs.
2. Construire le décor et des collisions simples séparées. Les chemins décoratifs ne doivent pas créer de marches ou de coutures de collision. Garder une situation testable de virage, d'angle de mur, de passage étroit et de changement de pente.
3. Employer `CharacterBody3D`, `InputMap` et `move_and_slide`. Le contrôleur actuel utilise une capsule de rayon 0,30 m, un snap de 0,45 m et une pente maximale de 48°. Vérifier la cohérence de ces dimensions avant de modifier le décor. Normaliser les diagonales et conserver le mouvement relatif à la caméra.
4. Ajuster vitesse, freinage, suivi de caméra et rotation en même temps. La caméra garde un zoom village entre 18 et 29 et un cadrage séparé pour le duel. Un déplacement physique correct ne prouve pas que le personnage reste visible derrière un bâtiment.
5. Adapter les tests de navigation aux obstacles réellement présents. Le passage actuel mesure 1,8 m ; la rampe monte de 1,2 m sur 4 m, avec une largeur de 3,4 m. Tester les deux sens, le départ décentré et le retour au sol.
6. Exécuter les vérifications ci-dessous, puis parcourir librement la zone au clavier. Si le passage n'est pas agréable, corriger ce parcours avant d'ajouter du contenu.

## Commandes utilisées pour cette démo

Depuis la racine `Altermon3D` :

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\tools\validate.ps1
& .\tools\godot\Godot_v4.5.1-stable_win64.exe --path . -- --tour
.\Lancer-Altermon.cmd
```

## Vérification

- `tests/test_navigation.gd` couvre virages/arrêt, glissement à un angle de mur, passage décentré dans les deux sens, rampe aller-retour et contact au sol, limites de zone, directions relatives à la caméra, diagonales et zoom.
- Le passage initial a réussi 8 tests et 53 assertions ; la rampe est restée au sol sur 335/335 images mesurées. Les résultats complets figurent dans `artifacts/gut-final.log`.
- `tests/visual_tour.gd` emploie le contrôleur réel pour marcher de la place jusqu'au jardin. Les captures `tour-01-village.png` et `tour-02-garden.png` montrent le cadrage rendu.
- Jouer ensuite sans trajet imposé : courir contre les angles, reculer, monter la rampe en diagonale, varier le zoom et la taille de fenêtre. Distinguer ce retour humain des mesures automatisées dans le compte rendu.
- Limites connues : absence de transparence automatique des obstacles ; compagnon sans collisions propres. Ne pas présenter leurs déplacements comme validés par les seuls tests du personnage.
