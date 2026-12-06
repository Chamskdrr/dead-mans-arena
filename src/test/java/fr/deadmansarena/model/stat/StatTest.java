package fr.deadmansarena.model.stat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StatTest {

    @Test
    void latentStatAboveZeroIsUsable() {
        Stat mana = new LatentStat(8);
        assertTrue(mana.isUsable());
    }

    @Test
    void trainableStatAtZeroIsUsable() {
        Stat strength = new TrainableStat(0);
        assertTrue(strength.isUsable());
    }

    @Test
    void valueAboveMaxIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new TrainableStat(101));
    }


    @Test
    void latentStatAtZeroIsNotUsable() {
        Stat mana = new LatentStat(0);
        assertFalse(mana.isUsable());
    }
}
