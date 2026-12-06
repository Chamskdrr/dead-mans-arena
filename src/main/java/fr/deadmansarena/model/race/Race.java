package fr.deadmansarena.model.race;

import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.stat.Stats;

import java.util.EnumSet;
import java.util.Random;
import java.util.Set;

/**
 * Une race : elle sait tirer les stats d'un être à sa naissance.
 * La recette est écrite une seule fois ici ({@link #rollStats(Random)}) ; chaque race fille
 * ne donne que ses réglages (bonus, malus, chances de dons).
 */
public abstract class Race {
    /** Constructeur commun des races (une race se crée toujours par une classe fille : Dwarf, Elf…). */
    protected Race() {
    }

    /**
     * Valeur maximale d'une stat à la naissance.
     */
    public static final int BIRTH_MAX = 10;
    /**
     * Valeur minimale d'une stat bonus.
     */
    public static final int BONUS_MIN = 4;
    /**
     * Valeur maximale d'une stat malus.
     */
    public static final int MALUS_MAX = 6;
    /**
     * Valeur minimale d'un don présent.
     */
    public static final int LATENT_MIN = 1;
    /**
     * Valeur maximale du Sacré, quand il est présent.
     */
    public static final int HOLY_MAX = 4;

    /**
     * La chance de naître avec du Mana, entre 0 et 1.
     *
     * @return la chance de naître avec du Mana, entre 0 et 1
     */
    protected abstract double manaChance();

    /**
     * La chance de naître avec du Sacré, entre 0 et 1.
     *
     * @return la chance de naître avec du Sacré, entre 0 et 1
     */
    protected abstract double holyChance();

    /**
     * La chance de naître avec de l'Aura (seulement sans Mana), entre 0 et 1.
     *
     * @return la chance de naître avec de l'Aura (seulement sans Mana), entre 0 et 1
     */
    protected abstract double auraChance();

    /**
     * Chaque race donne son propre nom (polymorphisme) : l'écran appelle {@code race.getDisplayName()}
     * sans savoir de quelle race il s'agit.
     *
     * @return le nom de la race affiché au joueur, en français (« Nain », « Barbare du Nord »…)
     */
    public abstract String getDisplayName();

    /**
     * Le nom de la race dans les fichiers d'images, sans libGDX (juste un texte) :
     * {@code assets/backgrounds/birth_<nom>.png} et {@code assets/characters/<nom>/}.
     *
     * @return le nom en minuscules, avec des « _ » (« dwarf », « north_barbarian »…)
     */
    public abstract String getAssetName();

    /**
     * Indique si la race a toujours la Forêt (seulement l'elfe).
     *
     * @return {@code true} si la race a toujours la Forêt (seulement l'elfe)
     */
    protected boolean hasForest() {
        return false;
    }

    /**
     * Minimum d'une stat physique normale (ni bonus ni malus) à la naissance.
     * Le mercenaire, entraîné depuis l'enfance, le remontera à 2.
     *
     * @return 0 par défaut
     */
    protected int normalMin() {
        return 0;
    }

    /**
     * Minimum du Mana quand l'être l'a reçu. Jamais 0 : à 0, il perdrait son don à vie.
     * Le noble déchu le remontera à 4.
     *
     * @return 1 par défaut
     */
    protected int manaMin() {
        return LATENT_MIN;
    }

    /**
     * Minimum du Sacré quand l'être l'a reçu. Jamais 0, pour la même raison que le Mana.
     * L'Église le remontera à 3.
     *
     * @return 1 par défaut
     */
    protected int holyMin() {
        return LATENT_MIN;
    }

    /**
     * Maximum du Sacré à la naissance. L'Église le montera à 8.
     *
     * @return 4 par défaut
     */
    protected int holyMax() {
        return HOLY_MAX;
    }

    /**
     * Tire un nombre au hasard.
     *
     * @param random le générateur de hasard
     * @param min    la plus petite valeur possible
     * @param max    la plus grande valeur possible
     * @return un nombre entre {@code min} et {@code max}, les deux inclus
     */
    protected int roll(Random random, int min, int max) {
        // nextInt(n) tire de 0 à n − 1 : avec n = max − min + 1, on obtient 0 à max − min, puis + min donne
        // min à max INCLUS (sans le + 1, max ne sortirait jamais)
        return min + random.nextInt(max - min + 1);
    }

    /**
     * Les stats physiques fortes de la race (aucune par défaut).
     *
     * @return les stats physiques fortes de la race (aucune par défaut)
     */
    protected Set<StatType> bonuses() {
        return EnumSet.noneOf(StatType.class);
    }

    /**
     * Les stats physiques faibles de la race (aucune par défaut).
     *
     * @return les stats physiques faibles de la race (aucune par défaut)
     */
    protected Set<StatType> maluses() {
        return EnumSet.noneOf(StatType.class);
    }

    /**
     * Tire toutes les stats d'un être qui naît.
     * D'abord les 4 stats physiques, puis les dons : Mana, Sacré, Aura (seulement sans Mana) et Forêt.
     *
     * @param random le générateur de hasard (une graine fixe donne toujours le même être)
     * @return la fiche de stats du nouvel être
     */
    public Stats rollStats(Random random) {
        Stats stats = new Stats();
        // 1. Les stats physiques : bonus 4-10, malus 0-6, normale normalMin()-10
        for (StatType type : StatType.values()) {
            if (!type.isLatent()) {          // le type n'est PAS latent
                int value;
                if (bonuses().contains(type)) {      // le type est dans les bonus
                    value = roll(random, BONUS_MIN, BIRTH_MAX);
                } else if (maluses().contains(type)) { // le type est dans les malus
                    value = roll(random, 0, MALUS_MAX);
                } else {
                    value = roll(random, normalMin(), BIRTH_MAX);
                }
                stats.set(type, value);
            }
        }
        // 2. Les dons : chacun a sa chance d'apparaître, sinon il reste à 0
        // nextDouble() tire un nombre entre 0 et 1 : il est plus petit que 0,3 dans 30 % des cas.
        // « tirage < chance » est donc la façon de dire « avec cette probabilité »
        if (random.nextDouble() < manaChance()) {
            stats.set(StatType.MANA, roll(random, manaMin(), BIRTH_MAX));
        }
        if (random.nextDouble() < holyChance()) {
            stats.set(StatType.HOLY, roll(random, holyMin(), holyMax()));
        }
        // l'Aura est l'opposée du Mana : on ne la tire que si l'être n'a pas de Mana
        if (stats.get(StatType.MANA) == 0 && random.nextDouble() < auraChance()) {
            stats.set(StatType.AURA, roll(random, LATENT_MIN, BIRTH_MAX));
        }
        if (hasForest()) {
            stats.set(StatType.FOREST, roll(random, BONUS_MIN, BIRTH_MAX));
        }

        return stats;
    }

}
