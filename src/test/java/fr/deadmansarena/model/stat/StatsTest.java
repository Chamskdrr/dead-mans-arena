package fr.deadmansarena.model.stat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StatsTest {

    @Test
    void newStatsStartAtZero() {
        Stats stats = new Stats();
        for (StatType type : StatType.values()) {
            assertEquals(0, stats.get(type));
        }
    }

    @Test
    void setChangesTheValue() {
        Stats stats = new Stats();
        stats.set(StatType.AGILITY, 7);
        assertEquals(7, stats.get(StatType.AGILITY));
    }

    @Test
    void trainableStatAtZeroIsUsable() {
        Stats stats = new Stats();
        assertTrue(stats.isUsable(StatType.STRENGTH));
    }

    @Test
    void latentStatsAtZeroAreLocked() {
        Stats stats = new Stats();
        assertFalse(stats.isUsable(StatType.MANA));
        assertFalse(stats.isUsable(StatType.AURA));
        assertFalse(stats.isUsable(StatType.HOLY));
        assertFalse(stats.isUsable(StatType.FOREST));
    }

    @Test
    void latentStatAboveZeroIsUsable() {
        Stats stats = new Stats();
        stats.set(StatType.MANA, 1);
        assertTrue(stats.isUsable(StatType.MANA));
    }

    @Test
    void canHealWithHoly() {
        Stats stats = new Stats();
        stats.set(StatType.HOLY, 3);
        assertTrue(stats.canHeal());
    }

    @Test
    void canHealWithForest() {
        Stats stats = new Stats();
        stats.set(StatType.FOREST, 3);
        assertTrue(stats.canHeal());
    }

    @Test
    void cannotHealWithoutHolyOrForest() {
        Stats stats = new Stats();
        stats.set(StatType.MANA, 10);
        assertFalse(stats.canHeal());
    }

    @Test
    void setRejectsValueAboveMax() {
        Stats stats = new Stats();
        assertThrows(IllegalArgumentException.class, () -> stats.set(StatType.STRENGTH, Stat.MAX + 1));
    }
}
