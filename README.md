# Hundo

Android app to track the collectibles of video games: one checklist per game, with spoiler-free
hints (tap an item to see where it is), progress bars, search and filters.

Currently included:

| Game | Platform | Language | Categories |
|---|---|---|---|
| The Legend of Zelda: Phantom Hourglass | Nintendo DS | French | Réceptacles de cœur (13), Gouttes de Force/Sagesse/Courage (3 × 20), Cartes au trésor (31), Grenouilles dorées (6) |
| The Legend of Zelda: Ocarina of Time | Nintendo 64 | French | Skulltulas d'or (100), Quarts de cœur (36), Réceptacles de cœur (8), Flacons (4) |
| The Legend of Zelda: Ocarina of Time (2026 remake) | Nintendo Switch 2 | French | Skulltulas d'or (100), Fragments de cœur (36), Réceptacles de cœur (8), Flacons (5), Âmes (10) |
| Metroid Prime Hunters | Nintendo DS | French (place names in English) | Réservoirs d'énergie (7), Extensions de missiles (9), Extensions de munitions universelles (12), Armes (6), Artefacts (24) |

## Install

Download the APK from the [Releases](../../releases) page, or add this repository to
[Obtainium](https://github.com/ImranR98/Obtainium) to get updates automatically. Android 8.0 or newer.

## Adding a game

Each game is one JSON file in `app/src/main/assets/games/`:

```json
{
  "id": "zelda-phantom-hourglass",
  "title": "The Legend of Zelda: Phantom Hourglass",
  "platform": "Nintendo DS",
  "year": 2007,
  "language": "fr",
  "categories": [
    { "id": "hearts", "name": "Réceptacles de cœur",
      "items": [ { "id": "heart-boss01", "name": "Temple du Feu – boss", "hint": "…" } ] }
  ]
}
```

Ids are what saved progress refers to: once released, never rename or reuse an id.
Check a file with `python3 tools/check_games.py`.

## Data sources

Phantom Hourglass lists: [Puissance-Zelda](https://www.puissance-zelda.com/13-Phantom_Hourglass/solution)
(Gouttes d'Esprit, Cartes au trésor, Réceptacles de cœur, walkthrough; hints reworded in our own words), and
[Zelda Wiki](https://zeldawiki.wiki/wiki/Golden_Frog) for one golden frog location.
Ocarina of Time (N64): [Puissance-Zelda](https://www.puissance-zelda.com/5-Ocarina_of_Time/solution).
Ocarina of Time (Switch 2): [Puissance-Zelda](https://www.puissance-zelda.com/27-Ocarina-of-Time-Remake/solution).
Metroid Prime Hunters: [Metroid Recon](https://metroid.retropixel.net/games/mphunters/).
All hints are written in our own words.

## Build

```
./gradlew assembleDebug      # debug APK, installs next to the release app
./gradlew assembleRelease    # signed if the key properties are in ~/.gradle/gradle.properties
```
