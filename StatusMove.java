package creaturebattle;

/** A move that applies one status effect to the target creature. */
public class StatusMove extends Move {

    private final StatusEffect effect;

    public StatusMove(String name, StatusEffect effect, int pp) {
        super(name, pp);
        if (effect == null) throw new IllegalArgumentException("Status effect cannot be null.");
        this.effect = effect;
    }

    public StatusEffect getEffect() { return effect; }

    @Override
    public String apply(Creature user, Creature target) {
        target.addStatus(effect);
        return user.getName() + " used " + getName() + ". "
                + target.getName() + " is now affected by " + effect.getName() + ".";
    }
}
