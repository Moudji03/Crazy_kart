# Crazy Kart

Jeu de course 2D vu de dessus, écrit en Java avec LibGDX. Le joueur affronte une voiture pilotée par l'ordinateur et doit franchir la ligne d'arrivée en premier. Les circuits sont créés avec l'éditeur Tiled et chargés par le moteur du jeu.

- **Auteurs :Moudjibath soumanou
- **Dépôt Git : https://github.com/Moudji03/Crazy_kart
- **Formation :** LICENCE Informatique, Université Côte d'Azur, 2026-2027

## Lancer le jeu

Prérequis :un JDK et une connexion Internet au premier lancement, pour télécharger Gradle et LibGDX.

```bash
git clone LIEN_DU_DEPOT
cd Crazy_kart
 ./gradlew lwjgl3:run      # Linux et macOS
 .\gradlew.bat lwjgl3:run     # Windows
```

 Action/ Commande 
| Lancer sans le script | `./gradlew lwjgl3:run` |
| Compiler sans lancer | `./gradlew build` |

## Commandes

| Touche | Action |

| Haut ou W | Accélérer |
| Bas ou S | Freiner, reculer |
| Gauche ou A | Tourner à gauche |
| Droite ou D | Tourner à droite |
| Entrée ou Espace | Jouer, rejouer |
| M | Couper ou remettre la musique |
| Échap | Quitter (accueil et fin de course) |



## Déroulement d'une partie

1. L'écran d'accueil s'affiche avec la musique.
2. Le décompte 3, 2, 1 lance la course.
3. Le joueur passe les checkpoints dans l'ordre, puis la ligne d'arrivée.
4. Le résultat s'affiche. En cas de victoire, le meilleur temps est enregistré.

## Architecture

Le code suit le modèle MVC, avec un package `Engine` pour le moteur. Il se trouve dans `core/src/main/java/com/monjeu`.

`MainGame` est le point d'entrée : il crée les objets et enchaîne les états (accueil, décompte, course, arrivée).

### Model : les données et les règles

| Classe | Rôle |

| `Entity` | Classe abstraite : position et angle de tout objet du jeu |
| `Movable` | Interface des objets que l'on peut piloter |
| `Vehicle` | Classe abstraite : vitesse, accélération, adhérence et rotation |
| `PlayerCar` | Voiture du joueur |
| `AICar` | Voiture de l'ordinateur |
| `Checkpoint` | Point de passage ou ligne d'arrivée |
| `TrackZone` | Zone particulière du circuit |
| `RaceState` | Tours, chronomètre et fin de la course |
| `GameConfig` | Réglages lus dans `config.json` |
| `BestTime` | Meilleur temps sur un circuit |

### View : l'affichage

| Classe | Rôle |

| `RaceRenderer` | Dessine le circuit, les voitures et les textes de la course |
| `TitleScreen` | Dessine l'écran d'accueil |

### Controller : le clavier

| Classe | Rôle |

| `PlayerController` | Pilote la voiture du joueur |
| `MenuController` | Touches des menus et de la musique |

### Engine : le moteur

| Classe | Rôle |

| `MapLoader` | Charge une carte Tiled |
| `LevelData` | Regroupe le contenu d'un niveau : carte, voitures, checkpoints |
| `EntityFactory` | Crée les entités et règle leurs caractéristiques |
| `PhysicsSystem` | Gère l'effet du terrain sur les voitures |
| `AISystem` | Dirige la voiture de l'ordinateur |
| `RaceSystem` | Valide les checkpoints et l'arrivée du joueur |
| `AudioManager` | Joue la musique |
| `JsonStorage` | Lit et écrit les fichiers JSON |


## Modifier le jeu sans toucher au code

### Avec Tiled

Les cartes sont des fichiers `.tmx`, dans `assets/maps`. Dans *Carte > Propriétés de la carte* :

## Crédits

- Graphismes du circuit et des voitures : Racing Pack de Kenney (kenney.nl)
- Bibliothèque de jeu : LibGDX
