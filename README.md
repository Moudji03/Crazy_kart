# Crazy Kart

Jeu de course 2D vu de dessus, écrit en Java avec LibGDX. Le joueur affronte une voiture pilotée par l'ordinateur et doit franchir la ligne d'arrivée en premier. Les circuits sont créés avec l'éditeur Tiled et chargés par le moteur du jeu.

- **Auteurs :** À COMPLÉTER
- **Dépôt Git :** À COMPLÉTER
- **Formation :** À COMPLÉTER, Université Côte d'Azur, 2026-2027

## Lancer le jeu

**Prérequis :** un JDK (testé avec la version À COMPLÉTER) et une connexion Internet au premier lancement, pour télécharger Gradle et LibGDX.

```bash
git clone LIEN_DU_DEPOT
cd Crazy_kart
./run.sh          # Linux et macOS
run.bat           # Windows
```

| Action | Commande |
|---|---|
| Lancer sans le script | `./gradlew lwjgl3:run` |
| Compiler sans lancer | `./gradlew build` |

## Commandes

| Touche | Action |
|---|---|
| Haut ou W | Accélérer |
| Bas ou S | Freiner, reculer |
| Gauche ou A | Tourner à gauche |
| Droite ou D | Tourner à droite |
| Entrée ou Espace | Jouer, rejouer |
| M | Couper ou remettre la musique |
| Échap | Quitter (accueil et fin de course) |

Les lettres suivent la position des touches QWERTY : sur un clavier AZERTY, W A S D correspond à Z Q S D.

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
|---|---|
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
|---|---|
| `RaceRenderer` | Dessine le circuit, les voitures et les textes de la course |
| `TitleScreen` | Dessine l'écran d'accueil |

### Controller : le clavier

| Classe | Rôle |
|---|---|
| `PlayerController` | Pilote la voiture du joueur |
| `MenuController` | Touches des menus et de la musique |

### Engine : le moteur

| Classe | Rôle |
|---|---|
| `MapLoader` | Charge une carte Tiled |
| `LevelData` | Regroupe le contenu d'un niveau : carte, voitures, checkpoints |
| `EntityFactory` | Crée les entités et règle leurs caractéristiques |
| `PhysicsSystem` | Gère l'effet du terrain sur les voitures |
| `AISystem` | Dirige la voiture de l'ordinateur |
| `RaceSystem` | Valide les checkpoints et l'arrivée du joueur |
| `AudioManager` | Joue la musique |
| `JsonStorage` | Lit et écrit les fichiers JSON |

### Concepts de POO utilisés

| Concept | Où |
|---|---|
| Classes abstraites | `Entity`, `Vehicle` |
| Interface | `Movable` |
| Héritage | `Vehicle` et `Checkpoint` héritent de `Entity` |
| Polymorphisme | Chaque entité redéfinit `update(float delta)` |
| Encapsulation | Attributs privés ou protégés, accès par des méthodes |
| Design Pattern Factory | `EntityFactory` |

## Modifier le jeu sans toucher au code

### Avec Tiled

Les cartes sont des fichiers `.tmx`, dans `assets/maps`. Dans *Carte > Propriétés de la carte* :

| Propriété | Type | Rôle |
|---|---|---|
| `finishMargin` | float | Distance à parcourir après le centre de la ligne d'arrivée (40 par défaut) |

Calques, objets et propriétés lus par `MapLoader` : À COMPLÉTER

**Ajouter un circuit :** enregistrer la nouvelle carte dans `assets/maps`, puis indiquer son nom dans `config.json`.

### Avec `assets/config.json`

| Champ | Rôle |
|---|---|
| `map` | Carte à charger, par exemple `maps/circuit2.tmx` |
| `music` | Fichier de musique |
| `musicVolume` | Volume, de 0 à 1 |

Le meilleur temps est enregistré dans `best_time.json`. Supprimer ce fichier efface le record.

## Crédits

- Graphismes du circuit et des voitures : Racing Pack de Kenney (kenney.nl)
- Bibliothèque de jeu : LibGDX
- Écran d'accueil, musique, README et une partie du code : réalisés avec l'aide de Claude (Anthropic)
