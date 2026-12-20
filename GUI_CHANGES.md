# GUI changes - what was done, why, and how to explain it

**One sentence for the defense:** "We only changed the presentation layer. The battle rules, the save file and the
class design (Move, Battle, StatusEffect...) are exactly the same; we added a small `Theme` class for colours and
fonts and three reusable panel classes, so every screen shares one look."

## 1. What did NOT change (say this first if asked about risk)
- All logic classes: `Creature`, `Move`, `DamageMove`, `HealingMove`, `StatusMove`, `StatusEffect`, `ActiveStatus`,
  `TypeChart`, `MoveCatalog`, `SaveManager`, `Battle`, `SingleBattle`, `DemoCreatures` - not touched.
- `BattlePanel.play(...)`: identical. One click still plays exactly one turn.
- `NewCreaturePanel.createCreature(...)`: identical (all validation and saving).
- `GameWindow`: loading/saving, random battle, custom battle, `findCreature`, `showBattle`, `saveAndShowMenu`: identical.
- `data/creatures.txt` and `sprites/`: untouched.

## 2. New files (4)

| File | What it is | Why it exists |
|---|---|---|
| `Theme` | Only `static` members: colours, fonts, small helpers (`styleButton`, `typeColor`, `hpColor`, `loadSprite`, `install`...). Private constructor, never instantiated. | One place for the look. Change a colour here and every screen changes. Avoids copying the same colour numbers in five files. |
| `GradientPanel extends JPanel` | A panel with a top-to-bottom colour gradient background. | Aesthetic background. Overrides `paintComponent` (polymorphism). |
| `CardPanel extends JPanel` | A panel drawn as a rounded rectangle with an outline ("card"). | Groups information visually. Overrides `paintComponent`. |
| `CreatureCard extends CardPanel` | The card that shows one creature in battle: sprite, name, type badge, level, HP bar, stats, status chips. Has `update()`. | The battle screen needs the same display twice (enemy and player), so it is written once and instantiated twice. |

## 3. Changed files (4)

### ArenaLauncher
- Added one line: `Theme.install();` before the window is created. It sets the "Metal" look and colours the dialogs.
- Why Metal: the native Windows/macOS look ignores button background colours.

### GameWindow (only `showMenu` and the window size)
- Window size 760x680 -> 820x700.
- Main menu rebuilt: gradient background, gold title, subtitle, a row of the first six creature sprites (each card
  outlined in its type colour), coloured buttons of equal size, footer.
- New private helpers: `createMenuButton(text, colour)` and `createShowcase()`.
- Same buttons, same actions (`startRandomBattle`, `startCustomBattle`, `showNewCreatureScreen`, credits dialog).

### BattlePanel
- Now `extends GradientPanel` (still a `JPanel`, because GradientPanel extends JPanel).
- The 2 info labels + 2 sprite labels + `creatureSummary` + `setSprite` were replaced by two `CreatureCard` objects.
  Their code moved into `CreatureCard` and `Theme`.
- Enemy is shown on top, player below (the usual layout in this kind of game).
- HP shown as a colour-changing bar (green > 50%, yellow > 20%, red below); "FAINTED" when HP is 0.
- Status effects shown as coloured chips with actions left.
- Battle log: dark area, monospaced font, starts with "Choose a move to start the battle!".
- Move buttons show "PP current / max" (before: only current PP). A move with 0 PP is grey and disabled.
- Fallback button: now one wide gold button (before it was a small button in a 2x2 grid).
- Sprites are now loaded once per card (before they were re-loaded after every turn).

### NewCreaturePanel (only the constructor and style helpers; `createCreature` is untouched)
- Now `extends GradientPanel`.
- Sections (Basic Information, Statistics, Four Moves, Sprite) are `CardPanel`s built by `createSection`.
- Text field, combo boxes and spinners styled for the dark theme.
- New: a small preview of the chosen image next to "Choose Image...".
- Create button green, Cancel grey.

## 4. Behaviour differences (the honest list)
1. The battle log shows an opening message instead of being empty.
2. Move buttons show max PP too.
3. Fallback button is full width.
4. The New Creature screen shows a preview of the chosen image.
5. Window is 820x700.
6. The look and feel is Metal and pop-up dialogs are dark (the file chooser keeps the Metal look).

## 5. OOP concepts in the new code (where to point)
- **Inheritance:** `GradientPanel`, `CardPanel` extend `JPanel`; `CreatureCard` extends `CardPanel`; `BattlePanel` and
  `NewCreaturePanel` extend `GradientPanel`. Chain: `JPanel <- CardPanel <- CreatureCard`.
- **Polymorphism:** `paintComponent` is overridden in `GradientPanel` and `CardPanel`. Swing calls it through the
  `JPanel` type and our version runs. `BattlePanel` still only knows the `Battle` interface.
- **Encapsulation:** `CreatureCard` keeps its labels and bar private; the only public way to refresh it is `update()`.
  It only reads the `Creature` (getters), never changes it. `Theme` has a private constructor and constants.
- **Composition / reuse:** `BattlePanel` has two `CreatureCard`s; every screen uses `Theme` and `CardPanel`.
- **Static members:** `Theme` (constants and helper methods needing no object).
- **Loops / conditionals:** `CreatureCard.update` (loop over statuses, `if` empty), `Theme.hpColor/typeColor`
  (`if` chains), `BattlePanel.updateScreen` (loop over moves, `if hasUsableMove`).

## 6. Beyond your course list (know these or ask)
- `Graphics2D`, `GradientPaint`, `fillRoundRect`, `RenderingHints` (drawing in `paintComponent`).
- `UIManager` (global look), `Font.deriveFont`, `Box.createVerticalStrut/Glue` (empty spacing in a BoxLayout).
- `JProgressBar` (the HP bar). A cast `(Graphics2D) g` and `(JSpinner.DefaultEditor)`.
- Lambdas (`event -> ...`) were already in your code and are still used the same way. No streams were added.

## 7. Likely defense questions
1. **Why a Theme class?** One place for colours/fonts; avoids duplicated values; static because no object is needed.
2. **Why a CreatureCard class instead of one big BattlePanel?** The enemy and the player use identical display code;
   one class, two objects. It keeps BattlePanel short and each class has one job.
3. **What does `super.paintComponent(g)` / `g.create()` do?** `super` lets Swing do its normal painting;
   `g.create()` is a private copy of the graphics so our colour/paint settings do not leak.
4. **Why `setOpaque(false)` on panels over the gradient?** An opaque panel would paint its own flat colour on top and
   hide the gradient.
5. **Did the GUI change touch the battle rules?** No. `play()`, `SingleBattle` and the logic classes are identical.
6. **Why does `CreatureCard.update()` exist?** Creatures change every turn (HP, status); `BattlePanel` calls `update()`
   after each turn so the card redraws from the current creature state.
7. **Why Metal look and feel?** Native looks ignore custom button colours.

## 8. Known limits (so nothing surprises you)
- Custom Battle still chooses creatures with two pop-up dropdowns (they are now dark-themed). A dedicated selection
  screen with sprites would be nicer but is a bigger change.
- Buttons are flat rectangles with no hover effect.
- Checked by rendering every screen headlessly and clicking through a battle; not checked on Windows/macOS.

## 9. New demo-creature images
- The six PNGs in `sprites/` (flame-chilli, double-espresso, ginger-shot, diego, lyia, leonardo) were replaced by new
  drawings. Same file names, same size (160x160), so **no code and no save-file change** was needed:
  `DemoCreatures.java` and `data/creatures.txt` already point to these paths.
- The images were drawn with a Python script (Claude), not downloaded. The guidelines ask you to credit the source of
  every image you did not make yourselves, so write in the report's sources section something like:
  "Demo creature sprites: original drawings generated with Claude (Anthropic) for this project."
- To go back to the old images, extract them again from your previous zip.
