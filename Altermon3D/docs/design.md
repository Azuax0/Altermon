# Altermon 3D : inventaire et direction de la démo

## Ce qui est documenté

Les sources ci-dessous appartiennent à l'ancien projet, dans `../Altermon-main` depuis la racine de `Altermon3D`. Elles ont été consultées en lecture seule. Elles renseignent le vocabulaire et les intentions ; leur mise en œuvre n'a pas été reprise.

| Élément conservé | Information retrouvée | Source ancienne |
| --- | --- | --- |
| Altermon | Univers de créatures technologiques ; intentions d'exploration et de combats | `docs/GDD.md` |
| Prémisse | Les créatures représentent des compétences techniques de développeur ; l'apprentissage et les rencontres participent au parcours vers une alternance | `src/main/java/systems/CharacterIntroUI.java` ; formulation résumée ici, aucun dialogue copié |
| Épitown | Lieu de départ et d'exploration, associé au laboratoire du professeur | `docs/README.md`, `src/main/java/systems/TeleportConfig.java` |
| Pr Antoine | Personnage qui accompagne le début du parcours et le choix initial d'une créature au laboratoire | `docs/README.md` |
| Reactix | Nom d'une créature de type **Feu**, proposée parmi les créatures de départ | `src/main/java/entities/altermon/Reactix.java`, `src/main/java/factory/StarterFactory.java` |
| Dockeroots | Nom d'une créature de type **Plante**, proposée parmi les créatures de départ | `src/main/java/entities/altermon/Dockeroots.java`, `src/main/java/factory/StarterFactory.java` |
| Autres noms repérés | Angularis, GitBall, Route du Git et Grotte ; réservés à l'inventaire, absents de cette démo | `docs/GDD.md`, `docs/README.md` |

Ces textes ne documentent pas les nouvelles morphologies ci-dessous. Les associations précises à React ou Docker ne sont pas considérées comme établies simplement à partir des noms. Capture, recrutement, progression et autres régions appartiennent aux intentions générales retrouvées, sans être développés dans ce premier livrable.

## Ce que cette version propose

**Épitown devient un petit village d'ateliers et de jardins**, où la technique ressemble à un artisanat vivant. Une place claire et une fontaine circulaire servent de repère. Des maisons octogonales basses entourent un atelier au toit bleu-vert. Des touches cuivrées évoquent des circuits sans transformer le décor en écran informatique. Le jardin où attend Reactix est surélevé et accessible par une rampe lisible.

Le plan, les proportions, le jardin, l'atelier, les bâtiments, la mise en scène et tous les dialogues sont des propositions neuves. Le laboratoire documenté inspire la fonction d'accueil du Pr Antoine ; son apparence d'atelier ouvert sur le village est une réinterprétation.

| Repère visuel | Choix |
| --- | --- |
| Palette | Terres corail et terracotta, chemins crème, feuillage sauge/menthe, toitures bleu-vert, accents cuivre/ambre |
| Volumes | Formes arrondies, toits bas, façades lisibles, peu de détails fins à distance |
| Reactix | Corps de céramique corail, grandes oreilles évoquant un four, queue en pétales ambrés ; énergie Feu exprimée par la chaleur des couleurs |
| Dockeroots | Quadrupède compact, carapace de jardinière segmentée et feuillage ; énergie Plante exprimée par la croissance et l'ancrage |
| Explorateur | Manteau clair, écharpe corail et sac bleu-vert, avec une silhouette lisible sur les chemins |
| Caméra | Vue orthographique de trois quarts, suivi amorti, zoom réglable ; cadrage propre au duel |

Les formes des créatures ont été conçues en volume dans Blender. Les sources et exportations restent disponibles pour les retravailler. Il s'agit d'une première direction artistique jouable, pas d'une validation de design définitif.

## Déplacements et espace

Le personnage repose sur `CharacterBody3D`, `InputMap` et `move_and_slide`. Les directions suivent la caméra. Accélération, freinage, rotation visuelle et suivi de caméra sont amortis séparément. La marche est à 3,7 m/s et la course à 5,8 m/s ; les diagonales sont normalisées.

La capsule mesure 1,6 m de haut pour 0,30 m de rayon. Le contact au sol utilise un snap de 0,45 m et une pente maximale de 48°. Les bâtiments possèdent des volumes de collision simples et les chemins décoratifs n'introduisent pas de coutures de collision. La zone inclut un passage de 1,8 m et une rampe de 3,4 m de large montant de 1,2 m sur 4 m, afin de vérifier les situations qui avaient posé problème dans les tentatives précédentes.

La marche déplace des groupes de meshes des bras et des jambes, avec une cadence liée à la distance effectivement parcourue. Elle revient à la pose de repos à l'arrêt ou contre un mur. C'est une animation procédurale simple, sans squelette ni IK. Dockeroots suit une trace de positions sans collision autonome, ce qui reste un compromis visible du prototype.

La caméra limite son déplacement aux abords du village. Le duel utilise une arène séparée pour garantir la visibilité des deux créatures. Aucune transparence automatique des obstacles n'est implémentée ; la promenade libre doit encore confirmer le cadrage près des bâtiments.

## Combat proposé : lire, préparer, interrompre

Le duel oppose Dockeroots à Reactix dans une rencontre d'entraînement. Cette rencontre, l'attribution de Dockeroots au joueur et les paroles du professeur sont des propositions pour la démo.

Reactix annonce son intention et ses dégâts. Le joueur voit pour chaque action les dégâts infligés et reçus. **Impulsion** construit l'élan en attaquant ; **Ancrage** construit aussi l'élan mais échange des dégâts contre une réduction de riposte ; **Rupture** dépense deux élans pour frapper plus fort et interrompre. Les types Feu/Plante sont ici des éléments d'identité, sans multiplicateur de dégâts.

L'arbitrage se concentre sur Surcharge : une Rupture prématurée peut priver le joueur d'une interruption au tour dangereux. Ancrage permet de patienter mais sa faible puissance ne suffit pas à gagner seul. Le plafond de trois élans incite à les dépenser.

Pour vérifier l'intérêt des règles sans effets, `Duel` est une classe indépendante du rendu et du temps. Les tests établissent qu'une séquence mêlant les trois actions gagne, tandis que répéter Impulsion ou Ancrage perd. Ils vérifient aussi le coût exact de Rupture, la fin de la défense après un tour, le plafond d'élan et l'absence de riposte après le coup final. Cela prouve des différences de conséquences ; seul le retour d'un joueur permettra de juger leur intérêt à long terme.

Les animations sont brèves : bond, recul, riposte et anneau d'Ancrage. Pendant leur résolution, une garde bloque les doubles entrées et les transitions concurrentes. Les tests peuvent désactiver ces animations ; le jeu ne propose pas encore de bouton public pour ce réglage.

## Production et preuves

Godot 4.5.1 a été retenu pour ses fonctions natives de scène, de physique, d'interface, d'audio et d'import glTF. Le rendu Compatibility a fonctionné sur l'Intel UHD de la machine de création. GUT 9.5.0 est le seul plugin ajouté et cible Godot 4.5 ou ultérieur.

Blender 4.2.17 et `bpy` produisent trois modèles, leurs matériaux, les `.blend`, les `.glb` et les aperçus. Les hauteurs mesurées après import Godot sont 1,8 m pour l'explorateur, 1,1 m pour Dockeroots et 1,5 m pour Reactix, avec un pivot au sol. Les tailles de combat sont volontairement agrandies par la scène. Les sons ont été synthétisés avec Python ; aucun asset de pack ni ancienne ressource Altermon n'est utilisé.

Les [résultats et commandes de validation](../README.md#vérifier) distinguent trois niveaux : règles testées sans rendu, déplacements physiques testés automatiquement, puis visite complète avec rendu et captures. L'essai humain du confort des commandes, du charme de la scène et de la lisibilité des sons reste à faire. Un avertissement GUT de nettoyage d'objets à la fermeture reste également à examiner.

## Frontière du livrable

Une zone d'Épitown, une promenade, un compagnon, une rencontre, un duel complet et son rejeu. Le Pr Antoine partage provisoirement le modèle de l'explorateur. Pas de nouveau lieu, de système de capture, de collection, d'économie ou de progression tant que les trois questions du prototype n'ont pas été évaluées en jouant.
