package creaturebattle;

/** A status effect currently affecting one creature, including its remaining actions. */
public class ActiveStatus {

    private final StatusEffect effect;
    private int actionsLeft;

    public ActiveStatus(StatusEffect effect) {
        if (effect == null) throw new IllegalArgumentException("Status effect cannot be null.");
        this.effect = effect;
        this.actionsLeft = effect.getDurationActions();
    }

    private ActiveStatus(StatusEffect effect, int actionsLeft) {
        this.effect = effect;
        this.actionsLeft = actionsLeft;
    }

    public StatusEffect getEffect() { return effect; }
    public int getActionsLeft() { return actionsLeft; }

    /** Returns a separate status snapshot for read-only display outside Creature. */
    public ActiveStatus copy() {
        return new ActiveStatus(effect, actionsLeft);
    }

    void useOneAction() {
        if (actionsLeft > 0) actionsLeft--;
    }

    void reset() {
        actionsLeft = effect.getDurationActions();
    }
}
