package fr.deadmansarena.model.being;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Le sexe s'affiche en français à l'écran. */
class GenderTest {

    @Test
    void displayNamesAreInFrench() {
        assertEquals("Homme", Gender.MALE.getDisplayName());
        assertEquals("Femme", Gender.FEMALE.getDisplayName());
    }
}
