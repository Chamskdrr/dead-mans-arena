package fr.deadmansarena.model.race;

import fr.deadmansarena.model.stat.StatType;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Vérifie les chiffres des royaumes des nobles déchus (docs/tasks/plan.md). */
class KingdomTest {

    @Test
    void veyrathIsEnduringButSlow() {
        assertEquals(Set.of(StatType.ENDURANCE), Kingdom.VEYRATH.bonuses());
        assertEquals(Set.of(StatType.AGILITY), Kingdom.VEYRATH.maluses());
    }

    @Test
    void drakerIsStrongAndGiftedForAura() {
        assertEquals(Set.of(StatType.STRENGTH), Kingdom.DRAKER.bonuses());
        assertEquals(Set.of(StatType.AGILITY), Kingdom.DRAKER.maluses());
        assertEquals(0.60, Kingdom.DRAKER.auraChance());
    }

    @Test
    void vaelithIsGiftedForManaButWeak() {
        assertTrue(Kingdom.VAELITH.bonuses().isEmpty());
        assertEquals(Set.of(StatType.STRENGTH), Kingdom.VAELITH.maluses());
        assertEquals(0.60, Kingdom.VAELITH.manaChance());
        assertEquals(Human.NOBLE_MANA_MIN, Kingdom.VAELITH.manaMin());
    }

    @Test
    void onlyVaelithHasStrongerMana() {
        assertEquals(Race.LATENT_MIN, Kingdom.VEYRATH.manaMin());
        assertEquals(Race.LATENT_MIN, Kingdom.DRAKER.manaMin());
    }

    @Test
    void bonusAndMalusAreNeverTheSameStat() {
        for (Kingdom kingdom : Kingdom.values()) {
            for (StatType type : kingdom.bonuses()) {
                assertFalse(kingdom.maluses().contains(type), kingdom + " a " + type + " en bonus et en malus");
            }
        }
    }

    @Test
    void everyChanceIsAProbability() {
        for (Kingdom kingdom : Kingdom.values()) {
            assertTrue(kingdom.manaChance() >= 0 && kingdom.manaChance() <= 1, kingdom.toString());
            assertTrue(kingdom.auraChance() >= 0 && kingdom.auraChance() <= 1, kingdom.toString());
        }
    }

    @Test
    void rollGivesEachKingdomAThird() {
        int draws = 30_000;
        Map<Kingdom, Integer> counts = new EnumMap<>(Kingdom.class);
        Random random = new Random(42);
        for (int i = 0; i < draws; i++) {
            counts.merge(Kingdom.roll(random), 1, Integer::sum);
        }
        for (Kingdom kingdom : Kingdom.values()) {
            double share = (double) counts.getOrDefault(kingdom, 0) / draws;
            assertEquals(1.0 / 3, share, 0.02, kingdom + " ne sort pas un tiers du temps");
        }
    }

    @Test
    void rollWithSameSeedGivesSameKingdom() {
        assertEquals(Kingdom.roll(new Random(7)), Kingdom.roll(new Random(7)));
    }
}
