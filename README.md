# NovaMan - Creature Battle (Updated Code)

This project is a Java Swing creature battle game for Computation III.

## Open and run

1. Extract the ZIP file.
2. Open the extracted folder in IntelliJ IDEA (or another Java IDE).
3. Use Java 17 or newer (the project was compiled with Java 21).
4. Open `creaturebattle/ArenaLauncher.java` and run its `main` method.

Keep these folders next to the `creaturebattle` folder:

- `data/` contains the saved creature collection.
- `sprites/` contains the creature images.

The project uses relative paths, so run it with the extracted project folder as the working directory.

## What is included

- Six starter creatures: two Fire, two Water and two Grass.
- Random Battle and Custom Battle.
- Damage, healing and status moves.
- Poison, Paralysis and Weaken.
- A table-based Fire / Water / Grass type chart.
- A New Creature screen.
- A move catalogue with 16 predefined moves. The user selects four; duplicates are allowed.
- Image selection and copying into the project's `sprites/` folder.
- Saving and loading of the creature collection and levels.
- Battle screen that displays creature sprites and statistics, with HP bars and status chips.
- A consistent dark theme across the menu, battle screen and New Creature form (see `GUI_CHANGES.md`).

## New Creature workflow

The form asks for a name, type, base/growth values for HP, ATK, DEF and SPD, four moves and an image. New creatures start at level 1. The form checks that the name is not empty or already used, and the number controls keep base values positive and growth values non-negative.

Each selected move is created as a new Java object. This matters because each move has its own PP count.

## Saving rules

The game stores a creature's name, type, base/growth stats, level, four move definitions and relative sprite path in `data/creatures.txt`.

Current HP, current PP and active statuses are not saved. They are reset at the start of each battle. The winner's level is saved after the battle.

The save file is a simple text format. Text fields are Base64-encoded so names and paths containing punctuation do not break the record separators.

## Main classes

| Class | Purpose |
|---|---|
| `ArenaLauncher` | Starts the program. |
| `GameWindow` | Main menu, creature collection, and screen navigation. |
| `NewCreaturePanel` | Form for creating and validating a creature. |
| `MoveCatalog` | Provides predefined moves and creates independent move objects. |
| `SaveManager` | Saves and loads creatures and copies sprite files. |
| `Creature` | Stores stats, level, HP, moves, sprite path and active statuses. |
| `Move` | Abstract parent class for every move. |
| `DamageMove` | Performs damage using the damage formula and type chart. |
| `HealingMove` | Restores HP to the creature using the move. |
| `StatusMove` | Applies a status effect to the target. |
| `StatusEffect` | Describes each effect using data: damage, skip chance, attack multiplier and duration. |
| `ActiveStatus` | Tracks a status currently affecting a creature and its remaining actions. |
| `TypeChart` | Stores the type-effectiveness table. |
| `Battle` | Interface that defines what a battle format must do. |
| `SingleBattle` | Implements the one-versus-one battle rules. |
| `BattlePanel` | Battle screen: creature cards, battle log, move buttons and PP. |
| `CreatureCard` | Card that shows one creature (sprite, HP bar, stats, statuses) during a battle. |
| `CardPanel` | Reusable rounded "card" panel. |
| `GradientPanel` | Panel with a gradient background (menu, battle and form screens extend it). |
| `Theme` | All colours, fonts and small styling helpers in one place. |
| `DemoCreatures` | Builds the six default creatures on the first run. |

## Important design ideas

- `Move` is abstract. `DamageMove`, `HealingMove` and `StatusMove` override `apply()`.
- `Battle` is an interface. `SingleBattle` implements it.
- Each creature owns its own four move objects, so creatures do not share PP.
- `StatusEffect` is descriptive data. `ActiveStatus` keeps the changing duration.
- The battle advances one turn per button click so that the Swing window stays responsive.
