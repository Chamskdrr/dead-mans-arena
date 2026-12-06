package fr.deadmansarena.model.race;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Chaque race s'affiche en français, quelle que soit la façon dont elle a été créée. */
class RaceDisplayNameTest {

    @Test
    void eachRaceHasItsFrenchName() {
        assertEquals("Nain", new Dwarf().getDisplayName());
        assertEquals("Elfe", new Elf().getDisplayName());
        assertEquals("Barbare du Nord", new NorthBarbarian().getDisplayName());
        assertEquals("Barbare du Sud", new SouthBarbarian().getDisplayName());
    }

    @Test
    void everyHumanIsHumainWhateverItsOrigin() {
        for (HumanOrigin origin : HumanOrigin.values()) {
            if (origin != HumanOrigin.FALLEN_NOBLE) {
                assertEquals("Humain", new Human(origin).getDisplayName(), origin.name());
            }
        }
        for (Kingdom kingdom : Kingdom.values()) {
            assertEquals("Humain", new Human(kingdom).getDisplayName(), kingdom.name());
        }
    }

    @Test
    void polymorphismPicksTheRightName() {
        Race race = new Dwarf();
        assertEquals("Nain", race.getDisplayName(), "la variable est une Race, l'objet est un Nain");
    }
}
