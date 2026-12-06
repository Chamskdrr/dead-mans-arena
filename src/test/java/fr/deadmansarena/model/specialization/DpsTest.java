package fr.deadmansarena.model.specialization;

import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.stat.Stats;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** DPS physique = règles du Guerrier ; Mage = règles de la Mana (docs/tasks/plan.md, Spécialisations). */
class DpsTest {

    private final Dps physical = new Dps(DpsVariant.PHYSICAL);
    private final Dps mage = new Dps(DpsVariant.MAGE);

    private static Stats statsWith(StatType type, int value) {
        Stats stats = new Stats();
        stats.set(type, value);
        return stats;
    }

    @Test
    void namesDependOnVariant() {
        assertEquals("DPS", physical.getName());
        assertEquals("Mage", mage.getName());
    }

    @Test
    void variantIsKept() {
        assertEquals(DpsVariant.PHYSICAL, physical.getVariant());
        assertEquals(DpsVariant.MAGE, mage.getVariant());
    }

    @Test
    void physicalIsOkWithEachReinforcementGift() {
        StatType[] gifts = {StatType.AURA, StatType.HOLY, StatType.FOREST};
        for (StatType gift : gifts) {
            assertEquals(Availability.Status.OK, physical.check(statsWith(gift, 1)).status(), gift.toString());
        }
    }

    @Test
    void physicalWithoutGiftIsWeakNeverBlocked() {
        // La Mana n'aide pas le DPS physique
        Availability availability = physical.check(statsWith(StatType.MANA, 10));
        assertEquals(Availability.Status.WEAK, availability.status());
        assertFalse(availability.reason().isBlank());
    }

    @Test
    void mageWithoutManaIsBlocked() {
        Availability availability = mage.check(new Stats());
        assertEquals(Availability.Status.BLOCKED, availability.status());
        assertFalse(availability.reason().isBlank(), "le joueur doit savoir pourquoi");
    }

    @Test
    void mageWithLittleManaIsWeak() {
        assertEquals(Availability.Status.WEAK, mage.check(statsWith(StatType.MANA, 1)).status());
        assertEquals(Availability.Status.WEAK, mage.check(statsWith(StatType.MANA, Dps.MAGE_WEAK_MANA)).status());
    }

    @Test
    void mageWithEnoughManaIsOk() {
        assertEquals(Availability.Status.OK, mage.check(statsWith(StatType.MANA, Dps.MAGE_WEAK_MANA + 1)).status());
    }

    @Test
    void mageIgnoresReinforcementGifts() {
        // Aura, Holy et Forêt ne remplacent pas la Mana pour lancer des sorts
        Stats stats = statsWith(StatType.AURA, 5);
        stats.set(StatType.HOLY, 5);
        stats.set(StatType.FOREST, 5);
        assertEquals(Availability.Status.BLOCKED, mage.check(stats).status());
    }
}
