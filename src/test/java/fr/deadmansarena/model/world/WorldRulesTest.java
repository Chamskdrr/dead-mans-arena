package fr.deadmansarena.model.world;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Les formules du plan, vérifiées avec les exemples « stat 5 » du tableau (docs/tasks/plan.md, Formules). */
class WorldRulesTest {

    @Test
    void scalesMatchThePlan() {
        assertEquals(10, WorldRules.BIRTH_STAT_MAX);
        assertEquals(100, WorldRules.STAT_MAX);
        assertEquals(1, WorldRules.MIN_DAMAGE);
    }

    @Test
    void maxHp() {
        assertEquals(40, WorldRules.maxHp(0), "même sans Vitalité, un être a des PV");
        assertEquals(70, WorldRules.maxHp(5));
        assertEquals(100, WorldRules.maxHp(10));
    }

    @Test
    void physicalDamage() {
        assertEquals(2, WorldRules.physicalDamage(0));
        assertEquals(12, WorldRules.physicalDamage(5));
    }

    @Test
    void spellDamage() {
        assertEquals(17, WorldRules.spellDamage(5));
    }

    @Test
    void aSpellHitsHarderThanABlowAtEqualStat() {
        for (int stat = 1; stat <= WorldRules.BIRTH_STAT_MAX; stat++) {
            assertTrue(WorldRules.spellDamage(stat) > WorldRules.physicalDamage(stat), "stat " + stat);
        }
    }

    @Test
    void healAmount() {
        assertEquals(3, WorldRules.healAmount(0));
        assertEquals(13, WorldRules.healAmount(5));
    }

    @Test
    void resourcePool() {
        assertEquals(0, WorldRules.resourcePool(0), "un don verrouillé ne donne aucune ressource");
        assertEquals(15, WorldRules.resourcePool(5));
        assertEquals(30, WorldRules.resourcePool(10));
    }

    @Test
    void damageReduction() {
        assertEquals(0.0, WorldRules.damageReduction(0), 1e-9, "sans Endurance, aucune réduction");
        assertEquals(0.2, WorldRules.damageReduction(5), 1e-9);
        assertEquals(0.5, WorldRules.damageReduction(20), 1e-9);
    }

    @Test
    void damageReductionNeverReachesAllDamage() {
        assertTrue(WorldRules.damageReduction(WorldRules.STAT_MAX) < 1.0);
    }

    @Test
    void dodgeChance() {
        assertEquals(0.0, WorldRules.dodgeChance(0), 1e-9);
        assertEquals(5 / 45.0, WorldRules.dodgeChance(5), 1e-9);
    }

    @Test
    void dodgeIsCappedAtFiftyPercent() {
        assertEquals(0.5, WorldRules.MAX_DODGE);
        assertEquals(0.5, WorldRules.dodgeChance(40), 1e-9, "exactement au plafond");
        assertEquals(WorldRules.MAX_DODGE, WorldRules.dodgeChance(WorldRules.STAT_MAX), 1e-9, "sans plafond ce serait 71 %");
    }

    @Test
    void formulasStayReasonableAtStatMax() {
        // Les formules doivent tenir jusqu'à 100 sans dépasser la capacité d'un int
        assertEquals(640, WorldRules.maxHp(WorldRules.STAT_MAX));
        assertEquals(302, WorldRules.spellDamage(WorldRules.STAT_MAX));
    }
}
