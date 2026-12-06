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

/** Vérifie que l'IA défensive se protège à faible PV et attaque sinon (docs/tasks/todo.md, A4). */
class DefensiveAiTest {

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

    /** Trois alliés contre un seul ennemi, E1, qui est l'IA défensive (40 PV : seuil à 12 PV). */
    private static class ThreeAlliesVsOneEnemy {
        final Fighter a1 = fighter("A1", 8, false);
        final Fighter a3 = fighter("A3", 6, false);
        final Fighter a2 = fighter("A2", 4, false);
        final Fighter e1 = fighter("E1", 2, true);
        final Battle battle = new Battle(List.of(a1, a2, a3), List.of(e1));
    }

    // --- PV bas : elle se défend ---

    @Test
    void defendsWhenItsHpAreBelowTheThreshold() {
        ThreeAlliesVsOneEnemy fight = new ThreeAlliesVsOneEnemy();
        hurt(fight.e1, 29); // 11 PV sur 40 : sous les 30 %

        Decision decision = new DefensiveAi().chooseAction(fight.e1, fight.battle);

        assertInstanceOf(Defend.class, decision.action());
    }

    @Test
    void defendsWithOneHpLeft() {
        ThreeAlliesVsOneEnemy fight = new ThreeAlliesVsOneEnemy();
        hurt(fight.e1, 39);

        assertInstanceOf(Defend.class, new DefensiveAi().chooseAction(fight.e1, fight.battle).action());
    }

    @Test
    void defendsItself() {
        ThreeAlliesVsOneEnemy fight = new ThreeAlliesVsOneEnemy();
        hurt(fight.e1, 29);

        Decision decision = new DefensiveAi().chooseAction(fight.e1, fight.battle);

        assertSame(fight.e1, decision.target(), "la cible n'est jamais null : c'est le combattant lui-même");
    }

    @Test
    void theDecisionReallyProtectsTheFighter() {
        ThreeAlliesVsOneEnemy fight = new ThreeAlliesVsOneEnemy();
        hurt(fight.e1, 29);
        Decision decision = new DefensiveAi().chooseAction(fight.e1, fight.battle);

        decision.action().execute(fight.e1, decision.target());

        assertTrue(fight.e1.isDefending());
    }

    // --- Seuil ---

    @Test
    void attacksAtExactlyTheThreshold() {
        ThreeAlliesVsOneEnemy fight = new ThreeAlliesVsOneEnemy();
        hurt(fight.e1, 28); // 12 PV sur 40 : pile 30 %, pas en dessous

        assertInstanceOf(Attack.class, new DefensiveAi().chooseAction(fight.e1, fight.battle).action());
    }

    @Test
    void attacksJustAboveTheThreshold() {
        ThreeAlliesVsOneEnemy fight = new ThreeAlliesVsOneEnemy();
        hurt(fight.e1, 27); // 13 PV

        assertInstanceOf(Attack.class, new DefensiveAi().chooseAction(fight.e1, fight.battle).action());
    }

    // --- PV hauts : elle attaque ---

    @Test
    void attacksWhenInGoodShape() {
        ThreeAlliesVsOneEnemy fight = new ThreeAlliesVsOneEnemy();

        assertInstanceOf(Attack.class, new DefensiveAi().chooseAction(fight.e1, fight.battle).action());
    }

    @Test
    void attacksTheWeakestOpponentLikeTheAggressiveAi() {
        ThreeAlliesVsOneEnemy fight = new ThreeAlliesVsOneEnemy();
        hurt(fight.a1, 10);
        hurt(fight.a2, 30); // le plus faible
        Decision defensive = new DefensiveAi().chooseAction(fight.e1, fight.battle);
        Decision aggressive = new AggressiveAi().chooseAction(fight.e1, fight.battle);

        assertSame(fight.a2, defensive.target());
        assertSame(aggressive.target(), defensive.target());
    }

    @Test
    void doesNotDefendBecauseOfTheOpponentsHp() {
        ThreeAlliesVsOneEnemy fight = new ThreeAlliesVsOneEnemy();
        hurt(fight.a1, 39);
        hurt(fight.a2, 39);
        hurt(fight.a3, 39);

        assertInstanceOf(Attack.class, new DefensiveAi().chooseAction(fight.e1, fight.battle).action());
    }

    // --- Comparaison avec l'IA agressive ---

    @Test
    void behavesDifferentlyFromTheAggressiveAiWhenHurt() {
        ThreeAlliesVsOneEnemy fight = new ThreeAlliesVsOneEnemy();
        hurt(fight.e1, 35); // 5 PV

        Decision aggressive = new AggressiveAi().chooseAction(fight.e1, fight.battle);
        Decision defensive = new DefensiveAi().chooseAction(fight.e1, fight.battle);

        assertInstanceOf(Attack.class, aggressive.action());
        assertInstanceOf(Defend.class, defensive.action());
    }

    // --- Effets de bord ---

    @Test
    void choosingDoesNotHurtAnyone() {
        ThreeAlliesVsOneEnemy fight = new ThreeAlliesVsOneEnemy();

        new DefensiveAi().chooseAction(fight.e1, fight.battle);

        for (Fighter fighter : List.of(fight.a1, fight.a2, fight.a3, fight.e1)) {
            assertEquals(fighter.getBeing().getMaxHp(), fighter.getBeing().getHp(), "choisir n'applique rien");
        }
    }
}