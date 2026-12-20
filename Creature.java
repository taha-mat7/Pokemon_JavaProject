package creaturebattle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Stores one creature's information and the rules that directly affect that creature. */
public class Creature {

    private final String name;
    private final String type;

    private final int baseHp;
    private final int hpGrowth;
    private final int baseAttack;
    private final int attackGrowth;
    private final int baseDefense;
    private final int defenseGrowth;
    private final int baseSpeed;
    private final int speedGrowth;

    private int level;
    private int currentHp;
    private final Move[] moves;
    private final List<ActiveStatus> statuses = new ArrayList<>();
    private final String spritePath;

    /** Kept for the six original demo creatures. */
    public Creature(String name, String type,
                    int baseHp, int hpGrowth,
                    int baseAttack, int attackGrowth,
                    int baseDefense, int defenseGrowth,
                    int baseSpeed, int speedGrowth,
                    int level, Move[] moves) {
        this(name, type, baseHp, hpGrowth, baseAttack, attackGrowth,
                baseDefense, defenseGrowth, baseSpeed, speedGrowth,
                level, moves, "");
    }

    /** Full constructor, including the path to the creature's sprite image. */
    public Creature(String name, String type,
                    int baseHp, int hpGrowth,
                    int baseAttack, int attackGrowth,
                    int baseDefense, int defenseGrowth,
                    int baseSpeed, int speedGrowth,
                    int level, Move[] moves, String spritePath) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Creature name cannot be empty.");
        }
        if (!TypeChart.isValidType(type)) {
            throw new IllegalArgumentException("Creature type is not valid.");
        }
        if (baseHp <= 0 || baseAttack <= 0 || baseDefense <= 0 || baseSpeed <= 0) {
            throw new IllegalArgumentException("Base stats must be greater than zero.");
        }
        if (hpGrowth < 0 || attackGrowth < 0 || defenseGrowth < 0 || speedGrowth < 0) {
            throw new IllegalArgumentException("Growth values cannot be negative.");
        }
        if (level < 1 || level > 20) {
            throw new IllegalArgumentException("Level must be between 1 and 20.");
        }
        if (moves == null || moves.length != 4) {
            throw new IllegalArgumentException("A creature must have exactly four moves.");
        }
        for (Move move : moves) {
            if (move == null) throw new IllegalArgumentException("A move cannot be empty.");
        }

        this.name = name.trim();
        this.type = type;
        this.baseHp = baseHp;
        this.hpGrowth = hpGrowth;
        this.baseAttack = baseAttack;
        this.attackGrowth = attackGrowth;
        this.baseDefense = baseDefense;
        this.defenseGrowth = defenseGrowth;
        this.baseSpeed = baseSpeed;
        this.speedGrowth = speedGrowth;
        this.level = level;
        this.moves = moves.clone();
        this.spritePath = spritePath == null ? "" : spritePath;
        this.currentHp = baseHp + hpGrowth * level;
    }

    // Basic information
    public String getName() { return name; }
    public String getType() { return type; }
    public int getLevel() { return level; }
    public String getSpritePath() { return spritePath; }

    // Base and growth values are needed when saving the creature.
    public int getBaseHp() { return baseHp; }
    public int getHpGrowth() { return hpGrowth; }
    public int getBaseAttack() { return baseAttack; }
    public int getAttackGrowth() { return attackGrowth; }
    public int getBaseDefense() { return baseDefense; }
    public int getDefenseGrowth() { return defenseGrowth; }
    public int getBaseSpeed() { return baseSpeed; }
    public int getSpeedGrowth() { return speedGrowth; }

    // Current statistics are calculated from base + growth * level.
    public int getMaxHp() { return baseHp + hpGrowth * level; }

    public int getAttack() {
        double multiplier = 1.0;
        for (ActiveStatus status : statuses) {
            multiplier *= status.getEffect().getAttackMultiplier();
        }
        return (int) Math.round((baseAttack + attackGrowth * level) * multiplier);
    }

    public int getDefense() { return baseDefense + defenseGrowth * level; }
    public int getSpeed() { return baseSpeed + speedGrowth * level; }
    public int getCurrentHp() { return currentHp; }

    /** Returns a copy of the array so outside classes cannot replace the creature's moves. */
    public Move[] getMoves() { return moves.clone(); }

    /** Returns a read-only copy so outside classes cannot add or remove statuses. */
    public List<ActiveStatus> getStatuses() {
        List<ActiveStatus> copies = new ArrayList<>();
        for (ActiveStatus status : statuses) copies.add(status.copy());
        return Collections.unmodifiableList(copies);
    }

    public boolean isFainted() { return currentHp <= 0; }

    public void takeDamage(int amount) {
        currentHp = Math.max(0, currentHp - Math.max(0, amount));
    }

    public void heal(int amount) {
        currentHp = Math.min(getMaxHp(), currentHp + Math.max(0, amount));
    }

    /** Applying the same status again refreshes its duration instead of stacking it. */
    public void addStatus(StatusEffect effect) {
        if (effect == null) throw new IllegalArgumentException("Status effect cannot be null.");
        for (ActiveStatus active : statuses) {
            if (active.getEffect().getKind() == effect.getKind()) {
                active.reset();
                return;
            }
        }
        statuses.add(new ActiveStatus(effect));
    }

    public boolean hasStatus(StatusEffect.Kind kind) {
        for (ActiveStatus active : statuses) {
            if (active.getEffect().getKind() == kind) return true;
        }
        return false;
    }

    /** Each status's skip probability is checked separately. */
    public boolean shouldSkipAction() {
        for (ActiveStatus active : statuses) {
            double chance = active.getEffect().getSkipChance();
            if (chance > 0 && Math.random() < chance) return true;
        }
        return false;
    }

    /** Applies status damage, decreases each duration and removes expired statuses. */
    public List<String> finishAction() {
        List<String> messages = new ArrayList<>();

        for (int i = statuses.size() - 1; i >= 0; i--) {
            ActiveStatus active = statuses.get(i);
            StatusEffect effect = active.getEffect();

            if (effect.getDamageFraction() > 0) {
                int damage = (int) Math.floor(getMaxHp() * effect.getDamageFraction());
                damage = Math.max(1, damage);
                takeDamage(damage);
                messages.add(name + " takes " + damage + " "
                        + effect.getName().toLowerCase() + " damage.");

                if (isFainted()) return messages;
            }

            active.useOneAction();
            if (active.getActionsLeft() == 0) {
                messages.add(name + " is no longer affected by " + effect.getName() + ".");
                statuses.remove(i);
            }
        }

        return messages;
    }

    /** Called before each battle: HP and PP are restored and statuses are cleared. */
    public void resetForBattle() {
        currentHp = getMaxHp();
        statuses.clear();
        for (Move move : moves) move.restorePP();
    }

    public void levelUp() {
        if (level < 20) {
            level++;
            currentHp = getMaxHp();
        }
    }
}
