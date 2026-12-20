package creaturebattle;

/** A move that restores HP to the creature using it. */
public class HealingMove extends Move {

    private final int healingAmount;

    public HealingMove(String name, int healingAmount, int pp) {
        super(name, pp);
        this.healingAmount = healingAmount;
    }

    public int getHealingAmount() { return healingAmount; }

    @Override
    public String apply(Creature user, Creature target) {
        int before = user.getCurrentHp();
        user.heal(healingAmount);
        int actualHealing = user.getCurrentHp() - before;
        return user.getName() + " used " + getName() + " and recovered "
                + actualHealing + " HP.";
    }
}
