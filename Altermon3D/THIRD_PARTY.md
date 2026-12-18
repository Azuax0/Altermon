# Provenance et licences

Ce projet a été créé dans `Altermon3D`, séparément de l'ancienne version située dans `../Altermon-main`. Celle-ci a été consultée en lecture seule pour identifier des noms et des idées. Aucun de ses fichiers, scripts, scènes, cartes, dialogues, sprites, sons ou modèles n'a été importé. L'[inventaire](docs/design.md) sépare les éléments documentés des propositions.

## Dépendances externes effectivement utilisées

| Ressource | Source et auteurs | Version / licence | Utilisation et statut |
| --- | --- | --- | --- |
| Godot Engine | [godotengine/godot, release 4.5.1](https://github.com/godotengine/godot/releases/tag/4.5.1-stable), Juan Linietsky, Ariel Manzur et contributeurs | **4.5.1.stable.official.f62fdbde1**, MIT ; composants tiers avec licences propres | Moteur et éditeur portables dans `tools/godot/`. Dépendance de fonctionnement, utilisée pour l'import, les tests et le rendu. |
| Blender | [Blender Foundation, série 4.2](https://download.blender.org/release/Blender4.2/) et contributeurs | **4.2.17**, GPL-3.0-or-later ; bibliothèques avec licences propres | Outil de production portable dans `tools/blender-4.2.17-windows-x64/`. Exécution de `bpy`, rendu des aperçus, sauvegarde `.blend` et export GLB. Non requis pour jouer. |
| GUT — Godot Unit Test | [bitwes/Gut](https://github.com/bitwes/Gut), Tom « Butch » Wesley et contributeurs | **9.5.0**, MIT ; cette version annonce Godot ≥ 4.5 | Seul plugin de test, dans `addons/gut/`. Nécessaire pour la validation automatisée, pas pour les mécaniques du jeu. |
| Python | [Python Software Foundation](https://www.python.org/), contributeurs | **3.11**, Python Software Foundation License | Interpréteur local de génération audio, non embarqué dans le jeu. Bibliothèque standard uniquement. |
| Polices et ressources internes à Godot | Distribution officielle Godot ; auteurs et licences détaillés dans sa notice | Licences propres, notamment OFL et Apache pour les familles livrées avec le moteur | Police par défaut de l'interface ; aucun fichier de police externe ajouté au projet. Les notices de la distribution font foi. |

Notices conservées :

- [Godot — licence MIT](licenses/GODOT-LICENSE.txt) et [notice complète des composants tiers](licenses/GODOT-COPYRIGHT.txt), provenant des fichiers officiels du tag `4.5.1-stable`.
- [Blender — licence et composants inclus](tools/blender-4.2.17-windows-x64/license/license.md), avec les textes associés dans le même dossier `license/`.
- [GUT — licence MIT](addons/gut/LICENSE.md).
- [Python 3.11 — licence officielle](https://docs.python.org/3.11/license.html) ; l'interpréteur n'est pas redistribué dans ce projet.

Les archives de téléchargement conservées dans `tools/` ont le même statut que leurs distributions extraites. Conserver les notices avec les outils lors d'une redistribution. La licence de Blender ne s'applique pas automatiquement aux modèles créés avec lui.

## Créations propres à cette démo

| Ressource | Auteur / fabrication | Source conservée | Statut |
| --- | --- | --- | --- |
| Reactix | Création originale réalisée avec l'assistance de Codex pour cette démo : quadrupède en céramique corail, oreilles de four et queue en pétales ambrés | `tools/build_models.py`, `art/blender/reactix.blend`, `assets/models/reactix.glb` | Proposition de design, à évaluer ; le nom et le type Feu proviennent de l'ancien univers. Aucune ancienne silhouette reprise. |
| Dockeroots | Création originale : quadrupède bleu-vert, carapace de jardinière segmentée, feuillage | Même script, `art/blender/dockeroots.blend`, `assets/models/dockeroots.glb` | Proposition de design ; le nom et le type Plante sont documentés. |
| Explorateur | Création originale : manteau clair, écharpe corail, sac bleu-vert | Même script, `art/blender/explorer.blend`, `assets/models/explorer.glb` | Modèle jouable de prototype ; également utilisé **temporairement** pour le Pr Antoine. |
| Village, atelier, maisons, végétation, fontaine, arène | Géométrie et matériaux créés pour cette version dans Godot | `scripts/world.gd`, `scripts/geometry.gd`, `scripts/game.gd` | Nouveau plan et nouvelles silhouettes ; aucun pack de décor. |
| Matériaux des modèles | Matériaux procéduraux Blender créés par le script, couleurs unies et rugosité | `tools/build_models.py` et les `.blend` | Originaux, sans texture bitmap externe. |
| Interface et dialogues | GDScript, éléments natifs Godot et textes écrits pour la démo | `scripts/hud.gd`, `scripts/game.gd` | Originaux ; éléments graphiques natifs et police interne du moteur. |
| Sons `anchor`, `break`, `hello`, `hit`, `pulse`, `step`, `win` et ambiance `garden` | Synthèse originale Python à partir d'ondes et de bruit, graine fixe | `tools/make_audio.py`, `assets/audio/*.wav` | Sons de prototype, mono PCM 16 bits à 22 050 Hz ; boucle d'ambiance de 12 s. Aucun échantillon tiers. |
| Captures et aperçus | Rendus produits depuis les modèles et le jeu | `art/previews/`, `artifacts/tour-*.png` | Preuves de fabrication et de vérification ; pas de maquettes présentées comme un jeu exécuté. |

Aucune licence de publication n'a été choisie ici pour les créations propres au projet. Leur régime de diffusion reste à définir par le propriétaire du projet ; elles ne sont pas présentées comme CC0 ou comme des ressources tierces libres de droits.

## Outils envisagés mais non employés

Kenney, Quaternius, Poly Haven, ambientCG et Freesound n'ont fourni aucun asset à cette démo. Aucun crédit de pack n'est donc requis. Material Maker, Audacity et jsfxr n'ont pas été employés : les matériaux ont été réalisés dans Blender et les sons par synthèse Python. Ce sont des choix de production du prototype, pas des constats d'indisponibilité de ces outils. Geometry Nodes et AnimationTree n'ont pas été nécessaires pour les variantes et animations actuelles.
