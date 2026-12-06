package fr.deadmansarena.model.race;

import fr.deadmansarena.model.stat.StatType;

import java.util.EnumSet;
import java.util.Set;

/**
 * Elfe : un peuple de la forêt, agile mais fragile.
 * Règles de la race : bonus d'Agilité, malus de Vitalité, souvent du Mana,
 * jamais de Sacré ni d'Aura, mais toujours le pouvoir de la Forêt.
 */
public class Elf extends Race {
    /** Crée la race elfe. */
    public Elf() {
    }


    /**
     * Bonus de la race : Agilité.
     * Elle est tirée entre 4 et 10 au lieu de 0 à 10.
     */
    @Override
    protected Set<StatType> bonuses() {
        return EnumSet.of(StatType.AGILITY);
    }

    /**
     * Malus de la race : Vitalité (l'elfe est fragile).
     * Elle est tirée entre 0 et 6 au lieu de 0 à 10.
     */
    @Override
    protected Set<StatType> maluses() {
        return EnumSet.of(StatType.VITALITY);
    }

    /**
     * Chance de naître avec du Mana : 60 % (les elfes sont un peuple magique).
     */
    @Override
    protected double manaChance() {
        return 0.60;
    }

    /**
     * Chance de naître avec du Sacré : 0 %. Un elfe n'a jamais de Sacré, il a la Forêt à la place.
     */
    @Override
    protected double holyChance() {
        return 0;
    }

    /**
     * Chance de naître avec de l'Aura : 0 %. Un elfe n'a jamais d'Aura.
     */
    @Override
    protected double auraChance() {
        return 0;
    }

    /**
     * Règle spéciale : chaque elfe naît avec le pouvoir de la Forêt, tiré entre 4 et 10.
     * Il sert à soigner et à renforcer ses alliés.
     */
    @Override
    protected boolean hasForest() {
        return true;
    }

    @Override
    public String getDisplayName() {
        return "Elfe";
    }

    @Override
    public String getAssetName() {
        return "elf";
    }
}
