package fr.deadmansarena.model.world;

import fr.deadmansarena.model.being.Gender;
import fr.deadmansarena.model.race.Elf;
import fr.deadmansarena.model.race.Human;
import fr.deadmansarena.model.race.HumanOrigin;
import fr.deadmansarena.model.race.Kingdom;
import fr.deadmansarena.model.race.Race;
import fr.deadmansarena.model.stat.StatType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/** Vérifie les tirages de naissance sur un grand nombre de naissances (docs/tasks/plan.md). */
class BirthGeneratorTest {

    private static final int BIRTHS = 50_000;
    private static final double TOLERANCE = 0.02;

    /** Les races de BIRTHS naissances, tirées une seule fois pour tous les tests. */
    private static final List<Race> RACES = new ArrayList<>();

    @BeforeAll
    static void rollManyBirths() {
        BirthGenerator generator = new BirthGenerator(new Random(42));
        for (int i = 0; i < BIRTHS; i++) {
            RACES.add(generator.rollRace());
        }
    }

    private static List<Human> humans() {
        List<Human> humans = new ArrayList<>();
        for (Race race : RACES) {
            if (race instanceof Human human) {
                humans.add(human);
            }
        }
        return humans;
    }

    private static List<Human> nobles() {
        List<Human> nobles = new ArrayList<>();
        for (Human human : humans()) {
            if (human.getOrigin() == HumanOrigin.FALLEN_NOBLE) {
                nobles.add(human);
            }
        }
        return nobles;
    }

    // --- Races ---

    @Test
    void eachRaceIsBornOneTimeInFive() {
        Map<String, Integer> counts = new HashMap<>();
        for (Race race : RACES) {
            counts.merge(race.getClass().getSimpleName(), 1, Integer::sum);
        }
        assertEquals(5, counts.size(), "les 5 races doivent naître : " + counts.keySet());
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            assertEquals(0.20, (double) entry.getValue() / BIRTHS, TOLERANCE, entry.getKey());
        }
    }

    // --- Humains ---

    @Test
    void humanOriginsFollowTheirShares() {
        List<Human> humans = humans();
        Map<HumanOrigin, Integer> counts = new EnumMap<>(HumanOrigin.class);
        for (Human human : humans) {
            counts.merge(human.getOrigin(), 1, Integer::sum);
        }
        for (HumanOrigin origin : HumanOrigin.values()) {
            double share = (double) counts.getOrDefault(origin, 0) / humans.size();
            assertEquals(origin.share(), share, TOLERANCE, origin.toString());
        }
    }

    @Test
    void everyNobleHasAKingdomAndOnlyThem() {
        for (Human human : humans()) {
            boolean noble = human.getOrigin() == HumanOrigin.FALLEN_NOBLE;
            assertEquals(noble, human.getKingdom() != null, human.getOrigin() + " / " + human.getKingdom());
        }
    }

    @Test
    void onlyNoblesCanBePureLineages() {
        for (Human human : humans()) {
            if (human.getOrigin() != HumanOrigin.FALLEN_NOBLE) {
                assertFalse(human.isPureLineage(), human.getOrigin().toString());
            }
        }
    }

    @Test
    void kingdomsAreOneThirdEachAmongNobles() {
        List<Human> nobles = nobles();
        Map<Kingdom, Integer> counts = new EnumMap<>(Kingdom.class);
        for (Human noble : nobles) {
            counts.merge(noble.getKingdom(), 1, Integer::sum);
        }
        for (Kingdom kingdom : Kingdom.values()) {
            double share = (double) counts.getOrDefault(kingdom, 0) / nobles.size();
            assertEquals(1.0 / 3, share, 0.04, kingdom.toString());
        }
    }

    @Test
    void aboutFivePercentOfNoblesArePureLineages() {
        List<Human> nobles = nobles();
        int pure = 0;
        for (Human noble : nobles) {
            if (noble.isPureLineage()) {
                pure++;
            }
        }
        assertTrue(pure > 0, "au moins une lignée pure doit naître");
        assertEquals(Human.PURE_LINEAGE_CHANCE, (double) pure / nobles.size(), TOLERANCE);
    }

    // --- Sexe ---

    @Test
    void eachGenderIsBornHalfTheTime() {
        BirthGenerator generator = new BirthGenerator(new Random(42));
        int males = 0;
        for (int i = 0; i < BIRTHS; i++) {
            if (generator.rollGender() == Gender.MALE) {
                males++;
            }
        }
        assertEquals(0.5, (double) males / BIRTHS, TOLERANCE);
    }

    // --- Naissance complète ---

    @Test
    void birthGivesRaceGenderAndStats() {
        Birth birth = new BirthGenerator(new Random(42)).rollBirth();
        assertNotNull(birth.race());
        assertNotNull(birth.gender());
        assertNotNull(birth.stats());
    }

    @Test
    void statsAreRolledByTheBornRace() {
        // Seul l'elfe a la Forêt : elle doit apparaître chez tous les elfes, et chez eux seulement
        BirthGenerator generator = new BirthGenerator(new Random(42));
        for (int i = 0; i < 5_000; i++) {
            Birth birth = generator.rollBirth();
            boolean elf = birth.race() instanceof Elf;
            assertEquals(elf, birth.stats().get(StatType.FOREST) > 0, birth.race().getClass().getSimpleName());
        }
    }

    @Test
    void sameSeedGivesSameFullBirth() {
        Birth first = new BirthGenerator(new Random(7)).rollBirth();
        Birth second = new BirthGenerator(new Random(7)).rollBirth();
        assertEquals(first.race().getClass(), second.race().getClass());
        assertEquals(first.gender(), second.gender());
        for (StatType type : StatType.values()) {
            assertEquals(first.stats().get(type), second.stats().get(type), type.toString());
        }
    }

    // --- Reproductibilité ---

    @Test
    void sameSeedGivesSameBirths() {
        BirthGenerator first = new BirthGenerator(new Random(7));
        BirthGenerator second = new BirthGenerator(new Random(7));
        for (int i = 0; i < 100; i++) {
            Race a = first.rollRace();
            Race b = second.rollRace();
            assertEquals(a.getClass(), b.getClass());
            if (a instanceof Human humanA && b instanceof Human humanB) {
                assertEquals(humanA.getOrigin(), humanB.getOrigin());
                assertEquals(humanA.getKingdom(), humanB.getKingdom());
                assertEquals(humanA.isPureLineage(), humanB.isPureLineage());
            }
        }
    }
}
