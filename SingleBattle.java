// FILE 10 of 14 - the one-against-one battle: the rules of a TURN.
// ROLE: runs the turn: enemy move choice, who acts first, the 5 steps of an action, winner, level-up.
//       Every rule about a creature or a move stays in Creature/Move; this class only orders them.
// CONCEPTS: implementing an INTERFACE (POLYMORPHISM), encapsulation, ArrayList, LOOPS,
//           CONDITIONALS (if/else, &&, ||), randomness, calling methods on objects.

package creaturebattle;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;   // generates random numbers/booleans

// "implements Battle" = "I promise to write every method that Battle lists".
// The compiler refuses to compile if one is missing.
public class SingleBattle implements Battle {

    private final Creature player;                     // user's creature
    private final Creature enemy;                      // computer's creature
    private final Random random = new Random();        // one random generator for this battle
    private final List<String> lastMessages = new ArrayList<>();  // messages of the current turn

    // ONE shared fallback move for everybody: it never spends PP and nothing in it changes,
    // so sharing it is safe (the guidelines allow it as the only exception).
    // Type "Neutral" is not in TypeChart -> findType returns -1 -> multiplier x1 (your design decision).
    // Integer.MAX_VALUE = biggest int (~2 billion): practically infinite PP.
    private final Move fallbackMove =
            new DamageMove("Fallback Attack", "Neutral", 20, Integer.MAX_VALUE);

    // CONSTRUCTOR: receives the two creatures and prepares them (rule 4.8).
    public SingleBattle(Creature player, Creature enemy) {
        this.player = player;
        this.enemy = enemy;
        player.resetForBattle();   // full HP, full PP, no statuses
        enemy.resetForBattle();
    }

    // Plays ONE turn. The GUI calls it once per button click (no waiting loop = Swing doesn't freeze).
    @Override
    public void playTurn(Move playerMove) {
        lastMessages.clear();          // new turn = new messages
        if (isOver()) return;          // safety: nothing to play after the end

        Move enemyMove = chooseEnemyMove();

        // Who goes first? Higher speed. On a tie: random true/false (new coin flip every turn).
        // "||" = OR, "&&" = AND. Parentheses group the tie condition.
        boolean playerFirst = player.getSpeed() > enemy.getSpeed()
                || (player.getSpeed() == enemy.getSpeed() && random.nextBoolean());

        // CONDITIONAL with two branches. The second creature only acts if the first didn't end the battle.
        if (playerFirst) {
            performAction(player, enemy, playerMove);
            if (!isOver()) performAction(enemy, player, enemyMove);
        } else {
            performAction(enemy, player, enemyMove);
            if (!isOver()) performAction(player, enemy, playerMove);
        }

        // End of turn: if someone fainted, announce the winner and level it up.
        if (isOver()) {
            Creature winner = getWinner();
            lastMessages.add(winner.getName() + " wins the battle!");
            winner.levelUp();
        }
    }

    // Enemy picks RANDOMLY among moves that still have PP; fallback if none (section 4.6).
    private Move chooseEnemyMove() {
        List<Move> available = new ArrayList<>();
        for (Move move : enemy.getMoves()) {          // LOOP over the 4 moves
            if (move.hasPP()) available.add(move);    // keep only the usable ones
        }
        if (available.isEmpty()) return fallbackMove;
        return available.get(random.nextInt(available.size()));  // random index from 0 to size-1
    }

    // One creature acts. Order from the guidelines: skip check -> use move -> status damage -> countdown.
    private void performAction(Creature user, Creature target, Move move) {
        if (user.isFainted()) return;   // a fainted creature can't act

        if (user.shouldSkipAction()) {  // step 1: paralysis check
            lastMessages.add(user.getName() + " is paralysed and skips its action.");
        } else {
            // "!=" on objects compares IDENTITY ("is it literally the shared fallback object?").
            // The fallback never spends PP.
            if (move != fallbackMove) move.usePP();
            // POLYMORPHISM: we don't know if "move" is damage, healing or status. Java decides at runtime.
            lastMessages.add(move.apply(user, target));
            if (target.isFainted()) return;   // knockout: battle ends NOW, no status damage
        }

        // Steps 3-5: status damage + countdown + removal (also runs after a skipped action).
        lastMessages.addAll(user.finishAction());
    }

    // Redundant helper (could be removed): only returns the shared fallback.
    private Move getPlayerFallback() {
        return fallbackMove;
    }

    // ---------- Methods required by the Battle interface ----------
    @Override
    public boolean isOver() {
        return player.isFainted() || enemy.isFainted();
    }

    @Override
    public Creature getWinner() {
        if (player.isFainted() && !enemy.isFainted()) return enemy;
        if (enemy.isFainted() && !player.isFainted()) return player;
        return null;   // nobody has fainted yet (or both - cannot happen in this design)
    }

    // One-line methods. @Override placed on the same line.
    @Override public Creature getPlayer() { return player; }
    @Override public Creature getEnemy() { return enemy; }

    // Returns a COPY of the list: outsiders can read the messages but cannot modify our internal list.
    @Override public List<String> getLastMessages() { return new ArrayList<>(lastMessages); }

    @Override
    public Move getFallbackMove() { return getPlayerFallback(); }
}
