# Altermon · Épitown — démo 3D

Une petite promenade dans une nouvelle Épitown, avec Dockeroots comme compagnon et une rencontre tactique contre Reactix. Ce projet Godot a été créé séparément des anciennes versions : seuls des noms et des idées documentées sont conservés. Les modèles, le plan du village, le code, les dialogues, l'interface et les sons ont été créés pour cette démo.

![Épitown dans la démo](artifacts/tour-01-village.png)

## Lancer

Sous Windows, double-cliquer sur **`Lancer-Altermon.cmd`**. Le lanceur importe les ressources, vérifie son journal puis ouvre le jeu. Le premier lancement peut donc prendre quelques instants. La distribution locale contient Godot 4.5.1 dans `tools/godot/`.

Depuis PowerShell, dans le dossier `Altermon3D` :

```powershell
.\Lancer-Altermon.cmd
```

Pour ouvrir le projet dans l'éditeur :

```powershell
& .\tools\godot\Godot_v4.5.1-stable_win64.exe --editor --path .
```

Avec une installation personnelle de **Godot 4.5.1**, importer `project.godot` dans le gestionnaire de projets puis appuyer sur F5, ou utiliser les commandes équivalentes ci-dessous. GUT 9.5.0 exige au minimum Godot 4.5 ; une autre version du moteur n'a pas été validée ici.

```powershell
godot --headless --editor --path . --quit
godot --path .
```

Le moteur utilise le rendu **Compatibility / OpenGL 3.3**. Cette livraison lance le projet avec le moteur portable ; elle ne contient pas d'export autonome du jeu. Blender et Python servent à régénérer les ressources, pas à jouer.

### Après un clone GitHub

Les exécutables et archives des outils portables ne sont pas versionnés. Ouvrir directement `Altermon3D/project.godot` dans Godot 4.5.1, ou télécharger [l'archive Windows officielle de Godot 4.5.1](https://github.com/godotengine/godot/releases/download/4.5.1-stable/Godot_v4.5.1-stable_win64.exe.zip) depuis sa [page de version](https://github.com/godotengine/godot/releases/tag/4.5.1-stable), puis extraire ses deux exécutables dans `Altermon3D/tools/godot/` :

```text
tools/godot/Godot_v4.5.1-stable_win64.exe
tools/godot/Godot_v4.5.1-stable_win64_console.exe
```

Le lanceur et `tools/validate.ps1` fonctionneront alors depuis `Altermon3D`. Les GLB et sons nécessaires au jeu sont fournis ; leur régénération seule demande Blender et Python. Pour reprendre les modèles, installer [Blender 4.2.17](https://download.blender.org/release/Blender4.2/) et adapter le chemin de sa commande ci-dessous, ou extraire sa version portable dans `tools/blender-4.2.17-windows-x64/`.

## Jouer la boucle complète

1. Se déplacer dans le village. Dockeroots suit le personnage ; le Pr Antoine se trouve près de l'atelier au toit bleu-vert.
2. Rejoindre le jardin surélevé, à droite de la place, en montant la rampe. Approcher Reactix et appuyer sur **E**.
3. Lire l'intention de Reactix et les dégâts annoncés sur chaque action. Choisir au clavier ou en cliquant sur les cartes.
4. Gagner ou perdre, puis revenir au village avec **E**, **Entrée** ou le bouton affiché. **Échap** permet aussi de quitter un combat lorsque son animation est terminée.
5. Retourner voir Reactix pour recommencer avec toute son énergie. Le compteur de rencontres réussies est conservé tant que le jeu reste ouvert.

| Commande | Action |
| --- | --- |
| ZQSD, WASD ou flèches | Se déplacer relativement à la caméra |
| Maj | Courir |
| E / Entrée | Parler, rencontrer Reactix, revenir après le résultat |
| 1 / 2 / 3, ou pavé numérique | Impulsion / Ancrage / Rupture |
| Souris | Cliquer sur les actions et les boutons |
| Molette | Régler le zoom du village |
| F1 | Ouvrir ou fermer l'aide |
| Échap | Aide dans le village ; fermer l'aide ; quitter un duel ou son résultat |
| M | Couper ou rétablir le son |

Une première configuration manette existe : stick gauche, A pour interagir, X pour courir, B pour revenir, Start pour l'aide. Elle n'a pas été testée avec une manette physique et ne constitue pas une prise en charge complète du combat. Utiliser clavier et souris pour l'évaluation de cette démo.

## Le choix tactique

Dockeroots commence avec **40 points d'énergie**, Reactix avec **42**. L'élan va de 0 à 3. Reactix annonce un cycle de trois intentions : **Étincelle (5 dégâts)**, **Surcharge (14)**, **Reprise (3)**.

| Action | Dégâts | Élan | Conséquence |
| --- | ---: | ---: | --- |
| Impulsion | 8 | +1 | Attaquer et préparer la suite, en subissant la riposte |
| Ancrage | 2 | +1 | Réduire la riposte de 8, pour ce tour seulement |
| Rupture | 12 | −2 | Annuler la riposte ; exige au moins 2 élans |

Faut-il produire des dégâts tout de suite, ralentir pour encaisser Surcharge, ou garder deux élans afin de l'interrompre ? Les conséquences sont affichées avant de choisir. Une attaque qui termine le combat empêche la riposte.

Exemple reproductible : **Impulsion → Ancrage → Impulsion → Impulsion → Rupture → Impulsion** gagne en six tours avec 21 points d'énergie restants. Répéter uniquement Impulsion perd au cinquième tour, en laissant 2 points à Reactix. Les règles sont déterministes et testées indépendamment des animations et du son.

## Vérifier

Dans PowerShell, depuis `Altermon3D` :

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\tools\validate.ps1
```

Ce script réimporte le projet puis lance **GUT 9.5.0** en mode headless à 60 images/s fixes. Il échoue si Godot renvoie un code non nul ou si le journal contient une erreur de script/import ou un test échoué. Les journaux sont écrits dans `artifacts/import-final.log` et `artifacts/gut-final.log`.

Pour ajouter la visite automatisée avec une vraie fenêtre et des captures :

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\tools\validate.ps1 -Tour
```

On peut aussi lancer seulement cette visite :

```powershell
& .\tools\godot\Godot_v4.5.1-stable_win64.exe --path . -- --tour
```

La visite déplace le personnage avec son contrôleur, monte la rampe, déclenche la rencontre, gagne en six tours, revient au village et ouvre l'aide. Elle ferme sa fenêtre après avoir sauvegardé sept PNG `artifacts/tour-*.png`. Elle nécessite une session graphique ; ce n'est pas un test headless.

### Résultats constatés

| Vérification exécutée | Résultat / preuve |
| --- | --- |
| Import Godot 4.5.1 | Réussi ; `artifacts/import-final.log` |
| Règles du duel | 10 tests réussis ; victoire tactique, défaites répétitives, coûts, prévisions, états terminaux |
| Boucle exploration/combat | 8 tests réussis ; victoire répétée, défaite, retraite, aide et doubles entrées pendant les transitions |
| Déplacements et import des modèles | 8 tests réussis ; virages, angle de mur, passage de 1,8 m, rampe aller-retour, limites, caméra, échelle et pivots |
| Total GUT | **26 tests / 338 assertions réussis**, `artifacts/gut-final.log` |
| Visite avec rendu | Réussie sur Intel UHD / OpenGL 3.3 ; `artifacts/visual-tour.log` et sept captures |
| Animation de marche | 17 contrôles supplémentaires réussis ; `artifacts/check-stride.log` |
| Lanceur | Démarrage vérifié, y compris un chemin avec espaces et le refus d'un import défectueux |

La rampe a conservé le contact au sol sur 335/335 images mesurées pendant le test de navigation. Ces mesures et la visite automatisée ne remplacent pas un essai humain du ressenti des commandes. Le dernier passage GUT signale encore `ObjectDB instances leaked at exit` après les tests réussis ; la cause reste à isoler.

### Essai humain à faire

- Marcher et courir, changer de direction, relâcher les touches et longer les angles des bâtiments.
- Traverser le passage entre deux murs dans les deux sens et monter/descendre la rampe en diagonale.
- Vérifier le cadrage et la lisibilité au zoom préféré, puis à une autre taille de fenêtre.
- Faire un duel avec Ancrage et Rupture, perdre volontairement, quitter un duel, ouvrir l'aide et rejouer.
- Juger les trois critères du prototype : caractère de la 3D, envie de se promener, intérêt du combat même sans effets. Aucune extension du monde n'est nécessaire avant ce retour.

## Ressources et reprise du travail

Trois modèles originaux ont été créés dans **Blender 4.2.17**, exportés en GLB puis importés dans les scènes Godot : Reactix, Dockeroots et l'explorateur. Sources `.blend` dans `art/blender/`, aperçus dans `art/previews/`, mesures dans `art/model_report.json`.

```powershell
& .\tools\blender-4.2.17-windows-x64\blender.exe --background --python .\tools\build_models.py
python .\tools\make_audio.py
```

La deuxième commande nécessite Python 3 accessible dans le terminal. Le script audio utilise uniquement la bibliothèque standard. Relancer la validation après une régénération. Ces scripts écrasent leurs sorties générées : conserver ailleurs une variante modifiée manuellement avant de les relancer.

| Fichier / dossier | Rôle |
| --- | --- |
| `main.tscn`, `scripts/game.gd` | Assemblage de la scène et transitions |
| `scripts/world.gd`, `scripts/geometry.gd` | Nouveau village et géométrie de décor |
| `scripts/player.gd`, `scripts/camera.gd` | Contrôleur natif et caméra |
| `scripts/battle_rules.gd`, `scripts/hud.gd` | Règles indépendantes et présentation |
| `tests/` | Tests GUT et visite avec rendu |
| `tools/build_models.py`, `tools/make_audio.py` | Sources de fabrication des ressources |
| `assets/`, `art/blender/` | Ressources importées et sources Blender |

Lire [la direction et l'inventaire documenté](docs/design.md), [les provenances et licences](THIRD_PARTY.md), puis la fiche adaptée : [asset 3D](docs/skills/altermon-asset-3d/SKILL.md), [zone jouable](docs/skills/altermon-zone-jouable/SKILL.md), [créature et combat](docs/skills/altermon-creature-combat/SKILL.md), [boucle de jeu](docs/skills/altermon-test-boucle/SKILL.md).

## État et limites

La promenade, la rencontre, les trois actions, les issues du duel et le retour/rejeu sont fonctionnels. Sons et ambiance ont été synthétisés pour cette version. Le périmètre reste une seule zone extérieure et un seul duel.

- Le Pr Antoine utilise temporairement le modèle de l'explorateur : sa silhouette propre reste à concevoir.
- La marche anime séparément bras et jambes d'après la distance parcourue. Les créatures utilisent des mouvements procéduraux simples. Il n'y a pas encore de squelette, d'IK, de pieds précisément ancrés ni d'AnimationTree.
- Dockeroots suit une trace de positions, sans contrôleur physique ni évitement propre ; il peut traverser un décor.
- Les bâtiments ne deviennent pas transparents lorsqu'ils masquent le personnage. Le cadrage et les volumes limitent ce cas, à vérifier en promenade libre.
- L'avertissement de fermeture GUT mentionné plus haut reste à diagnostiquer. Aucun essai humain complet, test matériel de manette ou validation multiplateforme n'est revendiqué.
- Pas de sauvegarde, capture, progression, intérieur, inventaire ou autre zone. Le compteur repart à zéro à la fermeture.
