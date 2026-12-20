package creaturebattle;

/**
 * Describes what a status effect does.
 * This object does not store a countdown; ActiveStatus stores the countdown.
 */
public class StatusEffect {

    public enum Kind {
        POISON, PARALYSIS, WEAKEN
    }

    private final String name;
    private final Kind kind;
    private final double damageFraction;
    private final double skipChance;
    private final double attackMultiplier;
    private final int durationActions;

    public StatusEffect(String name, Kind kind, double damageFraction,
                        double skipChance, double attackMultiplier, int durationActions) {
        this.name = name;
        this.kind = kind;
        this.damageFraction = damageFraction;
        this.skipChance = skipChance;
        this.attackMultiplier = attackMultiplier;
        this.durationActions = durationActions;
    }

    public String getName() { return name; }
    public Kind getKind() { return kind; }
    public double getDamageFraction() { return damageFraction; }
    public double getSkipChance() { return skipChance; }
    public double getAttackMultiplier() { return attackMultiplier; }
    public int getDurationActions() { return durationActions; }

    public static StatusEffect poison() {
        return new StatusEffect("Poison", Kind.POISON, 1.0 / 8.0, 0.0, 1.0, 3);
    }

    public static StatusEffect paralysis() {
        return new StatusEffect("Paralysis", Kind.PARALYSIS, 0.0, 0.25, 1.0, 3);
    }

    public static StatusEffect weaken() {
        return new StatusEffect("Weaken", Kind.WEAKEN, 0.0, 0.0, 0.5, 3);
    }

    public static StatusEffect fromKind(Kind kind) {
        if (kind == Kind.POISON) return poison();
        if (kind == Kind.PARALYSIS) return paralysis();
        if (kind == Kind.WEAKEN) return weaken();
        throw new IllegalArgumentException("Unknown status effect.");
    }
}
