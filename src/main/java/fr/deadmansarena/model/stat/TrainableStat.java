package fr.deadmansarena.model.stat;

/**
 * Une stat physique (Force, Vitalité, Agilité, Endurance) : toujours utilisable, même à 0.
 */
public class TrainableStat extends Stat {
    /**
     * Crée une stat qui s'entraîne, avec sa valeur de naissance.
     *
     * @param value la valeur de départ, entre 0 et 100
     */
    public TrainableStat(int value) {
        super(value);
    }

    /** @return toujours {@code true} : une stat physique sert toujours */
    @Override
    public boolean isUsable() {
        return true;
    }
}
