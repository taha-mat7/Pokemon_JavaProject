// FILE 9 of 14 - the CONTRACT of a battle (an interface).
// ROLE: lists WHAT any battle format must be able to do, without saying HOW.
//       The GUI (BattlePanel) only knows this type, so a new format (2v2, teams...) is just
//       a new class that implements Battle - the GUI doesn't change.
// CONCEPTS: INTERFACE (-> second POLYMORPHISM requirement), abstraction, methods without body.

package creaturebattle;

import java.util.List;

// "interface" = a class with ONLY method signatures (no fields, no method bodies).
// Methods in an interface are automatically public and abstract.
public interface Battle {
    void playTurn(Move playerMove);   // plays ONE full turn (the enemy chooses its own move inside)
    boolean isOver();                 // true when a creature has fainted
    Creature getWinner();             // who won (null while the battle is still going)
    Creature getPlayer();             // the creature the user controls (the screen shows it)
    Creature getEnemy();              // the creature the computer controls
    List<String> getLastMessages();   // what happened in the last turn
    Move getFallbackMove();           // extra method: the screen needs the shared fallback attack when PP runs out
}
