package fr.deadmansarena.model.specialization;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Vérifie les armes de l'armurerie : chaque arme donne la bonne spécialisation, neuve à chaque fois. */
class WeaponTest {

    @Test
    void theShieldMakesAWarrior() {
        assertInstanceOf(Warrior.class, Weapon.SHIELD.specialization());
    }

    @Test
    void theSwordMakesAPhysicalDps() {
        Dps dps = assertInstanceOf(Dps.class, Weapon.SWORD.specialization());
        assertEquals(DpsVariant.PHYSICAL, dps.getVariant());
    }

    @Test
    void theStaffMakesAMage() {
        Dps dps = assertInstanceOf(Dps.class, Weapon.STAFF.specialization());
        assertEquals(DpsVariant.MAGE, dps.getVariant());
    }

    @Test
    void theRelicMakesAHealer() {
        assertInstanceOf(Healer.class, Weapon.RELIC.specialization());
    }

    @Test
    void eachCallGivesANewSpecialization() {
        // deux joueurs qui prennent la même arme ne doivent pas partager le même objet
        assertNotSame(Weapon.SHIELD.specialization(), Weapon.SHIELD.specialization());
    }

    @Test
    void everyWeaponHasAFrenchName() {
        assertEquals("Bouclier", Weapon.SHIELD.getDisplayName());
        assertEquals("Épée", Weapon.SWORD.getDisplayName());
        assertEquals("Bâton", Weapon.STAFF.getDisplayName());
        assertEquals("Relique", Weapon.RELIC.getDisplayName());
    }

    @Test
    void thereAreFourWeaponsInDisplayOrder() {
        assertArrayEquals(new Weapon[]{Weapon.SHIELD, Weapon.SWORD, Weapon.STAFF, Weapon.RELIC}, Weapon.values());
    }
}
