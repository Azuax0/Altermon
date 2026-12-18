---
name: altermon-test-boucle
description: Vérifier la boucle Épitown, déplacement, rencontre, combat, retour et rejeu dans Altermon3D avec GUT, une visite rendue et un essai humain distinct.
---

# Tester la boucle de jeu

## Prérequis

- Godot 4.5.1 portable, GUT 9.5.0, projet et ressources présents. PowerShell à la racine de `Altermon3D`.
- Session graphique disponible pour le tour avec rendu. Les tests de logique et de physique utilisent le mode headless.
- Lire `tools/validate.ps1`, `tests/test_loop.gd` et `tests/visual_tour.gd`. Les preuves sont conservées dans `artifacts/`, exclu de l'import Godot.

## Étapes

1. Importer et exécuter la validation automatisée. Le script vérifie à la fois le code de sortie et le journal : certaines erreurs d'import Godot peuvent apparaître malgré un code zéro.
2. Vérifier les états `explore`, `transition`, `battle` et `result`. Une rencontre doit désactiver les déplacements et créer un duel neuf ; son retour doit rétablir le personnage, la caméra, le compagnon et le HUD du village.
3. Vérifier victoire, défaite, retraite et plusieurs rencontres successives. Ne pas se limiter au cas gagnant. Le duel suivant repart à 40/42 points et zéro élan ; seul le compteur de victoires reste en mémoire.
4. Vérifier les entrées concurrentes : doubles actions, retour pendant une animation, ouverture de l'aide pendant une transition, touches et boutons lorsque l'aide est affichée. Les gardes doivent conserver un état cohérent sans laisser une coroutine activer le mauvais mode.
5. Exécuter le tour avec rendu. Il marche du village au jardin via la rampe avec le vrai contrôleur, interagit, gagne en six tours, revient et ouvre l'aide. Attendre son arrêt automatique et inspecter ses captures.
6. Lancer ensuite le jeu pour un essai humain : déplacement libre, duel complet, défaite ou retraite, aide et rejeu. Consigner le ressenti séparément des résultats automatiques.
7. Rapporter version du moteur, commande, code de sortie, résultat, journaux, limites et tests non exécutés. Ne pas transformer un succès headless en affirmation de confort visuel ou de prise en charge d'un périphérique non essayé.

## Commandes utilisées pour cette démo

Depuis la racine `Altermon3D` :

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\tools\validate.ps1
& .\tools\godot\Godot_v4.5.1-stable_win64.exe --path . -- --tour
.\Lancer-Altermon.cmd
```

Le même tour peut être ajouté à la validation en passant `-Tour` au script PowerShell. Cette variante écrit aussi `artifacts/visual-tour.log` et contrôle son code de sortie.

## Vérification

- `artifacts/import-final.log` : import sans erreur.
- `artifacts/gut-final.log` : 26 tests et 338 assertions réussis lors du passage de référence, répartis entre duel, boucle et navigation. Huit tests concernent spécifiquement les retours, répétitions, aides et transitions.
- `artifacts/visual-tour.log` : message `TOUR PASS` après la victoire, le retour et les sept captures `tour-01-village.png` à `tour-07-help.png`. Le passage de référence utilise Intel UHD / OpenGL 3.3.
- `artifacts/launch-import.log` et `launch-game.log` : preuves du lancement normal. Le lanceur a également été vérifié dans un chemin avec espaces et avec un import volontairement défectueux, correctement refusé.
- Le passage de référence GUT conserve un avertissement `ObjectDB instances leaked at exit` : les assertions réussissent, mais le nettoyage des objets reste à diagnostiquer. Ne pas effacer ce signal du compte rendu.
- La promenade automatique ne couvre pas toute la zone ni le ressenti. Le test matériel de manette, la validation multiplateforme et l'essai humain complet ne sont pas établis par ces journaux.
