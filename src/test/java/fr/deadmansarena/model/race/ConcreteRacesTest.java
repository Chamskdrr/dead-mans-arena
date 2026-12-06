package fr.deadmansarena.model.race;

import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.stat.Stats;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/** Vérifie les réglages de chaque race sur 10 000 naissances (chiffres de docs/tasks/plan.md). */
class ConcreteRacesTest {

    private static final int BIRTHS = 10_000;
    private static final double TOLERANCE = 0.02;

    private static List<Stats> births(Race race) {
        Random random = new Random(42);
        List<Stats> beings = new ArrayList<>();
        for (int i = 0; i < BIRTHS; i++) {
            beings.add(race.rollStats(random));
        }
        return beings;
    }

    private static double share(List<Stats> beings, StatType type) {
        return (double) beings.stream().filter(s -> s.get(type) > 0).count() / beings.size();
    }

    /** Part des êtres avec de l'Aura parmi ceux nés sans Mana (la seule population qui peut en avoir). */
    private static double auraShareWithoutMana(List<Stats> beings) {
        List<Stats> withoutMana = beings.stream().filter(s -> s.get(StatType.MANA) == 0).toList();
        return share(withoutMana, StatType.AURA);
    }

    private static void assertAlwaysBonus(List<Stats> beings, StatType type) {
        for (Stats stats : beings) {
            assertTrue(stats.get(type) >= Race.BONUS_MIN, type + " devrait être un bonus");
        }
    }

    private static void assertCommonRules(List<Stats> beings) {
        for (Stats stats : beings) {
            assertEquals(0, stats.get(StatType.FOREST), "seuls les elfes ont la Forêt");
            assertFalse(stats.get(StatType.MANA) > 0 && stats.get(StatType.AURA) > 0, "jamais Mana et Aura ensemble");
        }
    }

    @Test
    void northBarbarianIsStrongAndSturdy() {
        List<Stats> beings = births(new NorthBarbarian());
        assertAlwaysBonus(beings, StatType.VITALITY);
        assertAlwaysBonus(beings, StatType.STRENGTH);
        assertEquals(0.15, share(beings, StatType.MANA), TOLERANCE);
        assertEquals(0.08, share(beings, StatType.HOLY), TOLERANCE);
        assertEquals(0.45, auraShareWithoutMana(beings), TOLERANCE);
        assertCommonRules(beings);
    }

    @Test
    void southBarbarianIsSturdyAndAgile() {
        List<Stats> beings = births(new SouthBarbarian());
        assertAlwaysBonus(beings, StatType.VITALITY);
        assertAlwaysBonus(beings, StatType.AGILITY);
        assertEquals(0.15, share(beings, StatType.MANA), TOLERANCE);
        assertEquals(0.08, share(beings, StatType.HOLY), TOLERANCE);
        assertEquals(0.45, auraShareWithoutMana(beings), TOLERANCE);
        assertCommonRules(beings);
    }

    @Test
    void elfIsAgileFragileAndAlwaysHasForest() {
        List<Stats> beings = births(new Elf());
        assertAlwaysBonus(beings, StatType.AGILITY);
        assertAlwaysBonus(beings, StatType.FOREST);  // la Forêt est un bonus : jamais nulle, de 4 à 10
        for (Stats stats : beings) {
            assertTrue(stats.get(StatType.VITALITY) <= Race.MALUS_MAX, "la Vitalité est un malus");
            assertEquals(0, stats.get(StatType.HOLY), "un elfe n'a jamais de Sacré");
            assertEquals(0, stats.get(StatType.AURA), "un elfe n'a jamais d'Aura");
        }
        assertEquals(0.60, share(beings, StatType.MANA), TOLERANCE);
    }

    @Test
    void dwarfIsStrongAndEnduring() {
        List<Stats> beings = births(new Dwarf());
        assertAlwaysBonus(beings, StatType.STRENGTH);
        assertAlwaysBonus(beings, StatType.ENDURANCE);
        assertEquals(0.10, share(beings, StatType.MANA), TOLERANCE);
        assertEquals(0.05, share(beings, StatType.HOLY), TOLERANCE);
        assertEquals(0.40, auraShareWithoutMana(beings), TOLERANCE);
        assertCommonRules(beings);
    }
}
