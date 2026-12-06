package fr.deadmansarena.model.race;

import fr.deadmansarena.model.stat.StatType;

import java.util.EnumSet;
import java.util.Set;

/**
 * Barbare du Sud : un peuple de marins et de pillards, solide et vif.
 * Règles de la race : bonus de Vitalité et d'Agilité, aucun malus,
 * peu de magie mais souvent de l'Aura.
 */
public class SouthBarbarian extends Race {
    /** Crée la race des barbares du Sud. */
    public SouthBarbarian() {
    }


    /**
     * Bonus de la race : Vitalité et Agilité.
     * Ces deux stats sont tirées entre 4 et 10 au lieu de 0 à 10.
     */
    @Override
    protected Set<StatType> bonuses() {
        return EnumSet.of(StatType.VITALITY, StatType.AGILITY);
    }

    /**
     * Chance de naître avec du Mana : 15 % (la magie est rare chez les barbares).
     */
    @Override
    protected double manaChance() {
        return 0.15;
    }

    /**
     * Chance de naître avec du Sacré : 8 %.
     */
    @Override
    protected double holyChance() {
        return 0.08;
    }

    /**
     * Chance de naître avec de l'Aura : 45 % (seulement s'il n'a pas de Mana). Peuple guerrier, l'Aura est fréquente.
     */
    @Override
    protected double auraChance() {
        return 0.45;
    }

    @Override
    public String getDisplayName() {
        return "Barbare du Sud";
    }

    @Override
    public String getAssetName() {
        return "south_barbarian";
    }
}
