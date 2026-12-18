# Altermon 2D — Les Échos retrouvés

Cette extension enrichit le jeu original en JavaFX : exploration en tuiles, sprites en pixels et combats au tour par tour. Elle se lance depuis le projet Java à la racine ; les prototypes 3D/Godot disposent de leurs propres lanceurs.

## Jouer

Sous Windows, double-cliquer sur **`Jouer-2D.cmd`**. Il faut un **JDK 21** et **Maven 3.9**. Le lanceur utilise `JAVA_HOME` et Maven dans le `PATH`, ou détecte les outils installés dans `%USERPROFILE%\tools\jdk-21*` et `%USERPROFILE%\tools\apache-maven-*`.

Pour lancer les vérifications automatisées depuis PowerShell :

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\Jouer-2D.ps1 -Verifier
```

## Commencer l'histoire

Parler à **la Cartographe Lise, à Rheine**, puis emprunter la sortie **ouest**. À **Port Boucle**, relever le défi de Mira ; continuer vers le **Bois de la Mémoire** pour retrouver Elio, puis gagner **Clairval** et les archives de Nox. Le carnet suit l'objectif actuel et les Altermons rencontrés ou capturés. Les soigneurs et marchands permettent de préparer la suite du voyage.

Les anciennes sauvegardes restent chargeables. La quête, la collection et les victoires sont conservées ; chaque récompense de chapitre ne peut être obtenue qu'une fois. Une sauvegarde automatique accompagne le départ de la quête, les soins et les victoires contre les dresseurs.

## Commandes et combats

| Touche | Action |
| --- | --- |
| Flèches / ZQSD | Se déplacer |
| Maj | Courir |
| E | Parler / interagir |
| J | Ouvrir le carnet |
| F5 | Sauvegarder |

En combat, **Garde** réduit de moitié le prochain coup reçu et prépare une prochaine attaque **×1,5**. Les effets ne se cumulent pas ; changer d'Altermon les retire. Les attaques disposent d'effets visuels liés à leur type, les sprites s'animent, et les équipes de dresseurs enchaînent leurs combattants.

## Six nouveaux Altermons

| Altermon | Type |
| --- | --- |
| Sylvram | Plante |
| Coralune | Eau |
| Pyrolink | Feu |
| Lumindice | Psy |
| Voltige | Électrique |
| Rocobus | Normal |

Chaque espèce possède quatre attaques et des sprites de face et de dos. Les rencontres dépendent de la région, avec des niveaux progressifs. Voir la [planche du bestiaire](echoes-bestiary.png).
