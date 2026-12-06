package fr.deadmansarena.model.combat;

import fr.deadmansarena.model.being.Being;
import fr.deadmansarena.model.being.Gender;
import fr.deadmansarena.model.race.Dwarf;
import fr.deadmansarena.model.race.Race;
import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.stat.Stats;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Vérifie que l'IA agressive attaque toujours l'adversaire vivant le plus faible (docs/tasks/todo.md, A4). */
class AggressiveAiTest {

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

    private static void hurt(Fighter fighter, int damage) {
        fighter.getBeing().takeDamage(damage);
    }

    /** Trois alliés (A1, A3, A2 par ordre d'Agilité) contre un seul ennemi, E1, qui est l'IA. */
    private static class ThreeAlliesVsOneEnemy {
        final Fighter a1 = fighter("A1", 8, false);
        final Fighter a3 = fighter("A3", 6, false);
        final Fighter a2 = fighter("A2", 4, false);
        final Fighter e1 = fighter("E1", 2, true);
        final Battle battle = new Battle(List.of(a1, a2, a3), List.of(e1));
    }

    // --- Choix de la cible ---

    @Test
    void targetsTheOpponentWithTheFewestHp() {
        ThreeAlliesVsOneEnemy fight = new ThreeAlliesVsOneEnemy();
        hurt(fight.a1, 10); // 30 PV
        hurt(fight.a2, 30); // 10 PV
        // A3 garde ses 40 PV

        Decision decision = new AggressiveAi().chooseAction(fight.e1, fight.battle);

        assertSame(fight.a2, decision.target());
    }

    @Test
    void followsTheWeakestWhenTheHpChange() {
        ThreeAlliesVsOneEnemy fight = new ThreeAlliesVsOneEnemy();
        hurt(fight.a2, 30);
        AggressiveAi ai = new AggressiveAi();
        assertSame(fight.a2, ai.chooseAction(fight.e1, fight.battle).target());

        hurt(fight.a3, 35); // A3 passe à 5 PV, sous les 10 d'A2

        assertSame(fight.a3, ai.chooseAction(fight.e1, fight.battle).target());
    }

    @Test
    void ignoresDeadOpponents() {
        ThreeAlliesVsOneEnemy fight = new ThreeAlliesVsOneEnemy();
        hurt(fight.a2, 999); // mort : 0 PV, mais il n'est plus une cible
        hurt(fight.a1, 20);  // 20 PV

        Decision decision = new AggressiveAi().chooseAction(fight.e1, fight.battle);

        assertSame(fight.a1, decision.target());
    }

    @Test
    void keepsTheFirstInTurnOrderOnATie() {
        ThreeAlliesVsOneEnemy fight = new ThreeAlliesVsOneEnemy();
        hurt(fight.a1, 20); // 20 PV, le plus rapide
        hurt(fight.a3, 20); // 20 PV aussi

        Decision decision = new AggressiveAi().chooseAction(fight.e1, fight.battle);

        assertSame(fight.a1, decision.target(), "à PV égaux, le premier dans l'ordre de passage");
    }

    @Test
    void targetsTheOnlyOpponentLeft() {
        ThreeAlliesVsOneEnemy fight = new ThreeAlliesVsOneEnemy();
        hurt(fight.a1, 999);
        hurt(fight.a3, 999);

        assertSame(fight.a2, new AggressiveAi().chooseAction(fight.e1, fight.battle).target());
    }

    @Test
    void neverTargetsItsOwnTeam() {
        Fighter ally = fighter("A1", 8, false);
        Fighter e1 = fighter("E1", 6, true);
        Fighter e2 = fighter("E2", 2, true);
        hurt(e2, 30); // l'équipier d'E1 est le plus faible de tous...
        Battle battle = new Battle(List.of(ally), List.of(e1, e2));

        Decision decision = new AggressiveAi().chooseAction(e1, battle);

        assertSame(ally, decision.target(), "...mais E1 ne vise que l'équipe adverse");
    }

    @Test
    void worksFromTheAlliesSideToo() {
        Fighter hero = fighter("Héros", 8, false);
        Fighter e1 = fighter("E1", 6, true);
        Fighter e2 = fighter("E2", 2, true);
        hurt(e1, 25);
        Battle battle = new Battle(List.of(hero), List.of(e1, e2));

        assertSame(e1, new AggressiveAi().chooseAction(hero, battle).target());
    }

    // --- Choix de l'action ---

    @Test
    void alwaysChoosesToAttack() {
        ThreeAlliesVsOneEnemy fight = new ThreeAlliesVsOneEnemy();
        Decision decision = new AggressiveAi().chooseAction(fight.e1, fight.battle);
        assertInstanceOf(Attack.class, decision.action());
    }

    @Test
    void stillAttacksWhenItsOwnHpAreLow() {
        ThreeAlliesVsOneEnemy fight = new ThreeAlliesVsOneEnemy();
        hurt(fight.e1, 38); // 2 PV : une IA agressive ne se défend pas pour autant
        Decision decision = new AggressiveAi().chooseAction(fight.e1, fight.battle);
        assertInstanceOf(Attack.class, decision.action());
    }

    // --- Effets de bord ---

    @Test
    void choosingDoesNotHurtAnyone() {
        ThreeAlliesVsOneEnemy fight = new ThreeAlliesVsOneEnemy();

        new AggressiveAi().chooseAction(fight.e1, fight.battle);

        for (Fighter fighter : List.of(fight.a1, fight.a2, fight.a3, fight.e1)) {
            assertEquals(fighter.getBeing().getMaxHp(), fighter.getBeing().getHp(), "choisir n'applique rien");
        }
    }
}