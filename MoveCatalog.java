package creaturebattle;

/**
 * The list of moves users can choose when creating a creature.
 * createMove always returns a NEW object, so two creatures never share PP.
 */
public class MoveCatalog {

    private static final String[] MOVE_NAMES = {
            "Hot Shot",
            "Water Splash",
            "Spicy Recovery",
            "Poison Pepper",
            "Coffee Wave",
            "Green Splash",
            "Energy Boost",
            "Caffeine Shock",
            "Ginger Blast",
            "Flame Burst",
            "Fresh Ginger",
            "Ginger Weakener",
            "Power Strike",
            "Quick Hit",
            "Recovery",
            "Weakening Effect"
    };

    public static String[] getMoveNames() {
        return MOVE_NAMES.clone();
    }

    /** Creates a fresh move object using the selected name. */
    public static Move createMove(String name, String creatureType) {
        if (name == null) throw new IllegalArgumentException("Choose a move.");

        if (name.equals("Hot Shot")) return new DamageMove(name, "Fire", 40, 15);
        if (name.equals("Water Splash")) return new DamageMove(name, "Water", 35, 10);
        if (name.equals("Spicy Recovery")) return new HealingMove(name, 12, 8);
        if (name.equals("Poison Pepper")) return new StatusMove(name, StatusEffect.poison(), 8);

        if (name.equals("Coffee Wave")) return new DamageMove(name, "Water", 40, 15);
        if (name.equals("Green Splash")) return new DamageMove(name, "Grass", 35, 10);
        if (name.equals("Energy Boost")) return new HealingMove(name, 12, 8);
        if (name.equals("Caffeine Shock")) return new StatusMove(name, StatusEffect.paralysis(), 8);

        if (name.equals("Ginger Blast")) return new DamageMove(name, "Grass", 40, 15);
        if (name.equals("Flame Burst")) return new DamageMove(name, "Fire", 35, 10);
        if (name.equals("Fresh Ginger")) return new HealingMove(name, 12, 8);
        if (name.equals("Ginger Weakener")) return new StatusMove(name, StatusEffect.weaken(), 8);

        if (name.equals("Power Strike")) return new DamageMove(name, creatureType, 45, 15);
        if (name.equals("Quick Hit")) return new DamageMove(name, "Fire", 30, 12);
        if (name.equals("Recovery")) return new HealingMove(name, 15, 8);
        if (name.equals("Weakening Effect")) return new StatusMove(name, StatusEffect.weaken(), 8);

        throw new IllegalArgumentException("That move is not in the move catalogue.");
    }
}
