# NovaMan - Updated Project Study Guide

This guide matches the updated Java files in `creaturebattle/`.

## 1. Program start and main flow

1. `ArenaLauncher.main()` starts the program on Swing's event-dispatch thread.
2. `new GameWindow()` creates the window and calls `SaveManager.load()`.
3. On the first run, there is no save file. `DemoCreatures.createAll()` creates the six starter creatures, and `SaveManager.save()` stores them.
4. `GameWindow.showMenu()` displays Random Battle, Custom Battle and Create a Creature.
5. A battle creates `new SingleBattle(player, enemy)` and displays `new BattlePanel(battle, ...)`.
6. A move-button click calls `battle.playTurn(move)`. The screen then shows the new HP, statuses, PP and messages.
7. When a battle ends, the winner receives a level-up and `GameWindow` saves the collection before returning to the menu.
8. In Create a Creature, `NewCreaturePanel` validates the form, asks `MoveCatalog` for four new move objects, copies the image with `SaveManager`, creates a `Creature` at level 1, adds it to the collection and saves.

## 2. Class reading order

| # | File | Role |
|---|---|---|
| 1 | `TypeChart.java` | Type table and valid type names. |
| 2 | `StatusEffect.java` | Describes status behaviour. |
| 3 | `ActiveStatus.java` | One active status and its remaining-action counter. |
| 4 | `Move.java` | Abstract parent of all moves; stores name and PP. |
| 5 | `DamageMove.java` | Damage calculation and type multiplier. |
| 6 | `HealingMove.java` | Heals the user. |
| 7 | `StatusMove.java` | Applies an effect to the target. |
| 8 | `Creature.java` | Creature identity, stats, HP, moves and statuses. |
| 9 | `MoveCatalog.java` | List of moves available in the creation form. |
| 10 | `Battle.java` | Interface for a battle format. |
| 11 | `SingleBattle.java` | One-versus-one turn rules. |
| 12 | `DemoCreatures.java` | Six starter creatures. |
| 13 | `SaveManager.java` | Reads/writes the save file and copies sprite images. |
| 14 | `NewCreaturePanel.java` | New Creature form. |
| 15 | `BattlePanel.java` | Battle screen and move buttons. |
| 16 | `GameWindow.java` | Main menu, collection and navigation. |
| 17 | `ArenaLauncher.java` | Program entry point. |

## 3. Java concepts used

### Class and object
A class is a blueprint. An object is an instance created with `new`.

Example: `Creature flame = new Creature(...);` creates one creature object.

### Constructor
A constructor has the same name as its class and has no return type. It runs when an object is created.

Example: `public Creature(String name, String type, ...)` initializes a new creature.

### `this`
`this.name = name;` means: put the constructor parameter `name` into this object's `name` field.

### Method
A method performs a task. `takeDamage()` changes HP; `getMaxHp()` returns a number; `isFainted()` returns true or false.

### `private` and encapsulation
Fields such as `Creature.currentHp` and `Move.currentPP` are private. Other classes use public methods instead of changing those fields directly.

`Creature.getMoves()` returns a copy of the move array. `Creature.getStatuses()` returns read-only copies of active statuses.

### `static`
A static method belongs to the class. Example: `TypeChart.getMultiplier(...)` can be called without making a TypeChart object.

### `final`
A final field cannot be assigned a different value after it is initialized. A final list reference can still have items added to it.

### Array and ArrayList
`Move[]` holds the creature's four moves. `List<Creature>` / `ArrayList<Creature>` holds a collection that can grow.

### Inheritance and `super`
`DamageMove extends Move` means DamageMove inherits the common move fields and methods. `super(name, pp)` calls the parent constructor.

### Abstract class and abstract method
`Move` is abstract, so the program creates `DamageMove`, `HealingMove` or `StatusMove`, not a generic Move. The abstract `apply()` method must be implemented by each subclass.

### Interface
`Battle` defines the methods a battle format must provide. `SingleBattle implements Battle` supplies the one-versus-one behaviour.

### Polymorphism
The battle calls `move.apply(user, target)` without checking the move's subclass. Java runs the correct overridden method based on the actual object.

The GUI uses a `Battle` variable even though the object is a `SingleBattle`. This means the GUI depends on the interface, not on one concrete battle class.

### Enum
`StatusEffect.Kind` is a fixed set of values: `POISON`, `PARALYSIS` and `WEAKEN`.

### Exception handling
File operations can fail. `SaveManager` uses `IOException`, and the GUI displays a message instead of silently ignoring the problem.

### Swing event listeners
`button.addActionListener(event -> ...)` means the code inside the lambda runs when the user clicks the button.

## 4. The status-effect design

`StatusEffect` is immutable descriptive data:

| Effect | Damage fraction | Skip chance | ATK multiplier | Duration |
|---|---:|---:|---:|---:|
| Poison | 1/8 max HP | 0% | x1.0 | 3 actions |
| Paralysis | none | 25% | x1.0 | 3 actions |
| Weaken | none | 0% | x0.5 | 3 actions |

`ActiveStatus` stores the remaining number of actions for one creature. Reapplying the same kind refreshes the counter to 3. `Creature` reads the effect's fields to apply its behaviour.

## 5. How a move is created and used

1. A creature has a `Move[]` array with four positions.
2. `MoveCatalog.createMove(name, creatureType)` returns a new subclass object.
3. Every move object stores its own PP.
4. `BattlePanel` passes the selected move to `SingleBattle.playTurn()`.
5. `SingleBattle` chooses the enemy move, decides the speed order and calls `performAction()` for each creature.
6. `performAction()` calls `move.apply(user, target)`. Polymorphism chooses the correct implementation.

The fallback attack is the only shared move because it never spends PP.

## 6. Saving and loading

`SaveManager` stores:
- name and type;
- base and growth values for HP, ATK, DEF and SPD;
- level;
- four complete move definitions (kind, name, PP and relevant damage/healing/status data);
- relative sprite path.

It does not store current HP, current PP or active statuses. Those are reset at the start of each battle. After a battle, the level is saved.

Text fields are Base64-encoded inside the text record so characters such as `|` do not damage the file's separators.

## 7. New Creature screen

`NewCreaturePanel` asks for:
- a non-empty, unique name;
- one of the types from `TypeChart`;
- a positive base value and a non-negative growth value for each stat;
- exactly four selected moves;
- a sprite image.

The level is not entered: the constructor receives level 1. The chosen image is copied into `sprites/` using a safe filename based on the creature's name. The saved path is relative.

## 8. Important defense questions

**Why is Move abstract?**
A generic move does not have one behaviour. Each concrete move must implement `apply()`.

**Why does each creature need its own Move objects?**
PP is stored inside each Move object. Sharing one object would make creatures share PP.

**Why does SingleBattle use the Battle interface?**
The battle screen can work with other battle formats in the future without being rewritten.

**Why is StatusEffect separate from ActiveStatus?**
StatusEffect describes what an effect does. ActiveStatus tracks how long that effect remains on one creature.

**Why is the type chart a two-dimensional array?**
It stores the effectiveness relationships as a table and avoids a long chain of if statements.

**Why is the battle not a loop that waits for input?**
The GUI handles clicks. One click calls one turn, so Swing remains responsive.

**Why are HP, PP and statuses not saved?**
The rules say battles start with full HP and PP and no active statuses. The creature's level is the value that carries over.
