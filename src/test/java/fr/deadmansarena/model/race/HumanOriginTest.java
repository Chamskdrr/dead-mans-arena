package fr.deadmansarena.model.race;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Vérifie les chiffres des origines humaines (docs/tasks/plan.md). */
class HumanOriginTest {

    @Test
    void sharesAddUpToOne() {
        double total = 0;
        for (HumanOrigin origin : HumanOrigin.values()) {
            total += origin.share();
        }
        assertEquals(1.0, total, 1e-9, "chaque humain a une et une seule origine");
    }

    @Test
    void churchAlwaysHasHoly() {
        assertEquals(1.0, HumanOrigin.CHURCH.holyChance());
    }

    @Test
    void fallenNobleIsGiftedForMana() {
        assertEquals(0.60, HumanOrigin.FALLEN_NOBLE.manaChance());
    }

    @Test
    void mercenaryIsGiftedForAura() {
        assertEquals(0.50, HumanOrigin.MERCENARY.auraChance());
    }

    @Test
    void rollFollowsTheShares() {
        int births = 20_000;
        java.util.Map<HumanOrigin, Integer> counts = new java.util.EnumMap<>(HumanOrigin.class);
        java.util.Random random = new java.util.Random(42);
        for (int i = 0; i < births; i++) {
            counts.merge(HumanOrigin.roll(random), 1, Integer::sum);
        }
        for (HumanOrigin origin : HumanOrigin.values()) {
            double share = (double) counts.getOrDefault(origin, 0) / births;
            assertEquals(origin.share(), share, 0.02, origin + " ne sort pas assez souvent, ou trop");
        }
    }

    @Test
    void rollWithSameSeedGivesSameOrigin() {
        assertEquals(HumanOrigin.roll(new java.util.Random(7)), HumanOrigin.roll(new java.util.Random(7)));
    }

    @Test
    void everyChanceIsAProbability() {
        for (HumanOrigin origin : HumanOrigin.values()) {
            for (double chance : new double[]{origin.share(), origin.manaChance(), origin.holyChance(), origin.auraChance()}) {
                assertTrue(chance >= 0 && chance <= 1, origin + " : " + chance + " n'est pas entre 0 et 1");
            }
        }
    }
}
