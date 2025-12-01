# GDD — Altermon

## Concept
RPG capture/combats inspiré Pokémon : explorer des maps 2D, affronter/capturer des AlterMon technologiques, progresser via l’XP et la customisation d’équipe.

## Mécaniques
- Déplacements sur maps Tiled, collisions, téléporteurs.
- Combats tour par tour (vitesse, précision, multiplicateur de type, PV/XP).
- Objets : soins (Café/Potions), capture (GitBall/Captrix).
- Sauvegarde/chargement, rencontres aléatoires, combats dresseurs.

## Progression
- Rencontres sauvages selon zones (niveaux par zones).
- Montée de niveau : XP exponentielle, PV max qui augmentent.
- Téléporters : villes/maisons/grotte/église.

## Univers & assets
- Thème “tech” (Reactix, Angularis, GitBall…).
- Maps en JSON/TSX (Tiled), rendu JavaFX.

## UI/UX
- Overworld (canvas, translucid banners).
- Battle UI : sprites, PV/XP, menu 4 actions, sac, switch.

## Techniques
- Java 21, JavaFX, Maven.
- Système de collisions + overlay split.
- Sérialisation via Gson pour save.json.

## À améliorer
- Personnalisation (options), polish animations, plus d’IA dresseur, quêtes/events.
- Tests supplémentaires, pipeline CI, couverture.
