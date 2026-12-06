package fr.deadmansarena.model.race;

import java.util.Random;

/**
 * Les 5 origines d'un humain, avec leur part dans la population et leurs chances de dons.
 * Ordre des nombres : part, chance de Mana, chance de Sacré, chance d'Aura.
 */
public enum HumanOrigin {
    /** Roturier : l'origine la plus courante. */
    COMMONER(0.35, 0.30, 0.15, 0.30),
    /** Enfant des bas-fonds : rarement du Sacré. */
    GUTTER(0.25, 0.30, 0.05, 0.30),
    /** Mercenaire : plus souvent de l'Aura. */
    MERCENARY(0.20, 0.30, 0.15, 0.50),
    /** Noble déchu : plus souvent du Mana, et un royaume d'origine. */
    FALLEN_NOBLE(0.10, 0.60, 0.15, 0.30),
    /** Enfant de l'Église : a toujours du Sacré. */
    CHURCH(0.10, 0.30, 1.00, 0.30);

    private final double share;
    private final double manaChance;
    private final double holyChance;
    private final double auraChance;

    HumanOrigin(double share, double manaChance, double holyChance, double auraChance) {
        this.share = share;
        this.manaChance = manaChance;
        this.holyChance = holyChance;
        this.auraChance = auraChance;
    }

    /**
     * La part des humains qui naissent avec cette origine (0.35 = 35 %).
     *
     * @return la part des humains qui naissent avec cette origine (0.35 = 35 %)
     */
    public double share() {
        return share;
    }

    /**
     * La chance de naître avec du Mana.
     *
     * @return la chance de naître avec du Mana
     */
    public double manaChance() {
        return manaChance;
    }

    /**
     * La chance de naître avec du Sacré.
     *
     * @return la chance de naître avec du Sacré
     */
    public double holyChance() {
        return holyChance;
    }

    /**
     * La chance de naître avec de l'Aura (seulement sans Mana).
     *
     * @return la chance de naître avec de l'Aura (seulement sans Mana)
     */
    public double auraChance() {
        return auraChance;
    }

    /**
     * Tire une origine au hasard, selon la part de chacune (principe de la roulette :
     * la bille tombe plus souvent dans les grandes cases, comme les civils).
     *
     * @param random le générateur de hasard
     * @return l'origine tirée
     */
    public static HumanOrigin roll(Random random) {
        double ball = random.nextDouble();
        double sum = 0;
        // La bille tombe entre 0 et 1. On additionne les parts dans l'ordre (0,35 ; 0,60 ; 0,80…) :
        // la première origine dont le total dépasse la bille est tirée (plus la part est grande, plus la case est large)
        for (HumanOrigin origin : values()) {
            sum += origin.share();
            if (ball < sum) {
                return origin;
            }
        }
        return CHURCH;  // sécurité : n'arrive jamais si les parts font bien 1
    }
}
