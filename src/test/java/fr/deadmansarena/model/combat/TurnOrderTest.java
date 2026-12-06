package fr.deadmansarena.model.combat;

import fr.deadmansarena.model.being.Being;
import fr.deadmansarena.model.being.Gender;
import fr.deadmansarena.model.race.Dwarf;
import fr.deadmansarena.model.race.Race;
import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.stat.Stats;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Vérifie l'ordre de passage : Agilité décroissante, l'IA joue en premier à égalité (docs/tasks/todo.md, A2). */
class TurnOrderTest {

    /** Être de test : Being est abstrait, on crée donc une classe fille vide. */
    private static class TestBeing extends Being {
        TestBeing(String name, Gender gender, Race race, Stats stats) {
            super(name, gender, race, stats);
        }
    }

    /** Un combattant dont on choisit le nom, l'Agilité et le camp (les autres stats restent à 0). */
    private static Fighter fighter(String name, int agility, boolean ai) {
        Stats stats = new Stats();
        stats.set(StatType.AGILITY, agility);
        Being being = new TestBeing(name, Gender.MALE, new Dwarf(), stats);
        return new Fighter(being, ai);
    }

    // --- Tri par Agilité ---

    @Test
    void sortsByAgilityDescending() {
        Fighter slow = fighter("Lent", 2, false);
        Fighter fast = fighter("Rapide", 9, false);
        Fighter medium = fighter("Moyen", 5, true);

        TurnOrder order = new TurnOrder(List.of(slow, fast, medium));

        assertSame(fast, order.getFighterAt(0));
        assertSame(medium, order.getFighterAt(1));
        assertSame(slow, order.getFighterAt(2));
    }

    @Test
    void agilityBeatsTheAiRule() {
        Fighter player = fighter("Joueur", 8, false);
        Fighter enemy = fighter("Ennemi", 3, true);

        TurnOrder order = new TurnOrder(List.of(enemy, player));

        assertSame(player, order.getFighterAt(0), "l'IA ne passe devant qu'à Agilité égale");
    }

    // --- Égalité ---

    @Test
    void aiPlaysFirstOnTie() {
        Fighter player = fighter("Joueur", 5, false);
        Fighter enemy = fighter("Ennemi", 5, true);

        // On teste les deux ordres d'entrée : le résultat ne doit pas en dépendre.
        assertSame(enemy, new TurnOrder(List.of(player, enemy)).getFighterAt(0));
        assertSame(enemy, new TurnOrder(List.of(enemy, player)).getFighterAt(0));
    }

    // --- Taille et accès ---

    @Test
    void sizeMatchesTheNumberOfFighters() {
        TurnOrder order = new TurnOrder(List.of(
                fighter("A", 1, false), fighter("B", 2, true),
                fighter("C", 3, false), fighter("D", 4, true)));
        assertEquals(4, order.size());
        assertEquals(4, order.getFighters().size());
    }

    @Test
    void getFighterAtRejectsAnInvalidIndex() {
        TurnOrder order = new TurnOrder(List.of(fighter("A", 1, false)));
        assertThrows(IndexOutOfBoundsException.class, () -> order.getFighterAt(1));
    }

    // --- Protection des données ---

    @Test
    void doesNotModifyTheListItWasGiven() {
        Fighter slow = fighter("Lent", 1, false);
        Fighter fast = fighter("Rapide", 9, false);
        List<Fighter> input = new ArrayList<>(List.of(slow, fast));

        new TurnOrder(input);

        assertSame(slow, input.get(0), "la liste d'origine garde son ordre");
    }

    @Test
    void getFightersReturnsAReadOnlyList() {
        TurnOrder order = new TurnOrder(List.of(fighter("A", 1, false)));
        assertThrows(UnsupportedOperationException.class,
                () -> order.getFighters().add(fighter("B", 2, true)));
    }
}