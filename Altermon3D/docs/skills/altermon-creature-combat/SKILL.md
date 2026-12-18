---
name: altermon-creature-combat
description: Concevoir une créature originale et un choix tactique jouable dans la démo Altermon3D, du modèle Blender aux règles indépendantes et aux animations lisibles.
---

# Créer une créature et prototyper son combat

## Prérequis

- Godot 4.5.1, GUT 9.5.0 et Blender 4.2.17.
- Lire l'[inventaire documenté](../../design.md) : Reactix/Feu et Dockeroots/Plante sont retrouvés ; leurs nouvelles apparences et leur duel sont des propositions.
- Identifier `tools/build_models.py`, `scripts/battle_rules.gd`, `scripts/game.gd`, `scripts/hud.gd` et `tests/test_duel.gd`.

## Étapes

1. Partir du concept conservé et proposer une silhouette nouvelle. Garder le nom, sans reprendre un ancien sprite en volume. Les modèles actuels associent Reactix à la céramique chaude et Dockeroots à une jardinière vivante.
2. Définir le choix tactique en nombres avant ses effets visuels. Ici, l'intention adverse est annoncée, l'élan plafonne à 3 et Rupture coûte 2. Impulsion inflige 8 et produit 1 élan ; Ancrage inflige 2, produit 1 élan et réduit la riposte de 8 ; Rupture inflige 12 et annule la riposte.
3. Garder les règles dans `Duel`, sans dépendance à la scène, au son, aux tweens ou au temps. `preview` doit annoncer les conséquences sans modifier l'état ; `play` doit refuser une action indisponible sans consommer de tour. Une créature vaincue ne riposte pas.
4. Produire le modèle, son `.blend` et son `.glb` avec le script Blender. Vérifier l'échelle et le pivot comme décrit dans la [fiche asset 3D](../altermon-asset-3d/SKILL.md).
5. Mettre en scène l'action dans `game.gd` : préparation, impact, recul et état final lisibles, avec des durées courtes. Bloquer les actions et les sorties concurrentes pendant la résolution. L'aide doit également bloquer les actions. Le prototype utilise des tweens et groupes de meshes, sans AnimationTree ni squelette.
6. Présenter l'intention, les coûts et les dégâts prévus dans le HUD. La valeur exacte doit correspondre aux règles, y compris lors du coup final. Relier les sons seulement après avoir vérifié le duel sans animation.
7. Comparer une séquence réfléchie et une stratégie répétitive. Ajuster les chiffres si le choix n'a pas de conséquence utile, avant d'ajouter de nouvelles attaques ou créatures.

## Commandes utilisées pour cette démo

Depuis la racine `Altermon3D` :

```powershell
& .\tools\blender-4.2.17-windows-x64\blender.exe --background --python .\tools\build_models.py
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\tools\validate.ps1
& .\tools\godot\Godot_v4.5.1-stable_win64.exe --path . -- --tour
```

## Vérification

- Les dix tests de `tests/test_duel.gd` vérifient choix gagnant, répétitions perdantes, actions invalides, durée de la défense, coût exact, plafond, prévisions et fin du duel. Le test reste indépendant du rendu.
- Avec 40 points pour Dockeroots et 42 pour Reactix, la suite `pulse, anchor, pulse, pulse, break, pulse` gagne en six tours avec 21 points restants. Répéter seulement `pulse` perd en cinq tours en laissant 2 points à Reactix. Une modification des règles doit réévaluer ces exemples.
- La visite avec rendu produit `tour-03-battle.png`, `tour-04-overload.png` et `tour-05-result.png`. Vérifier que les deux créatures, leurs énergies, l'intention et les conséquences restent lisibles.
- Tester humainement une attaque, une défense et une interruption, puis juger le choix sans se reposer sur l'effet visuel. Le prototype n'a pas de bouton public de désactivation des animations ; les tests le font via `game.animations = false`.
