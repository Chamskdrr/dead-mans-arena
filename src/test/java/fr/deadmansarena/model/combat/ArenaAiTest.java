package fr.deadmansarena.model.combat;

import fr.deadmansarena.model.being.Being;
import fr.deadmansarena.model.being.Gender;
import fr.deadmansarena.model.race.Dwarf;
import fr.deadmansarena.model.race.Race;
import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.stat.Stats;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/** Les IA de l'arène : les ennemis répartissent leurs coups, les alliés soignent et se protègent. */
class ArenaAiTest {

    private static class TestBeing extends Being {
        TestBeing(String name, Race race, Stats stats) {
            super(name, Gender.MALE, race, stats);
        }
    }

    /** Un combattant de 64 PV (Vitalité 4), avec éventuellement du Sacré pour soigner. */
    private static Fighter fighter(String name, int holy) {
        Stats stats = new Stats();
        stats.set(StatType.VITALITY, 4);
        stats.set(StatType.STRENGTH, 5);
        stats.set(StatType.HOLY, holy);
        return new Fighter(new TestBeing(name, new Dwarf(), stats), true);
    }

    private static void hurtTo(Fighter fighter, int hp) {
        fighter.getBeing().takeDamage(fighter.getBeing().getHp() - hp);
    }

    // --- Ennemis : SpreadAi ---

    @Test
    void anEnemySpreadsItsAttacksOverEveryLivingOpponent() {
        Fighter enemy = fighter("E", 0);
        Fighter a = fighter("A", 0), b = fighter("B", 0), c = fighter("C", 0);
        Battle battle = new Battle(List.of(a, b, c), List.of(enemy));
        SpreadAi ai = new SpreadAi(new Random(7));

        Map<Fighter, Integer> hits = new HashMap<>();
        for (int i = 0; i < 300; i++) {
            Decision decision = ai.chooseAction(enemy, battle);
            assertInstanceOf(Attack.class, decision.action());
            hits.merge(decision.target(), 1, Integer::sum);
        }

        for (Fighter target : List.of(a, b, c)) {
            assertTrue(hits.getOrDefault(target, 0) >= 60, target.getName() + " : " + hits.get(target));
        }
    }

    @Test
    void anEnemyAimsLessOftenAtANearlyDeadOpponent() {
        Fighter enemy = fighter("E", 0);
        Fighter healthy = fighter("Sain", 0), dying = fighter("Mourant", 0);
        hurtTo(dying, 5);
        Battle battle = new Battle(List.of(healthy, dying), List.of(enemy));
        SpreadAi ai = new SpreadAi(new Random(3));

        int onDying = 0;
        for (int i = 0; i < 400; i++) {
            if (ai.chooseAction(enemy, battle).target() == dying) {
                onDying++;
            }
        }

        assertTrue(onDying > 0, "il peut quand même être achevé");
        assertTrue(onDying < 400 / 3, "visé " + onDying + " fois sur 400");
    }

    @Test
    void anEnemyNeverAimsAtTheDead() {
        Fighter enemy = fighter("E", 0);
        Fighter alive = fighter("Vivant", 0), dead = fighter("Mort", 0);
        dead.getBeing().takeDamage(999);
        Battle battle = new Battle(List.of(alive, dead), List.of(enemy));
        SpreadAi ai = new SpreadAi(new Random(1));

        for (int i = 0; i < 50; i++) {
            assertSame(alive, ai.chooseAction(enemy, battle).target());
        }
    }

    // --- Alliés : SupportAi ---

    @Test
    void anAllyWhoCanHealHealsTheMostWoundedTeammate() {
        Fighter healer = fighter("Soigneur", 4);
        Fighter scratched = fighter("Égratigné", 0), wounded = fighter("Blessé", 0);
        hurtTo(scratched, 40);
        hurtTo(wounded, 15);
        Battle battle = new Battle(List.of(healer, scratched, wounded), List.of(fighter("E", 0)));

        Decision decision = new SupportAi().chooseAction(healer, battle);

        assertInstanceOf(Heal.class, decision.action());
        assertSame(wounded, decision.target());
    }

    @Test
    void anAllyDoesNotHealWhenEveryoneIsStillStanding() {
        Fighter healer = fighter("Soigneur", 4);
        Fighter teammate = fighter("Coéquipier", 0);
        hurtTo(teammate, 50);
        Battle battle = new Battle(List.of(healer, teammate), List.of(fighter("E", 0)));

        assertInstanceOf(Attack.class, new SupportAi().chooseAction(healer, battle).action());
    }

    @Test
    void anAllyWithoutEnoughResourceDoesNotTryToHeal() {
        Fighter healer = fighter("Sans don", 0);
        Fighter wounded = fighter("Blessé", 0);
        hurtTo(wounded, 10);
        Battle battle = new Battle(List.of(healer, wounded), List.of(fighter("E", 0)));

        assertFalse(new SupportAi().chooseAction(healer, battle).action() instanceof Heal);
    }

    @Test
    void aBadlyHurtAllyWhoCannotHealDefends() {
        Fighter ally = fighter("À bout", 0);
        hurtTo(ally, 10);
        Battle battle = new Battle(List.of(ally, fighter("Coéquipier", 0)), List.of(fighter("E", 0)));

        Decision decision = new SupportAi().chooseAction(ally, battle);

        assertInstanceOf(Defend.class, decision.action());
        assertSame(ally, decision.target());
    }

    @Test
    void otherwiseAnAllyFinishesOffTheWeakestEnemy() {
        Fighter ally = fighter("Allié", 0);
        Fighter strong = fighter("Fort", 0), weak = fighter("Faible", 0);
        hurtTo(weak, 20);
        Battle battle = new Battle(List.of(ally), List.of(strong, weak));

        Decision decision = new SupportAi().chooseAction(ally, battle);

        assertInstanceOf(Attack.class, decision.action());
        assertSame(weak, decision.target());
    }

    // --- Les deux ensemble : TeamAi ---

    @Test
    void eachSideUsesItsOwnStrategy() {
        Fighter ally = fighter("Allié", 0), enemy = fighter("Ennemi", 0);
        Battle battle = new Battle(List.of(ally), List.of(enemy));
        Decision forAllies = new Decision(new Defend(), ally);
        Decision forEnemies = new Decision(new Attack(), ally);
        TeamAi ai = new TeamAi((self, b) -> forAllies, (self, b) -> forEnemies);

        assertSame(forAllies, ai.chooseAction(ally, battle));
        assertSame(forEnemies, ai.chooseAction(enemy, battle));
    }
}
