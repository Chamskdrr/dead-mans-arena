package fr.deadmansarena.model.stat;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Chaque stat a un nom français pour l'écran, différent de son nom de code anglais. */
class StatTypeTest {

    @Test
    void displayNamesAreInFrench() {
        assertEquals("Force", StatType.STRENGTH.getDisplayName());
        assertEquals("Vitalité", StatType.VITALITY.getDisplayName());
        assertEquals("Forêt", StatType.FOREST.getDisplayName());
    }

    @Test
    void everyStatHasItsOwnDisplayName() {
        Set<String> names = new HashSet<>();
        for (StatType type : StatType.values()) {
            assertFalse(type.getDisplayName().isBlank(), type.name());
            assertTrue(names.add(type.getDisplayName()), "nom en double : " + type.getDisplayName());
        }
    }

    @Test
    void codeNameStaysInEnglish() {
        assertEquals("STRENGTH", StatType.STRENGTH.name());
    }
}
