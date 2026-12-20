package creaturebattle;

/** A move that damages the target creature. */
public class DamageMove extends Move {

    private final String type;
    private final int power;

    public DamageMove(String name, String type, int power, int pp) {
        super(name, pp);
        if (!TypeChart.isValidType(type) && !"Neutral".equalsIgnoreCase(type)) {
            throw new IllegalArgumentException("Damage move type is not valid.");
        }
        this.type = type;
        this.power = power;
    }

    public String getType() { return type; }
    public int getPower() { return power; }

    @Override
    public String apply(Creature user, Creature target) {
        double typeMultiplier = TypeChart.getMultiplier(type, target.getType());
        double damageValue = power * ((double) user.getAttack() / target.getDefense())
                * typeMultiplier * ((double) user.getLevel() + 4) / 25.0;
        int damage = Math.max(1, (int) Math.round(damageValue));
        target.takeDamage(damage);

        return user.getName() + " used " + getName() + " and dealt "
                + damage + " damage to " + target.getName() + ".";
    }
}
