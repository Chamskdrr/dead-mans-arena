package fr.deadmansarena.model.being;

import fr.deadmansarena.model.race.Dwarf;
import fr.deadmansarena.model.race.Race;
import fr.deadmansarena.model.specialization.Dps;
import fr.deadmansarena.model.specialization.DpsVariant;
import fr.deadmansarena.model.specialization.Healer;
import fr.deadmansarena.model.specialization.Specialization;
import fr.deadmansarena.model.specialization.Warrior;
import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.stat.Stats;
import fr.deadmansarena.model.world.Birth;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Le joueur naît sans spécialisation et la choisit à l'armurerie (BLOCKED refusée, WEAK acceptée). */
class PlayerTest {

    /** Un nain dont on choisit les stats. */
    private static Player dwarfWith(Stats stats) {
        return new Player("Dorin de la lignée de Borrek", new Birth(new Dwarf(), Gender.MALE, stats));
    }

    @Test
    void takesEverythingFromItsBirth() {
        Race race = new Dwarf();
        Stats stats = new Stats();
        Player player = new Player("Helga de la lignée de Durgan", new Birth(race, Gender.FEMALE, stats));

        assertEquals("Helga de la lignée de Durgan", player.getName());
        assertEquals(Gender.FEMALE, player.getGender());
        assertSame(race, player.getRace());
        assertSame(stats, player.getStats(), "le joueur garde les stats tirées à sa naissance");
    }

    @Test
    void isBornWithoutSpecialization() {
        assertNull(dwarfWith(new Stats()).getSpecialization(), "il choisit à l'armurerie, pas à la naissance");
    }

    @Test
    void isABeingWithFullHp() {
        Stats stats = new Stats();
        stats.set(StatType.VITALITY, 5);
        Being being = dwarfWith(stats);
        assertEquals(70, being.getMaxHp());
        assertEquals(70, being.getHp(), "le joueur commence avec tous ses PV");
    }

    @Test
    void choosingAnAllowedSpecializationKeepsIt() {
        Stats stats = new Stats();
        stats.set(StatType.HOLY, 3);
        Player player = dwarfWith(stats);
        Specialization healer = new Healer();

        player.chooseSpecialization(healer);

        assertSame(healer, player.getSpecialization());
    }

    @Test
    void weakSpecializationIsAccepted() {
        // Sans Aura, Holy ni Forêt, le Guerrier est WEAK : le joueur a le droit de le prendre
        Player player = dwarfWith(new Stats());
        Specialization warrior = new Warrior();
        player.chooseSpecialization(warrior);
        assertSame(warrior, player.getSpecialization());
    }

    @Test
    void blockedSpecializationIsRefusedWithItsReason() {
        Player player = dwarfWith(new Stats());

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> player.chooseSpecialization(new Healer()));

        assertEquals(new Healer().check(player.getStats()).reason(), error.getMessage(),
                "le message explique pourquoi l'arme refuse");
        assertNull(player.getSpecialization(), "un refus ne change rien");
    }

    @Test
    void aRefusalKeepsThePreviousChoice() {
        Player player = dwarfWith(new Stats());
        Specialization warrior = new Warrior();
        player.chooseSpecialization(warrior);

        assertThrows(IllegalArgumentException.class, () -> player.chooseSpecialization(new Dps(DpsVariant.MAGE)));

        assertSame(warrior, player.getSpecialization());
    }
}
