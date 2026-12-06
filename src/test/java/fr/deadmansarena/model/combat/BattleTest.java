package fr.deadmansarena.model.combat;

import fr.deadmansarena.model.being.Being;
import fr.deadmansarena.model.being.Gender;
import fr.deadmansarena.model.combat.Battle.Outcome;
import fr.deadmansarena.model.race.Dwarf;
import fr.deadmansarena.model.race.Race;
import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.stat.Stats;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Vérifie le déroulement d'un combat : tours, morts sautées, fin du combat (docs/tasks/todo.md, A2). */
class BattleTest {

    /** Être de test : Being est abstrait, on crée donc une classe fille vide. */
    private static class TestBeing extends Being {
        TestBeing(String name, Gender gender, Race race, Stats stats) {
            super(name, gender, race, stats);
        }
    }

    /** Un combattant dont on choisit le nom, l'Agilité et le camp (Vitalité 0 : 40 PV). */
    private static Fighter fighter(String name, int agility, boolean ai) {
        Stats stats = new Stats();
        stats.set(StatType.AGILITY, agility);
        return new Fighter(new TestBeing(name, Gender.MALE, new Dwarf(), stats), ai);
    }

    private static void kill(Fighter fighter) {
        fighter.getBeing().takeDamage(999);
    }

    /** Un combat 2 contre 2. Ordre de passage : A1 (8), E1 (6), A2 (4), E2 (2). */
    private static class TwoVsTwo {
        final Fighter a1 = fighter("A1", 8, false);
        final Fighter a2 = fighter("A2", 4, false);
        final Fighter e1 = fighter("E1", 6, true);
        final Fighter e2 = fighter("E2", 2, true);
        final Battle battle = new Battle(List.of(a1, a2), List.of(e1, e2));
    }

    // --- Création ---

    @Test
    void rejectsAnEmptyTeam() {
        Fighter ally = fighter("A", 5, false);
        assertThrows(IllegalArgumentException.class, () -> new Battle(List.of(), List.of(ally)));
        assertThrows(IllegalArgumentException.class, () -> new Battle(List.of(ally), List.of()));
    }

    @Test
    void rejectsANullTeam() {
        Fighter ally = fighter("A", 5, false);
        assertThrows(IllegalArgumentException.class, () -> new Battle(null, List.of(ally)));
        assertThrows(IllegalArgumentException.class, () -> new Battle(List.of(ally), null));
    }

    @Test
    void rejectsANullFighter() {
        Fighter ally = fighter("A", 5, false);
        List<Fighter> withNull = new ArrayList<>();
        withNull.add(null);
        assertThrows(IllegalArgumentException.class, () -> new Battle(List.of(ally), withNull));
    }

    @Test
    void rejectsAFighterInBothTeams() {
        Fighter twice = fighter("A", 5, false);
        assertThrows(IllegalArgumentException.class,
                () -> new Battle(List.of(twice), List.of(fighter("E", 5, true), twice)));
    }

    @Test
    void teamsAreReadOnly() {
        TwoVsTwo fight = new TwoVsTwo();
        assertThrows(UnsupportedOperationException.class, () -> fight.battle.getAllies().add(fight.e1));
        assertThrows(UnsupportedOperationException.class, () -> fight.battle.getEnemies().add(fight.a1));
    }

    @Test
    void doesNotKeepTheListsItWasGiven() {
        Fighter ally = fighter("A", 5, false);
        Fighter enemy = fighter("E", 5, true);
        List<Fighter> allies = new ArrayList<>(List.of(ally));
        Battle battle = new Battle(allies, List.of(enemy));
        allies.clear();
        assertEquals(1, battle.getAllies().size(), "vider la liste d'origine ne change pas le combat");
    }

    // --- Tours ---

    @Test
    void theFastestFighterPlaysFirst() {
        TwoVsTwo fight = new TwoVsTwo();
        assertSame(fight.a1, fight.battle.getCurrentFighter());
    }

    @Test
    void theAiPlaysFirstOnTie() {
        Fighter player = fighter("Joueur", 5, false);
        Fighter enemy = fighter("Ennemi", 5, true);
        Battle battle = new Battle(List.of(player), List.of(enemy));
        assertSame(enemy, battle.getCurrentFighter());
    }

    @Test
    void getCurrentFighterDoesNotAdvanceTheTurn() {
        TwoVsTwo fight = new TwoVsTwo();
        assertSame(fight.battle.getCurrentFighter(), fight.battle.getCurrentFighter());
    }

    @Test
    void nextTurnFollowsTheTurnOrderThenStartsANewRound() {
        TwoVsTwo fight = new TwoVsTwo();
        Battle battle = fight.battle;
        assertEquals(1, battle.getRound());

        battle.nextTurn();
        assertSame(fight.e1, battle.getCurrentFighter());
        battle.nextTurn();
        assertSame(fight.a2, battle.getCurrentFighter());
        battle.nextTurn();
        assertSame(fight.e2, battle.getCurrentFighter());
        assertEquals(1, battle.getRound(), "tout le monde n'a pas encore rejoué");

        battle.nextTurn();
        assertSame(fight.a1, battle.getCurrentFighter());
        assertEquals(2, battle.getRound());
    }

    @Test
    void nextTurnSkipsDeadFighters() {
        TwoVsTwo fight = new TwoVsTwo();
        kill(fight.e1);
        fight.battle.nextTurn();
        assertSame(fight.a2, fight.battle.getCurrentFighter(), "E1 est mort, on passe à A2");
    }

    @Test
    void nextTurnSkipsDeadFightersAcrossTheEndOfTheRound() {
        TwoVsTwo fight = new TwoVsTwo();
        kill(fight.a1);
        fight.battle.nextTurn(); // E1
        fight.battle.nextTurn(); // A2
        fight.battle.nextTurn(); // E2
        fight.battle.nextTurn(); // A1 est mort : retour à E1, nouveau tour
        assertSame(fight.e1, fight.battle.getCurrentFighter());
        assertEquals(2, fight.battle.getRound());
    }

    @Test
    void aDeadFighterIsSkippedFromTheStart() {
        TwoVsTwo fight = new TwoVsTwo();
        kill(fight.a1);
        Battle battle = new Battle(List.of(fight.a1, fight.a2), List.of(fight.e1, fight.e2));
        assertSame(fight.e1, battle.getCurrentFighter(), "A1 est mort avant le début : E1 ouvre");
    }

    // --- Cibles ---

    @Test
    void opponentsAreTheOtherTeamInTurnOrder() {
        TwoVsTwo fight = new TwoVsTwo();
        assertEquals(List.of(fight.e1, fight.e2), fight.battle.getLivingOpponentsOf(fight.a1));
        assertEquals(List.of(fight.a1, fight.a2), fight.battle.getLivingOpponentsOf(fight.e2));
    }

    @Test
    void opponentsLeaveOutTheDead() {
        TwoVsTwo fight = new TwoVsTwo();
        kill(fight.e1);
        assertEquals(List.of(fight.e2), fight.battle.getLivingOpponentsOf(fight.a1));
    }

    @Test
    void opponentsOfAStrangerAreRejected() {
        TwoVsTwo fight = new TwoVsTwo();
        Fighter stranger = fighter("Inconnu", 5, false);
        assertThrows(IllegalArgumentException.class, () -> fight.battle.getLivingOpponentsOf(stranger));
    }

    // --- Fin du combat ---

    @Test
    void isOngoingAtTheStart() {
        TwoVsTwo fight = new TwoVsTwo();
        assertEquals(Outcome.ONGOING, fight.battle.getOutcome());
        assertFalse(fight.battle.isOver());
    }

    @Test
    void isStillOngoingWhenOneFighterPerTeamIsDead() {
        TwoVsTwo fight = new TwoVsTwo();
        kill(fight.a1);
        kill(fight.e1);
        assertEquals(Outcome.ONGOING, fight.battle.getOutcome());
    }

    @Test
    void alliesWinWhenAllEnemiesAreDead() {
        TwoVsTwo fight = new TwoVsTwo();
        kill(fight.e1);
        kill(fight.e2);
        assertEquals(Outcome.ALLIES_WIN, fight.battle.getOutcome());
        assertTrue(fight.battle.isOver());
    }

    @Test
    void enemiesWinWhenAllAlliesAreDead() {
        TwoVsTwo fight = new TwoVsTwo();
        kill(fight.a1);
        kill(fight.a2);
        assertEquals(Outcome.ENEMIES_WIN, fight.battle.getOutcome());
    }

    @Test
    void isADrawWhenEveryoneIsDead() {
        TwoVsTwo fight = new TwoVsTwo();
        kill(fight.a1);
        kill(fight.a2);
        kill(fight.e1);
        kill(fight.e2);
        assertEquals(Outcome.DRAW, fight.battle.getOutcome());
    }

    @Test
    void noTurnsOnceTheBattleIsOver() {
        TwoVsTwo fight = new TwoVsTwo();
        kill(fight.e1);
        kill(fight.e2);
        assertThrows(IllegalStateException.class, () -> fight.battle.getCurrentFighter());
        assertThrows(IllegalStateException.class, () -> fight.battle.nextTurn());
    }

    // --- Un combat entier ---

    /** L'attaquant frappe l'adversaire en vie le plus rapide : 25 dégâts (40 PV : il faut 2 coups). */
    private static void hit(Battle battle, Fighter attacker) {
        Fighter target = battle.getLivingOpponentsOf(attacker).get(0);
        target.getBeing().takeDamage(25);
    }

    @Test
    void aTwoVsTwoBattleCanBeSimulatedUntilTheEnd() {
        TwoVsTwo fight = new TwoVsTwo();
        Battle battle = fight.battle;

        int turns = 0;
        while (!battle.isOver()) {
            hit(battle, battle.getCurrentFighter());
            if (!battle.isOver()) {
                battle.nextTurn();
            }
            turns++;
            assertTrue(turns < 100, "le combat doit se terminer");
        }

        assertEquals(Outcome.ALLIES_WIN, battle.getOutcome());
        assertTrue(fight.e1.getBeing().isDead());
        assertTrue(fight.e2.getBeing().isDead());
        assertTrue(fight.a2.isAlive(), "A2 survit : il n'est touché qu'une seule fois");
        assertEquals(15, fight.a2.getBeing().getHp(), "40 PV moins un coup de 25");
        assertEquals(3, battle.getRound());
    }
}