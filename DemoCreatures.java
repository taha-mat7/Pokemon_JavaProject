// Builds the 6 default creatures used the first time the game runs.
// ROLE: a "factory" of creatures. Guidelines: at least 6 creatures, at least 2 of each type.
// CONCEPTS: static method, creating OBJECTS with "new", ARRAYS of objects, ArrayList,
//           POLYMORPHISM in an array (one Move[] holding DamageMove, HealingMove and StatusMove).

package creaturebattle;

import java.util.ArrayList;
import java.util.List;

public class DemoCreatures {

    // static: called as DemoCreatures.createAll() with no object.
    public static List<Creature> createAll() {
        List<Creature> creatures = new ArrayList<>();

        // new Creature(name, type, baseHP, hpGrowth, baseATK, atkGrowth, baseDEF, defGrowth,
        //              baseSPD, spdGrowth, level, moves)
        // "new Move[] { ... }" creates the array of 4 moves directly.
        // POLYMORPHISM: the array type is Move, but it holds different SUBCLASS objects.
        // Every creature gets its OWN new Move objects, so PP is never shared between creatures.
        creatures.add(new Creature("Flame Chilli", "Fire",
                35, 4, 13, 2, 10, 2, 12, 2, 1, new Move[] {
                    new DamageMove("Hot Shot", "Fire", 40, 15),            // name, type, power, PP
                    new DamageMove("Water Splash", "Water", 35, 10),       // type of the move != type of the creature (allowed)
                    new HealingMove("Spicy Recovery", 12, 8),              // name, HP healed, PP
                    new StatusMove("Poison Pepper", StatusEffect.poison(), 8)  // name, effect, PP
                }, "sprites/flame-chilli.png"));

        creatures.add(new Creature("Double Espresso", "Water",
                38, 4, 12, 2, 12, 2, 14, 2, 1, new Move[] {
                    new DamageMove("Coffee Wave", "Water", 40, 15),
                    new DamageMove("Green Splash", "Grass", 35, 10),
                    new HealingMove("Energy Boost", 12, 8),
                    new StatusMove("Caffeine Shock", StatusEffect.paralysis(), 8)
                }, "sprites/double-espresso.png"));

        creatures.add(new Creature("Ginger Shot", "Grass",
                36, 4, 13, 2, 11, 2, 13, 2, 1, new Move[] {
                    new DamageMove("Ginger Blast", "Grass", 40, 15),
                    new DamageMove("Flame Burst", "Fire", 35, 10),
                    new HealingMove("Fresh Ginger", 12, 8),
                    new StatusMove("Ginger Weakener", StatusEffect.weaken(), 8)
                }, "sprites/ginger-shot.png"));

        // These three use the helper below to avoid repeating the 4 moves.
        creatures.add(new Creature("Diogo", "Fire",
                42, 4, 14, 2, 12, 2, 10, 2, 1, makeMoves("Fire"), "sprites/diogo.png"));

        creatures.add(new Creature("Liah", "Water",
                40, 4, 14, 2, 11, 2, 13, 2, 1, makeMoves("Water"), "sprites/liah.png"));

        creatures.add(new Creature("Leonardo (Final Boss)", "Grass",
                48, 5, 16, 2, 14, 2, 12, 2, 1, makeMoves("Grass"), "sprites/leonardo.png"));

        return creatures;   // 2 Fire + 2 Water + 2 Grass = 6 creatures
    }

    // private helper: returns a NEW set of 4 moves each time it is called
    // (if it returned the same objects, creatures would share PP!).
    private static Move[] makeMoves(String type) {
        return new Move[] {
            new DamageMove("Power Strike", type, 45, 15),
            new DamageMove("Quick Hit", "Fire", 30, 12),
            new HealingMove("Recovery", 15, 8),
            new StatusMove("Weakening Effect", StatusEffect.weaken(), 8)
        };
    }
}

