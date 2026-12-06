package fr.deadmansarena.model.world;

import fr.deadmansarena.model.being.Gender;
import fr.deadmansarena.model.race.Dwarf;
import fr.deadmansarena.model.race.Elf;
import fr.deadmansarena.model.race.Human;
import fr.deadmansarena.model.race.HumanOrigin;
import fr.deadmansarena.model.race.Kingdom;
import fr.deadmansarena.model.race.NorthBarbarian;
import fr.deadmansarena.model.race.Race;
import fr.deadmansarena.model.race.SouthBarbarian;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Vérifie la forme des noms complets selon la race, l'origine et le royaume (docs/noms.md). */
class NameGeneratorTest {

    private static final String FIRST = "Aldric";
    /** Chaque nom est tiré plusieurs fois, pour essayer toutes les entrées des listes. */
    private static final int TRIES = 50;

    private final NameGenerator generator = new NameGenerator(new Random(42));

    private String name(Race race, Gender gender) {
        return generator.fullName(FIRST, new Birth(race, gender, race.rollStats(new Random(1))));
    }

    /** Le nom commence par le prénom, puis un espace, puis un vrai nom (pas vide). */
    private void assertFirstNameThenName(String fullName) {
        assertTrue(fullName.startsWith(FIRST + " "), fullName);
        assertTrue(fullName.length() > FIRST.length() + 1, fullName);
        assertFalse(fullName.endsWith(" "), fullName);
    }

    // --- Races ---

    @Test
    void dwarfIsNamedAfterAnAncestor() {
        for (int i = 0; i < TRIES; i++) {
            String fullName = name(new Dwarf(), Gender.MALE);
            assertTrue(fullName.startsWith(FIRST + " de la lignée de "), fullName);
            assertFirstNameThenName(fullName);
        }
    }

    @Test
    void elfCarriesALineage() {
        for (int i = 0; i < TRIES; i++) {
            assertFirstNameThenName(name(new Elf(), Gender.FEMALE));
        }
    }

    @Test
    void northBarbarianIsSonOrDaughterOfAParent() {
        for (int i = 0; i < TRIES; i++) {
            assertTrue(name(new NorthBarbarian(), Gender.MALE).startsWith(FIRST + " fils de "));
            assertTrue(name(new NorthBarbarian(), Gender.FEMALE).startsWith(FIRST + " fille de "));
        }
    }

    @Test
    void southBarbarianCarriesACrew() {
        for (int i = 0; i < TRIES; i++) {
            assertFirstNameThenName(name(new SouthBarbarian(), Gender.MALE));
        }
    }

    @Test
    void unknownRaceIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> name(unknownRace(), Gender.MALE));
    }

    /** Une race qui n'est aucune des 5 races du jeu. */
    private static Race unknownRace() {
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
        };
    }

    // --- Humains ---

    @Test
    void commonerGutterAndMercenaryCarryANameAfterTheFirstName() {
        HumanOrigin[] origins = {HumanOrigin.COMMONER, HumanOrigin.GUTTER, HumanOrigin.MERCENARY};
        for (HumanOrigin origin : origins) {
            for (int i = 0; i < TRIES; i++) {
                assertFirstNameThenName(name(new Human(origin), Gender.MALE));
            }
        }
    }

    @Test
    void churchGivesBrotherOrSisterOfTheWatch() {
        assertEquals("Frère Aldric de la Veille", name(new Human(HumanOrigin.CHURCH), Gender.MALE));
        assertEquals("Sœur Aldric de la Veille", name(new Human(HumanOrigin.CHURCH), Gender.FEMALE));
    }

    @Test
    void pureLineageCarriesTheKingdomName() {
        assertEquals("Aldric de Veyrath", name(new Human(Kingdom.VEYRATH, true), Gender.MALE));
        assertEquals("Aldric de Draker", name(new Human(Kingdom.DRAKER, true), Gender.MALE));
        assertEquals("Aldric de Vaelith", name(new Human(Kingdom.VAELITH, true), Gender.MALE));
    }

    @Test
    void ordinaryNobleCarriesAMinorHouseOfItsKingdom() {
        for (int i = 0; i < TRIES; i++) {
            assertMinorHouse(Kingdom.VEYRATH, "de Veyr", "de Veyrath");
            assertMinorHouse(Kingdom.DRAKER, "de Drak", "de Draker");
            assertMinorHouse(Kingdom.VAELITH, "de Vael", "de Vaelith");
        }
    }

    /** La maison commence par la racine du royaume, mais ce n'est jamais le nom réservé à la lignée pure. */
    private void assertMinorHouse(Kingdom kingdom, String root, String pureName) {
        String fullName = name(new Human(kingdom), Gender.MALE);
        assertTrue(fullName.startsWith(FIRST + " " + root), fullName);
        assertNotEquals(FIRST + " " + pureName, fullName);
    }

    // --- Prénoms des ennemis ---

    /** Tire beaucoup de prénoms et renvoie tous ceux qui sont sortis. */
    private Set<String> firstNames(Race race, Gender gender) {
        Birth birth = new Birth(race, gender, null);
        Set<String> names = new HashSet<>();
        for (int i = 0; i < 200; i++) {
            names.add(generator.randomFirstName(birth));
        }
        return names;
    }

    @Test
    void eachRaceAndGenderHasItsOwnFirstNames() {
        assertEquals(Set.of("Aldric", "Mathis", "Bertrand", "Gauvain", "Renaud", "Thibaut"),
                firstNames(new Human(HumanOrigin.COMMONER), Gender.MALE));
        assertEquals(Set.of("Eloane", "Isaure", "Maëlle", "Aveline", "Mahaut", "Clémence"),
                firstNames(new Human(HumanOrigin.COMMONER), Gender.FEMALE));
        assertEquals(Set.of("Elarion", "Thalanis", "Aerin", "Lysandre"), firstNames(new Elf(), Gender.MALE));
        assertEquals(Set.of("Sylvaë", "Neriel", "Elowen", "Ithiel"), firstNames(new Elf(), Gender.FEMALE));
        assertEquals(Set.of("Bjorn", "Ulfgar", "Grimnar", "Haldor"), firstNames(new NorthBarbarian(), Gender.MALE));
        assertEquals(Set.of("Ragna", "Hilda", "Solveig", "Astrid"), firstNames(new NorthBarbarian(), Gender.FEMALE));
        assertEquals(Set.of("Kaelo", "Tavi", "Rahim", "Oren"), firstNames(new SouthBarbarian(), Gender.MALE));
        assertEquals(Set.of("Mareva", "Yssa", "Naoru", "Lisha"), firstNames(new SouthBarbarian(), Gender.FEMALE));
        assertEquals(Set.of("Dorin", "Balgrim", "Krom", "Thorek"), firstNames(new Dwarf(), Gender.MALE));
        assertEquals(Set.of("Helga", "Thora", "Brunhild", "Dagna"), firstNames(new Dwarf(), Gender.FEMALE));
    }

    @Test
    void unknownRaceHasNoFirstName() {
        Birth birth = new Birth(unknownRace(), Gender.FEMALE, null);
        assertThrows(IllegalArgumentException.class, () -> generator.randomFirstName(birth));
    }

    // --- Reproductibilité ---

    @Test
    void sameSeedGivesSameNames() {
        NameGenerator first = new NameGenerator(new Random(7));
        NameGenerator second = new NameGenerator(new Random(7));
        Birth birth = new Birth(new Dwarf(), Gender.MALE, null);
        for (int i = 0; i < 20; i++) {
            assertEquals(first.fullName(FIRST, birth), second.fullName(FIRST, birth));
        }
    }
}
