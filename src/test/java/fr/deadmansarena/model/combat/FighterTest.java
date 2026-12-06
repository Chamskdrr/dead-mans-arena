package fr.deadmansarena.model.combat;

import fr.deadmansarena.model.being.Being;
import fr.deadmansarena.model.being.Gender;
import fr.deadmansarena.model.race.Dwarf;
import fr.deadmansarena.model.race.Race;
import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.stat.Stats;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Vérifie qu'un combattant reflète bien l'être qu'il représente (docs/tasks/todo.md, A4). */
class FighterTest {

    /** Être de test : Being est abstrait, on crée donc une classe fille vide. */
    private static class TestBeing extends Being {
        TestBeing(String name, Gender gender, Race race, Stats stats) {
            super(name, gender, race, stats);
        }
    }

    /** Un être dont on choisit le nom et l'Agilité (les autres stats restent à 0). */
    private static Being being(String name, int agility) {
        Stats stats = new Stats();
        stats.set(StatType.AGILITY, agility);
        return new TestBeing(name, Gender.MALE, new Dwarf(), stats);
    }

    // --- Identité ---

    @Test
    void keepsTheBeingItWasGiven() {
        Being being = being("Dorin de la lignée de Borrek", 4);
        Fighter fighter = new Fighter(being, false);
        assertSame(being, fighter.getBeing());
    }

    @Test
    void getNameReturnsTheBeingName() {
        Fighter fighter = new Fighter(being("Dorin de la lignée de Borrek", 4), false);
        assertEquals("Dorin de la lignée de Borrek", fighter.getName());
    }

    // --- Camp ---

    @Test
    void isAiWhenCreatedAsAi() {
        assertTrue(new Fighter(being("Ennemi", 3), true).isAI());
    }

    @Test
    void isNotAiWhenCreatedAsPlayer() {
        assertFalse(new Fighter(being("Joueur", 3), false).isAI());
    }

    // --- Agilité ---

    @Test
    void getAgilityReadsTheStat() {
        assertEquals(0, new Fighter(being("A", 0), false).getAgility());
        assertEquals(7, new Fighter(being("B", 7), false).getAgility());
        assertEquals(10, new Fighter(being("C", 10), false).getAgility());
    }

    @Test
    void getAgilityFollowsTheStatWhenItChanges() {
        Being being = being("Dorin", 5);
        Fighter fighter = new Fighter(being, false);
        being.getStats().set(StatType.AGILITY, 8);
        assertEquals(8, fighter.getAgility(), "l'Agilité est lue à chaque appel, pas copiée");
    }

    // --- Vie et mort ---

    @Test
    void isAliveAtTheStart() {
        assertTrue(new Fighter(being("Dorin", 5), false).isAlive());
    }

    @Test
    void isAliveWithOneHpLeft() {
        Being being = being("Dorin", 5);
        Fighter fighter = new Fighter(being, false);
        being.takeDamage(being.getMaxHp() - 1);
        assertTrue(fighter.isAlive(), "il reste 1 PV");
    }

    @Test
    void isNotAliveAtZeroHp() {
        Being being = being("Dorin", 5);
        Fighter fighter = new Fighter(being, false);
        being.takeDamage(999);
        assertFalse(fighter.isAlive());
    }

    @Test
    void isAliveAgainAfterRestoreHp() {
        Being being = being("Dorin", 5);
        Fighter fighter = new Fighter(being, false);
        being.takeDamage(999);
        being.restoreHp();
        assertTrue(fighter.isAlive());
    }
}