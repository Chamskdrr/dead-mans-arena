package fr.deadmansarena.model.being;

import fr.deadmansarena.model.race.Dwarf;
import fr.deadmansarena.model.race.Race;
import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.stat.Stats;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Vérifie l'identité et les points de vie d'un être (docs/tasks/plan.md, « Formules »). */
class BeingTest {

    /** Être de test : Being est abstrait, on crée donc une classe fille vide. */
    private static class TestBeing extends Being {
        TestBeing(String name, Gender gender, Race race, Stats stats) {
            super(name, gender, race, stats);
        }
    }

    /** Un être dont on choisit la Vitalité (les autres stats restent à 0). */
    private static Being withVitality(int vitality) {
        Stats stats = new Stats();
        stats.set(StatType.VITALITY, vitality);
        return new TestBeing("Dorin de la lignée de Borrek", Gender.MALE, new Dwarf(), stats);
    }

    // --- Identité ---

    @Test
    void keepsItsIdentity() {
        Race race = new Dwarf();
        Stats stats = new Stats();
        Being being = new TestBeing("Helga de la lignée de Durgan", Gender.FEMALE, race, stats);
        assertEquals("Helga de la lignée de Durgan", being.getName());
        assertEquals(Gender.FEMALE, being.getGender());
        assertSame(race, being.getRace());
        assertSame(stats, being.getStats(), "l'être garde la fiche qu'on lui donne");
    }

    // --- PV max ---

    @Test
    void maxHpFollowsTheFormula() {
        assertEquals(40, withVitality(0).getMaxHp());
        assertEquals(70, withVitality(5).getMaxHp());
        assertEquals(100, withVitality(10).getMaxHp());
    }

    @Test
    void startsWithFullHp() {
        Being being = withVitality(5);
        assertEquals(being.getMaxHp(), being.getHp());
        assertFalse(being.isDead());
    }

    @Test
    void maxHpRisesWhenVitalityIsTrained() {
        Being being = withVitality(5);
        being.getStats().set(StatType.VITALITY, 6);
        assertEquals(76, being.getMaxHp());
    }

    // --- Dégâts ---

    @Test
    void takeDamageRemovesHp() {
        Being being = withVitality(5);
        being.takeDamage(12);
        assertEquals(58, being.getHp());
    }

    @Test
    void hpNeverGoBelowZero() {
        Being being = withVitality(5);
        being.takeDamage(999);
        assertEquals(0, being.getHp());
    }

    @Test
    void deadAtExactlyZeroHp() {
        Being being = withVitality(0);
        being.takeDamage(39);
        assertFalse(being.isDead(), "il reste 1 PV");
        being.takeDamage(1);
        assertTrue(being.isDead());
    }

    // --- Soins ---

    @Test
    void healGivesBackHp() {
        Being being = withVitality(5);
        being.takeDamage(40);
        being.heal(25);
        assertEquals(55, being.getHp());
    }

    @Test
    void healNeverGoesAboveMax() {
        Being being = withVitality(5);
        being.takeDamage(10);
        being.heal(25);
        assertEquals(70, being.getHp());
    }

    @Test
    void restoreHpRefillsEverything() {
        Being being = withVitality(5);
        being.takeDamage(999);
        being.restoreHp();
        assertEquals(70, being.getHp());
        assertFalse(being.isDead());
    }
}
