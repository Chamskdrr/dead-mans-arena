package fr.deadmansarena.model.stat;

/**
 * Un don de naissance (Mana, Aura, Sacré, Forêt) : à 0, il est verrouillé à vie.
 */
public class LatentStat extends Stat {
    /**
     * Crée un don (stat qui ne s'entraîne pas) avec sa valeur de naissance.
     *
     * @param value la valeur de départ, entre 0 et 100
     */
    public LatentStat(int value) {
        super(value);
    }

    /** @return {@code true} seulement si la valeur est au-dessus de 0 */
    @Override
    public boolean isUsable() {
        return getValue() > MIN;
    }
}
