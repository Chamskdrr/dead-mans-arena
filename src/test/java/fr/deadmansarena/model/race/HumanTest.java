package fr.deadmansarena.model.race;

import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.stat.Stats;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Vérifie les règles de naissance de chaque origine humaine et de chaque royaume (docs/tasks/plan.md). */
class HumanTest {

    private static final int BIRTHS = 10_000;
    private static final double TOLERANCE = 0.02;
    private static final StatType[] PHYSICAL = {StatType.STRENGTH, StatType.VITALITY, StatType.AGILITY, StatType.ENDURANCE};

    /** Un humain de chaque sorte possible : les 4 origines non nobles, un noble et une lignée pure par royaume. */
    private static List<Human> everyKindOfHuman() {
        List<Human> humans = new ArrayList<>();
        for (HumanOrigin origin : HumanOrigin.values()) {
            if (origin != HumanOrigin.FALLEN_NOBLE) {
                humans.add(new Human(origin));
            }
        }
        for (Kingdom kingdom : Kingdom.values()) {
            humans.add(new Human(kingdom));
            humans.add(new Human(kingdom, true));
        }
        return humans;
    }

    /** Toutes les valeurs prises par une stat sur BIRTHS naissances (0 compris). */
    private static Set<Integer> valuesOf(Human human, StatType type) {
        Random random = new Random(42);
        Set<Integer> values = new HashSet<>();
        for (int i = 0; i < BIRTHS; i++) {
            values.add(human.rollStats(random).get(type));
        }
        return values;
    }

    /** Part des naissances où la stat est au-dessus de 0. */
    private static double shareAboveZero(Human human, StatType type) {
        Random random = new Random(42);
        int count = 0;
        for (int i = 0; i < BIRTHS; i++) {
            if (human.rollStats(random).get(type) > 0) {
                count++;
            }
        }
        return (double) count / BIRTHS;
    }

    private static Set<Integer> range(int min, int max) {
        Set<Integer> values = new HashSet<>();
        for (int v = min; v <= max; v++) {
            values.add(v);
        }
        return values;
    }

    /** Valeurs d'un don : 0 (pas reçu) ou entre min et max (reçu). */
    private static Set<Integer> giftRange(int min, int max) {
        Set<Integer> values = range(min, max);
        values.add(0);
        return values;
    }

    // --- Construction ---

    @Test
    void keepsItsOrigin() {
        Human human = new Human(HumanOrigin.CHURCH);
        assertEquals(HumanOrigin.CHURCH, human.getOrigin());
        assertNull(human.getKingdom(), "un humain non noble n'a pas de royaume");
    }

    @Test
    void nobleKeepsItsKingdom() {
        Human noble = new Human(Kingdom.DRAKER);
        assertEquals(HumanOrigin.FALLEN_NOBLE, noble.getOrigin());
        assertEquals(Kingdom.DRAKER, noble.getKingdom());
    }

    @Test
    void nobleWithoutKingdomIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Human(HumanOrigin.FALLEN_NOBLE));
    }

    // --- Civil : les règles de base ---

    @Test
    void commonerFollowsBaseRules() {
        Human commoner = new Human(HumanOrigin.COMMONER);
        for (StatType type : PHYSICAL) {
            assertEquals(range(0, Race.BIRTH_MAX), valuesOf(commoner, type), type.toString());
        }
        assertEquals(giftRange(Race.LATENT_MIN, Race.BIRTH_MAX), valuesOf(commoner, StatType.MANA));
        assertEquals(giftRange(Race.LATENT_MIN, Race.HOLY_MAX), valuesOf(commoner, StatType.HOLY));
    }

    // --- Bas-fonds : Agilité en bonus, Vitalité en malus ---

    @Test
    void gutterIsAgileButFragile() {
        Human gutter = new Human(HumanOrigin.GUTTER);
        assertEquals(range(Race.BONUS_MIN, Race.BIRTH_MAX), valuesOf(gutter, StatType.AGILITY));
        assertEquals(range(0, Race.MALUS_MAX), valuesOf(gutter, StatType.VITALITY));
        assertEquals(range(0, Race.BIRTH_MAX), valuesOf(gutter, StatType.STRENGTH));
    }

    // --- Mercenaire : stats normales jamais sous 2 ---

    @Test
    void mercenaryNormalStatsStartAtTwo() {
        Human mercenary = new Human(HumanOrigin.MERCENARY);
        for (StatType type : PHYSICAL) {
            assertEquals(range(Human.MERCENARY_NORMAL_MIN, Race.BIRTH_MAX), valuesOf(mercenary, type), type.toString());
        }
    }

    @Test
    void mercenaryOftenHasAura() {
        // Aura tirée à 50 % parmi ceux sans Mana (70 %) : environ 35 % de la population
        assertEquals(0.70 * 0.50, shareAboveZero(new Human(HumanOrigin.MERCENARY), StatType.AURA), TOLERANCE);
    }

    // --- Noble de Veyrath : endurant, peu agile ---

    @Test
    void veyrathNobleIsEnduringButSlow() {
        Human noble = new Human(Kingdom.VEYRATH);
        assertEquals(range(Race.BONUS_MIN, Race.BIRTH_MAX), valuesOf(noble, StatType.ENDURANCE));
        assertEquals(range(0, Race.MALUS_MAX), valuesOf(noble, StatType.AGILITY));
        assertEquals(range(0, Race.BIRTH_MAX), valuesOf(noble, StatType.STRENGTH));
        assertEquals(giftRange(Race.LATENT_MIN, Race.BIRTH_MAX), valuesOf(noble, StatType.MANA));
    }

    // --- Noble de Draker : fort, peu agile, doué pour l'Aura ---

    @Test
    void drakerNobleIsStrongButSlow() {
        Human noble = new Human(Kingdom.DRAKER);
        assertEquals(range(Race.BONUS_MIN, Race.BIRTH_MAX), valuesOf(noble, StatType.STRENGTH));
        assertEquals(range(0, Race.MALUS_MAX), valuesOf(noble, StatType.AGILITY));
    }

    @Test
    void drakerNobleOftenHasAura() {
        // Aura tirée à 60 % parmi ceux sans Mana (85 %) : environ 51 % de la population
        assertEquals(0.85 * 0.60, shareAboveZero(new Human(Kingdom.DRAKER), StatType.AURA), TOLERANCE);
    }

    @Test
    void drakerNobleRarelyHasMana() {
        assertEquals(0.15, shareAboveZero(new Human(Kingdom.DRAKER), StatType.MANA), TOLERANCE);
    }

    // --- Noble de Vaelith : Mana fort, Force faible ---

    @Test
    void vaelithNobleManaStartsAtFour() {
        assertEquals(giftRange(Human.NOBLE_MANA_MIN, Race.BIRTH_MAX), valuesOf(new Human(Kingdom.VAELITH), StatType.MANA));
    }

    @Test
    void vaelithNobleHasManaSixTimesInTen() {
        assertEquals(0.60, shareAboveZero(new Human(Kingdom.VAELITH), StatType.MANA), TOLERANCE);
    }

    @Test
    void vaelithNobleIsWeak() {
        Human noble = new Human(Kingdom.VAELITH);
        assertEquals(range(0, Race.MALUS_MAX), valuesOf(noble, StatType.STRENGTH));
        assertEquals(range(0, Race.BIRTH_MAX), valuesOf(noble, StatType.AGILITY));
    }

    @Test
    void nobleHolyComesFromItsOrigin() {
        double expected = HumanOrigin.FALLEN_NOBLE.holyChance();
        for (Kingdom kingdom : Kingdom.values()) {
            assertEquals(expected, shareAboveZero(new Human(kingdom), StatType.HOLY), TOLERANCE, kingdom.toString());
        }
    }

    // --- Lignées pures : le talent du royaume au maximum ---

    @Test
    void pureLineageIsRememberedOnlyWhenAsked() {
        assertTrue(new Human(Kingdom.VEYRATH, true).isPureLineage());
        assertFalse(new Human(Kingdom.VEYRATH).isPureLineage(), "un noble ordinaire n'est pas une lignée pure");
        assertFalse(new Human(HumanOrigin.COMMONER).isPureLineage());
    }

    @Test
    void pureLineageChanceIsOneInTwenty() {
        assertEquals(0.05, Human.PURE_LINEAGE_CHANCE);
    }

    @Test
    void pureVeyrathAlwaysHasMaxEndurance() {
        Human pure = new Human(Kingdom.VEYRATH, true);
        assertEquals(Set.of(Race.BIRTH_MAX), valuesOf(pure, StatType.ENDURANCE));
        assertEquals(range(0, Race.MALUS_MAX), valuesOf(pure, StatType.AGILITY), "les autres stats restent tirées");
    }

    @Test
    void pureDrakerAlwaysHasMaxStrengthAndAuraButNoMana() {
        Human pure = new Human(Kingdom.DRAKER, true);
        assertEquals(Set.of(Race.BIRTH_MAX), valuesOf(pure, StatType.STRENGTH));
        assertEquals(Set.of(Race.BIRTH_MAX), valuesOf(pure, StatType.AURA));
        assertEquals(Set.of(0), valuesOf(pure, StatType.MANA));
    }

    @Test
    void pureVaelithAlwaysHasMaxManaButNoAura() {
        Human pure = new Human(Kingdom.VAELITH, true);
        assertEquals(Set.of(Race.BIRTH_MAX), valuesOf(pure, StatType.MANA));
        assertEquals(Set.of(0), valuesOf(pure, StatType.AURA));
    }

    @Test
    void pureLineageKeepsOtherStatsRandom() {
        Human pure = new Human(Kingdom.DRAKER, true);
        assertEquals(range(0, Race.BIRTH_MAX), valuesOf(pure, StatType.VITALITY));
        assertEquals(giftRange(Race.LATENT_MIN, Race.HOLY_MAX), valuesOf(pure, StatType.HOLY));
    }

    // --- Église : toujours du Sacré, entre 3 et 8 ---

    @Test
    void churchAlwaysHasHolyBetweenThreeAndEight() {
        assertEquals(range(Human.CHURCH_HOLY_MIN, Human.CHURCH_HOLY_MAX), valuesOf(new Human(HumanOrigin.CHURCH), StatType.HOLY));
    }

    @Test
    void onlyChurchGoesAboveHolyMax() {
        for (Human human : everyKindOfHuman()) {
            if (human.getOrigin() != HumanOrigin.CHURCH) {
                for (int value : valuesOf(human, StatType.HOLY)) {
                    assertTrue(value <= Race.HOLY_MAX, human.getOrigin() + " a un Sacré de " + value);
                }
            }
        }
    }

    // --- Règles de toute race, vraies pour chaque sorte d'humain ---

    @Test
    void humansNeverHaveForest() {
        for (Human human : everyKindOfHuman()) {
            assertEquals(Set.of(0), valuesOf(human, StatType.FOREST), human.getOrigin().toString());
        }
    }

    @Test
    void manaAndAuraNeverTogether() {
        for (Human human : everyKindOfHuman()) {
            Random random = new Random(42);
            for (int i = 0; i < BIRTHS; i++) {
                Stats stats = human.rollStats(random);
                assertFalse(stats.get(StatType.MANA) > 0 && stats.get(StatType.AURA) > 0, human.getOrigin().toString());
            }
        }
    }
}
