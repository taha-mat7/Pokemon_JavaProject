// FILE 4 of 14 - the PARENT of all moves. THE most important file for polymorphism.
// ROLE: defines what EVERY move has (name, PP) and forces every subclass to implement apply().
// CONCEPTS: ABSTRACT class, ABSTRACT method (-> POLYMORPHISM), encapsulation, constructor,
//           methods, conditional instructions.
// WHY ABSTRACT: "a generic Move" makes no sense on its own - only damage/healing/status moves do.
//           "abstract" forbids writing new Move(...). Only the subclasses can be created.

package creaturebattle;

public abstract class Move {

    // ENCAPSULATION: all private. Only Move's own methods can change currentPP,
    // so no other class can accidentally give a move infinite PP.
    private final String name;   // never changes -> final
    private final int maxPP;     // never changes -> final
    private int currentPP;       // changes every time the move is used

    // CONSTRUCTOR: called by the subclasses with "super(name, pp)".
    public Move(String name, int maxPP) {
        this.name = name;
        this.maxPP = maxPP;
        this.currentPP = maxPP;  // a move starts with full PP
    }

    // Getters (read access). PP is changed only through usePP() and restorePP().
    public String getName() { return name; }
    public int getCurrentPP() { return currentPP; }
    public int getMaxPP() { return maxPP; }

    // Returns true/false: used by the GUI to disable buttons and by the enemy to choose a move.
    public boolean hasPP() { return currentPP > 0; }

    // Spends 1 PP. The "if" is a safety check so PP never goes negative.
    public void usePP() {
        if (currentPP > 0) currentPP--;
    }

    // Called at the start of every battle (guidelines: PP is never saved, always full at start).
    public void restorePP() {
        currentPP = maxPP;
    }

    // THE POLYMORPHISM LINE. An abstract method has NO body (ends with ";").
    // Every subclass MUST write its own version. The battle only calls move.apply(user, target)
    // and never needs to know if it's a DamageMove, HealingMove or StatusMove.
    // Returns the message that describes what happened (shown on screen).
    public abstract String apply(Creature user, Creature target);
}
