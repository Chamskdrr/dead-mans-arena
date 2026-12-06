package fr.deadmansarena.model.stat;

/**
 * Une statistique d'un être (sa Force, son Mana…) : une valeur entre 0 et 100.
 * Chaque sorte de stat dit elle-même si elle est utilisable (voir {@link #isUsable()}).
 */
public abstract class Stat {
    /** Valeur maximale d'une stat, après l'entraînement. */
    public static final int MAX = 100;
    /** Valeur minimale d'une stat. */
    public static final int MIN = 0;
    private int value;

    /**
     * Crée une stat avec sa valeur de départ.
     *
     * @param value la valeur, entre {@link #MIN} et {@link #MAX}
     * @throws IllegalArgumentException si la valeur sort de ces limites
     */
    public Stat(int value) {
        if (value < MIN || value > MAX) {
            throw new IllegalArgumentException("Stat hors limites : " + value);
        } else this.value = value;
    }

    /**
     * La valeur de la stat.
     *
     * @return la valeur de la stat
     */
    public int getValue() {
        return value;
    }

    /**
     * Indique si l'être peut se servir de cette stat.
     *
     * @return {@code true} si l'être peut se servir de cette stat
     */
    public abstract boolean isUsable();
}
