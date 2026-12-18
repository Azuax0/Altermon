---
name: altermon-asset-3d
description: Créer et importer un modèle original Blender dans Altermon3D, avec sources conservées et contrôle des matériaux, de l'échelle et du pivot dans Godot.
---

# Créer et importer un asset 3D

## Prérequis

- Projet `Altermon3D`, Blender 4.2.17 portable dans `tools/blender-4.2.17-windows-x64/` et Godot 4.5.1 dans `tools/godot/`.
- PowerShell ouvert à la racine du projet. Lire la [direction artistique](../../design.md) et les [provenances](../../../THIRD_PARTY.md).
- Travailler à partir de formes originales. Les anciennes versions d'Altermon sont des sources de noms et de concepts en lecture seule, pas des bibliothèques de silhouettes ou de fichiers.

## Étapes

1. Définir une silhouette lisible à la taille de jeu, sa palette et sa hauteur en mètres. Les modèles actuels mesurent 1,50 m (Reactix), 1,10 m (Dockeroots) et 1,80 m (explorateur).
2. Modifier `tools/build_models.py` pour construire des meshes et matériaux Blender. Ce script utilise `bpy`, des formes simples et des matériaux Principled sans texture externe. Donner des noms stables aux groupes animés : leur recherche dans Godot dépend de ces noms.
3. Placer la base du modèle à Z=0 dans Blender et son centre horizontal à l'origine. Appliquer les transformations utiles à l'export ; conserver des pivots de groupes adaptés aux mouvements. La face avant est -Y dans Blender, +Z après glTF. `Forms.load_model` applique une rotation de PI pour l'orientation -Z de l'acteur Godot.
4. Exécuter la fabrication ci-dessous. Elle sauvegarde `art/blender/*.blend`, `assets/models/*.glb`, `art/previews/*.png` et `art/model_report.json`. Elle remplace ces sorties : préserver une variante retouchée à la main avant de régénérer.
5. Importer et instancier le GLB avec `Forms.load_model`, comme dans `scripts/world.gd` et `scripts/game.gd`. Les GLB actuels contiennent les meshes et matériaux, sans caméra, lumière, squelette ou animation exportée. Conserver cette distinction si l'animation reste procédurale.
6. Lancer la validation puis regarder le modèle dans la scène. Comparer silhouette, ombres et lisibilité sur le décor réel, au zoom de jeu. Consigner une éventuelle ressource externe et son statut dans `THIRD_PARTY.md`.

## Commandes utilisées pour cette démo

Depuis la racine `Altermon3D` :

```powershell
& .\tools\blender-4.2.17-windows-x64\blender.exe --background --python .\tools\build_models.py
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\tools\validate.ps1
& .\tools\godot\Godot_v4.5.1-stable_win64.exe --path . -- --tour
```

## Vérification

- Le processus Blender doit terminer avec succès et produire les trois formats attendus. Le passage initial est conservé dans `artifacts/blender-build.log`.
- `test_imported_models_keep_ground_pivots_and_meter_scale`, dans `tests/test_navigation.gd`, mesure les meshes importés par Godot : base proche de zéro et hauteur conforme en mètres. `art/model_report.json` seul ne suffit pas à prouver l'import.
- Vérifier `artifacts/import-final.log` et `gut-final.log`, puis les captures de village et de combat dans `artifacts/tour-*.png`. Les modèles de duel sont volontairement agrandis par la scène.
- Le tour automatisé établit que le modèle a été rendu ; il ne valide pas à lui seul le charme de la silhouette ou la qualité des articulations. Noter séparément les observations humaines.
