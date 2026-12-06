package fr.deadmansarena.model.race;

import fr.deadmansarena.model.stat.StatType;

import java.util.EnumSet;
import java.util.Set;

/**
 * Nain : un peuple des montagnes, fort et increvable.
 * Règles de la race : bonus de Force et d'Endurance, aucun malus,
 * très peu de magie mais souvent de l'Aura.
 */
public class Dwarf extends Race {
    /** Crée la race naine. */
    public Dwarf() {
    }


    /**
     * Bonus de la race : Force et Endurance.
     * Ces deux stats sont tirées entre 4 et 10 au lieu de 0 à 10.
     */
    @Override
    protected Set<StatType> bonuses() {
        return EnumSet.of(StatType.STRENGTH, StatType.ENDURANCE);
    }

    /**
     * Chance de naître avec du Mana : 10 % (les nains ont très peu de magie).
     */
    @Override
    protected double manaChance() {
        return 0.10;
    }

    /**
     * Chance de naître avec du Sacré : 5 %.
     */
    @Override
    protected double holyChance() {
        return 0.05;
    }

    /**
     * Chance de naître avec de l'Aura : 40 % (seulement s'il n'a pas de Mana).
     */
    @Override
    protected double auraChance() {
        return 0.40;
    }

    @Override
    public String getDisplayName() {
        return "Nain";
    }

    @Override
    public String getAssetName() {
        return "dwarf";
    }
}
