package fr.deadmansarena.model.race;

import fr.deadmansarena.model.stat.StatType;

import java.util.EnumSet;
import java.util.Random;
import java.util.Set;

/**
 * Les 3 royaumes humains d'où peut venir un noble déchu. Chacun a un point fort et un point faible.
 * Ordre des nombres : chance de Mana, chance d'Aura, minimum du Mana, bonus, malus.
 */
public enum Kingdom {
    /** L'Empire : des survivants des complots et des guerres. Endurants, mais peu agiles. */
    VEYRATH(0.30, 0.30, Race.LATENT_MIN, EnumSet.of(StatType.ENDURANCE), EnumSet.of(StatType.AGILITY)),
    /** Les chevaliers, sang du libérateur : forts, peu agiles et souvent doués pour l'Aura. */
    DRAKER(0.15, 0.60, Race.LATENT_MIN, EnumSet.of(StatType.STRENGTH), EnumSet.of(StatType.AGILITY)),
    /** Les savants : souvent un Mana puissant (4 à 10), mais peu de force. */
    VAELITH(0.60, 0.30, Human.NOBLE_MANA_MIN, EnumSet.noneOf(StatType.class), EnumSet.of(StatType.STRENGTH));

    private final double manaChance;
    private final double auraChance;
    private final int manaMin;
    private final Set<StatType> bonuses;
    private final Set<StatType> maluses;

    Kingdom(double manaChance, double auraChance, int manaMin, Set<StatType> bonuses, Set<StatType> maluses) {
        this.manaChance = manaChance;
        this.auraChance = auraChance;
        this.manaMin = manaMin;
        this.bonuses = bonuses;
        this.maluses = maluses;
    }

    /**
     * La chance qu'un noble de ce royaume naisse avec du Mana.
     *
     * @return la chance qu'un noble de ce royaume naisse avec du Mana
     */
    public double manaChance() {
        return manaChance;
    }

    /**
     * La chance qu'un noble de ce royaume naisse avec de l'Aura (seulement sans Mana).
     *
     * @return la chance qu'il naisse avec de l'Aura (seulement sans Mana)
     */
    public double auraChance() {
        return auraChance;
    }

    /**
     * Le minimum de Mana d'un noble de ce royaume, quand il en a reçu.
     *
     * @return le minimum de son Mana quand il l'a reçu
     */
    public int manaMin() {
        return manaMin;
    }

    /**
     * Les stats physiques fortes d'un noble de ce royaume (tirées de 4 à 10).
     *
     * @return ses stats physiques fortes (tirées de 4 à 10)
     */
    public Set<StatType> bonuses() {
        return bonuses;
    }

    /**
     * Les stats physiques faibles d'un noble de ce royaume (tirées de 0 à 6).
     *
     * @return ses stats physiques faibles (tirées de 0 à 6)
     */
    public Set<StatType> maluses() {
        return maluses;
    }

    /**
     * Tire un royaume au hasard : un tiers de chances chacun.
     *
     * @param random le générateur de hasard
     * @return le royaume tiré
     */
    public static Kingdom roll(Random random) {
        // values() : le tableau de tous les royaumes ; nextInt(n) tire un indice de 0 à n − 1,
        // donc un royaume au hasard, chacun avec la même chance
        return values()[random.nextInt(values().length)];
    }

}
