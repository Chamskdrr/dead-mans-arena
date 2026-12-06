package fr.deadmansarena.model.combat;

import fr.deadmansarena.model.being.Being;
import fr.deadmansarena.model.being.Gender;
import fr.deadmansarena.model.race.Dwarf;
import fr.deadmansarena.model.race.Race;
import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.stat.Stats;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/** Vérifie les dégâts, l'esquive et l'exécution d'une attaque (docs/tasks/todo.md, A3). */
class AttackTest {

    /** Être de test : Being est abstrait, on crée donc une classe fille vide. */
    private static class TestBeing extends Being {
        TestBeing(String name, Gender gender, Race race, Stats stats) {
            super(name, gender, race, stats);
        }
    }

    /** Un être dont on choisit la Force, l'Endurance et l'Agilité (Vitalité 0 : 40 PV). */
    private static Being being(int strength, int endurance, int agility) {
        Stats stats = new Stats();
        stats.set(StatType.STRENGTH, strength);
        stats.set(StatType.ENDURANCE, endurance);
        stats.set(StatType.AGILITY, agility);
        return new TestBeing("Test", Gender.MALE, new Dwarf(), stats);
    }

    /** Un hasard truqué : nextDouble() renvoie toujours la valeur donnée, ce qui rend le tirage prévisible. */
    private static Random fixedRandom(double value) {
        return new Random() {
            @Override
            public double nextDouble() {
                return value;
            }
        };
    }

    // --- Dégâts ---

    @Test
    void damageIsReducedByEndurance() {
        // Force 5 : 2 + 2 × 5 = 12 bruts. Endurance 5 : réduction de 20 %, donc 12 × 0,8 = 9,6 → 10.
        assertEquals(10, new Attack().computeDamage(being(5, 0, 0), being(0, 5, 0)));
    }

    @Test
    void damageWithoutEnduranceIsTheRawDamage() {
        assertEquals(12, new Attack().computeDamage(being(5, 0, 0), being(0, 0, 0)));
    }

    @Test
    void moreStrengthMeansMoreDamage() {
        Attack attack = new Attack();
        Being target = being(0, 5, 0);
        assertTrue(attack.computeDamage(being(8, 0, 0), target) > attack.computeDamage(being(2, 0, 0), target));
    }

    @Test
    void moreEnduranceMeansLessDamage() {
        Attack attack = new Attack();
        Being attacker = being(5, 0, 0);
        assertTrue(attack.computeDamage(attacker, being(0, 20, 0)) < attack.computeDamage(attacker, being(0, 2, 0)));
    }

    @Test
    void aHittingAttackDealsAtLeastOneDamage() {
        // Force 0 : 2 bruts. Endurance 100 : réduction de 83 %, soit 0,33 → arrondi à 0, remonté à 1.
        assertEquals(1, new Attack().computeDamage(being(0, 0, 0), being(0, 100, 0)));
    }

    @Test
    void computeDamageDoesNotHurtAnyone() {
        Being target = being(0, 0, 0);
        new Attack().computeDamage(being(5, 0, 0), target);
        assertEquals(target.getMaxHp(), target.getHp(), "calculer n'applique rien");
    }

    // --- Esquive ---

    @Test
    void aTargetWithoutAgilityNeverDodges() {
        // Chance d'esquive de 0 % : même un tirage de 0,0 ne passe pas (0,0 < 0,0 est faux).
        assertFalse(new Attack(fixedRandom(0.0)).isDodged(being(0, 0, 0)));
    }

    @Test
    void dodgesWhenTheRollIsUnderTheChance() {
        // Agilité 5 : 5 / 45 = 11 % de chances. Un tirage de 0,05 est dessous.
        assertTrue(new Attack(fixedRandom(0.05)).isDodged(being(0, 0, 5)));
    }

    @Test
    void doesNotDodgeWhenTheRollIsOverTheChance() {
        // Même chance de 11 % : un tirage de 0,5 est dessus.
        assertFalse(new Attack(fixedRandom(0.5)).isDodged(being(0, 0, 5)));
    }

    @Test
    void dodgeChanceIsCappedAtFiftyPercent() {
        // Agilité 100 : 100 / 140 = 71 %, plafonnés à 50 %. Un tirage de 0,6 ne doit donc pas esquiver.
        assertFalse(new Attack(fixedRandom(0.6)).isDodged(being(0, 0, 100)));
        assertTrue(new Attack(fixedRandom(0.4)).isDodged(being(0, 0, 100)));
    }

    // --- Exécution (execute reçoit des Fighter ; les PV se lisent sur l'être) ---

    @Test
    void executeRemovesTheComputedDamage() {
        Attack attack = new Attack(fixedRandom(0.99)); // aucune esquive
        Being caster = being(5, 0, 0);
        Being target = being(0, 5, 0);
        int expected = attack.computeDamage(caster, target);

        attack.execute(new Fighter(caster, false), new Fighter(target, false));

        assertEquals(target.getMaxHp() - expected, target.getHp());
    }

    @Test
    void executeDoesNothingWhenTheTargetDodges() {
        Attack attack = new Attack(fixedRandom(0.0)); // tirage le plus bas : esquive garantie...
        Being target = being(0, 5, 5);                // ...car la cible a de l'Agilité

        attack.execute(new Fighter(being(5, 0, 0), false), new Fighter(target, false));

        assertEquals(target.getMaxHp(), target.getHp(), "un coup esquivé ne retire aucun PV");
    }

    @Test
    void executeDoesNotHurtTheCaster() {
        Attack attack = new Attack(fixedRandom(0.99));
        Being caster = being(5, 0, 0);

        attack.execute(new Fighter(caster, false), new Fighter(being(0, 5, 0), false));

        assertEquals(caster.getMaxHp(), caster.getHp());
    }

    @Test
    void executeCanKillTheTarget() {
        Attack attack = new Attack(fixedRandom(0.99));
        Being target = being(0, 0, 0);

        attack.execute(new Fighter(being(100, 0, 0), false), new Fighter(target, false)); // 202 dégâts contre 40 PV

        assertTrue(target.isDead());
        assertEquals(0, target.getHp(), "les PV ne passent jamais sous 0");
    }
}