package fr.deadmansarena.model.race;

import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.stat.Stats;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RaceTest {

    private static final int BIRTHS = 10_000;
    private static final double TOLERANCE = 0.02;

    /** Race de test : chances de Mana, de Sacré et d'Aura au choix, ni bonus ni malus. */
    private static Race race(double mana, double holy, double aura) {
        return new Race() {
            @Override
            public String getDisplayName() {
                return "Race de test";
            }

            @Override
            public String getAssetName() {
                return "test";
            }

            @Override
            protected double manaChance() {
                return mana;
            }

            @Override
            protected double holyChance() {
                return holy;
            }

            @Override
            protected double auraChance() {
                return aura;
            }
        };
    }

    /** Race de test : Force en bonus, Vitalité en malus. */
    private static final Race STRONG_BUT_FRAGILE = new Race() {
        @Override
        public String getDisplayName() {
            return "Race de test";
        }

        @Override
        public String getAssetName() {
            return "test";
        }

        @Override
        protected double manaChance() {
            return 0;
        }

        @Override
        protected double holyChance() {
            return 0;
        }

        @Override
        protected double auraChance() {
            return 0;
        }

        @Override
        protected Set<StatType> bonuses() {
            return EnumSet.of(StatType.STRENGTH);
        }

        @Override
        protected Set<StatType> maluses() {
            return EnumSet.of(StatType.VITALITY);
        }
    };

    /** Toutes les valeurs prises par une stat sur BIRTHS naissances (0 compris). */
    private static Set<Integer> valuesOf(Race race, StatType type) {
        Random random = new Random(42);
        Set<Integer> values = new HashSet<>();
        for (int i = 0; i < BIRTHS; i++) {
            values.add(race.rollStats(random).get(type));
        }
        return values;
    }

    /** Part des naissances où la stat est au-dessus de 0. */
    private static double shareAboveZero(Race race, StatType type) {
        Random random = new Random(42);
        int count = 0;
        for (int i = 0; i < BIRTHS; i++) {
            if (race.rollStats(random).get(type) > 0) {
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

    // --- Stats physiques ---

    @Test
    void normalStatCoversZeroToBirthMax() {
        assertEquals(range(0, Race.BIRTH_MAX), valuesOf(race(0, 0, 0), StatType.AGILITY));
    }

    @Test
    void bonusStatCoversBonusMinToBirthMax() {
        assertEquals(range(Race.BONUS_MIN, Race.BIRTH_MAX), valuesOf(STRONG_BUT_FRAGILE, StatType.STRENGTH));
    }

    @Test
    void malusStatCoversZeroToMalusMax() {
        assertEquals(range(0, Race.MALUS_MAX), valuesOf(STRONG_BUT_FRAGILE, StatType.VITALITY));
    }

    @Test
    void statsWithoutBonusOrMalusStayNormal() {
        assertEquals(range(0, Race.BIRTH_MAX), valuesOf(STRONG_BUT_FRAGILE, StatType.ENDURANCE));
    }

    // --- Mana et Sacré ---

    @Test
    void manaAppearsAsOftenAsItsChance() {
        assertEquals(0.30, shareAboveZero(race(0.30, 0, 0), StatType.MANA), TOLERANCE);
    }

    @Test
    void holyAppearsAsOftenAsItsChance() {
        assertEquals(0.15, shareAboveZero(race(0, 0.15, 0), StatType.HOLY), TOLERANCE);
    }

    @Test
    void zeroChanceMeansNeverGifted() {
        Race giftless = race(0, 0, 0);
        assertEquals(0, shareAboveZero(giftless, StatType.MANA));
        assertEquals(0, shareAboveZero(giftless, StatType.HOLY));
        assertEquals(0, shareAboveZero(giftless, StatType.AURA));
    }

    @Test
    void manaWhenPresentGoesFromLatentMinToBirthMax() {
        Set<Integer> expected = range(Race.LATENT_MIN, Race.BIRTH_MAX);
        expected.add(0);
        assertEquals(expected, valuesOf(race(0.5, 0, 0), StatType.MANA));
    }

    @Test
    void holyWhenPresentGoesFromLatentMinToHolyMax() {
        Set<Integer> expected = range(Race.LATENT_MIN, Race.HOLY_MAX);
        expected.add(0);
        assertEquals(expected, valuesOf(race(0, 0.5, 0), StatType.HOLY));
    }

    @Test
    void forestStaysZeroByDefault() {
        assertEquals(Set.of(0), valuesOf(race(1, 1, 1), StatType.FOREST));
    }

    // --- Aura ---

    @Test
    void auraAppearsAsOftenAsItsChanceWhenNoMana() {
        assertEquals(0.45, shareAboveZero(race(0, 0, 0.45), StatType.AURA), TOLERANCE);
    }

    @Test
    void auraWhenPresentGoesFromLatentMinToBirthMax() {
        Set<Integer> expected = range(Race.LATENT_MIN, Race.BIRTH_MAX);
        expected.add(0);
        assertEquals(expected, valuesOf(race(0, 0, 0.5), StatType.AURA));
    }

    @Test
    void manaAndAuraNeverTogether() {
        Race both = race(0.5, 0, 1);  // l'Aura serait toujours tirée si le Mana le permettait
        Random random = new Random(42);
        for (int i = 0; i < BIRTHS; i++) {
            Stats stats = both.rollStats(random);
            assertFalse(stats.get(StatType.MANA) > 0 && stats.get(StatType.AURA) > 0,
                    "un être est né avec du Mana et de l'Aura");
        }
    }

    @Test
    void everyoneWithoutManaGetsAuraWhenChanceIsCertain() {
        Race both = race(0.5, 0, 1);
        Random random = new Random(42);
        for (int i = 0; i < BIRTHS; i++) {
            Stats stats = both.rollStats(random);
            if (stats.get(StatType.MANA) == 0) {
                assertTrue(stats.get(StatType.AURA) > 0);
            }
        }
    }

    // --- Réglages des limites (utilisés par les origines humaines) ---

    /** Race de test qui change toutes les limites : normale 2-10, Mana 4-10, Sacré 3-8. */
    private static final Race CUSTOM_LIMITS = new Race() {
        @Override
        public String getDisplayName() {
            return "Race de test";
        }

        @Override
        public String getAssetName() {
            return "test";
        }

        @Override
        protected double manaChance() {
            return 0.5;
        }

        @Override
        protected double holyChance() {
            return 0.5;
        }

        @Override
        protected double auraChance() {
            return 0;
        }

        @Override
        protected int normalMin() {
            return 2;
        }

        @Override
        protected int manaMin() {
            return 4;
        }

        @Override
        protected int holyMin() {
            return 3;
        }

        @Override
        protected int holyMax() {
            return 8;
        }
    };

    @Test
    void defaultLimitsAreTheBirthRules() {
        Race race = race(0, 0, 0);
        assertEquals(0, race.normalMin());
        assertEquals(Race.LATENT_MIN, race.manaMin());
        assertEquals(Race.LATENT_MIN, race.holyMin());
        assertEquals(Race.HOLY_MAX, race.holyMax());
    }

    @Test
    void normalMinChangesNormalStats() {
        assertEquals(range(2, Race.BIRTH_MAX), valuesOf(CUSTOM_LIMITS, StatType.AGILITY));
    }

    @Test
    void manaMinChangesManaWhenPresent() {
        Set<Integer> expected = range(4, Race.BIRTH_MAX);
        expected.add(0);
        assertEquals(expected, valuesOf(CUSTOM_LIMITS, StatType.MANA));
    }

    @Test
    void holyMinAndMaxChangeHolyWhenPresent() {
        Set<Integer> expected = range(3, 8);
        expected.add(0);
        assertEquals(expected, valuesOf(CUSTOM_LIMITS, StatType.HOLY));
    }

    // --- Reproductibilité ---

    @Test
    void sameSeedGivesSameBeing() {
        Race race = race(0.5, 0.5, 0.5);
        Stats first = race.rollStats(new Random(7));
        Stats second = race.rollStats(new Random(7));
        for (StatType type : StatType.values()) {
            assertEquals(first.get(type), second.get(type));
        }
    }
}
