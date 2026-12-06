package fr.deadmansarena.model.specialization;

import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.stat.Stats;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Le Guerrier n'est jamais bloqué ; un don de renfort le rend OK (docs/tasks/plan.md, Spécialisations). */
class WarriorTest {

    private final Warrior warrior = new Warrior();

    private static Stats statsWith(StatType type, int value) {
        Stats stats = new Stats();
        stats.set(type, value);
        return stats;
    }

    @Test
    void nameIsGuerrier() {
        assertEquals("Guerrier", warrior.getName());
    }

    @Test
    void eachReinforcementGiftMakesHimOk() {
        StatType[] gifts = {StatType.AURA, StatType.HOLY, StatType.FOREST};
        for (StatType gift : gifts) {
            assertEquals(Availability.Status.OK, warrior.check(statsWith(gift, 1)).status(), gift.toString());
        }
    }

    @Test
    void withoutGiftHeIsWeakButNeverBlocked() {
        // Le Mana n'aide pas le Guerrier : seuls l'Aura, le Holy et la Forêt comptent
        Stats stats = statsWith(StatType.MANA, 10);
        stats.set(StatType.STRENGTH, 10);
        Availability availability = warrior.check(stats);
        assertEquals(Availability.Status.WEAK, availability.status());
        assertFalse(availability.reason().isBlank());
    }

    @Test
    void emptyStatsAreWeakNotBlocked() {
        assertEquals(Availability.Status.WEAK, warrior.check(new Stats()).status());
    }
}
