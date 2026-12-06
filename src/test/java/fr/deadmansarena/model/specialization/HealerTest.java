package fr.deadmansarena.model.specialization;

import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.stat.Stats;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Le Soigneur a besoin de Holy ou de Forêt (docs/tasks/plan.md, Spécialisations). */
class HealerTest {

    private final Healer healer = new Healer();

    private static Stats statsWith(StatType type, int value) {
        Stats stats = new Stats();
        stats.set(type, value);
        return stats;
    }

    @Test
    void nameIsSoigneur() {
        assertEquals("Soigneur", healer.getName());
    }

    @Test
    void holyAllowsHealing() {
        assertEquals(Availability.Status.OK, healer.check(statsWith(StatType.HOLY, 1)).status());
    }

    @Test
    void forestAllowsHealing() {
        assertEquals(Availability.Status.OK, healer.check(statsWith(StatType.FOREST, 4)).status());
    }

    @Test
    void neitherHolyNorForestBlocksHealing() {
        // Beaucoup de Mana et de Force ne suffisent pas : il faut un don de soin
        Stats stats = statsWith(StatType.MANA, 10);
        stats.set(StatType.STRENGTH, 10);
        Availability availability = healer.check(stats);
        assertEquals(Availability.Status.BLOCKED, availability.status());
        assertFalse(availability.reason().isBlank(), "le joueur doit savoir pourquoi");
    }

    @Test
    void everyAnswerGivesAReason() {
        assertFalse(healer.check(statsWith(StatType.HOLY, 3)).reason().isBlank());
    }
}
