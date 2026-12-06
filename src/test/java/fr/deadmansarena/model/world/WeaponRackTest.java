package fr.deadmansarena.model.world;

import com.badlogic.gdx.math.Rectangle;
import fr.deadmansarena.model.being.Gender;
import fr.deadmansarena.model.being.Player;
import fr.deadmansarena.model.race.Dwarf;
import fr.deadmansarena.model.specialization.Dps;
import fr.deadmansarena.model.specialization.Weapon;
import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.stat.Stats;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Le présentoir du bâton (Mage) : à portée sous lui seulement, et le choix suit le Mana du joueur
 * (0 = bloqué, 1 à 3 = faible avec confirmation, au-delà = pris tout de suite).
 */
class WeaponRackTest {
    /** Le présentoir du bâton, mesuré dans l'armurerie : x de 659 à 846, bas à y = 498. */
    private final WeaponRack staffRack = new WeaponRack(Weapon.STAFF, new Rectangle(659, 498, 187, 126));

    /** Un joueur dont on choisit le Mana. */
    private static Player playerWithMana(int mana) {
        Stats stats = new Stats();
        stats.set(StatType.MANA, mana);
        return new Player("Dorin", new Birth(new Dwarf(), Gender.MALE, stats));
    }

    @Test
    void isInReachJustBelowTheRack() {
        assertTrue(staffRack.isInReach(750, 482), "pieds contre le présentoir");
        assertTrue(staffRack.isInReach(750, 430), "68 px sous lui : encore à portée");
        assertFalse(staffRack.isInReach(750, 429), "un pixel plus bas : trop loin");
    }

    @Test
    void isInReachOnlyBetweenItsEdges() {
        assertTrue(staffRack.isInReach(659, 450), "bord gauche compris");
        assertTrue(staffRack.isInReach(846, 450), "bord droit compris");
        assertFalse(staffRack.isInReach(658, 450));
        assertFalse(staffRack.isInReach(847, 450));
    }

    @Test
    void promptNamesTheWeapon() {
        assertEquals("Bâton : E pour prendre", staffRack.getPrompt());
    }

    @Test
    void blockedWeaponIsRefusedEvenTwice() {
        Player player = playerWithMana(0);

        assertEquals("Sans Mana, impossible de lancer des sorts", staffRack.interact(player));
        assertEquals("Sans Mana, impossible de lancer des sorts", staffRack.interact(player),
                "insister ne débloque pas l'arme");
        assertNull(player.getSpecialization());
    }

    @Test
    void weakWeaponAsksForConfirmationThenIsTaken() {
        Player player = playerWithMana(2);

        assertEquals("Peu de Mana : sorts limités (E pour confirmer)", staffRack.interact(player));
        assertNull(player.getSpecialization(), "le premier appui prévient seulement");

        assertEquals("Tu prends : Bâton", staffRack.interact(player));
        assertInstanceOf(Dps.class, player.getSpecialization());
    }

    @Test
    void okWeaponIsTakenAtOnce() {
        Player player = playerWithMana(5);

        assertEquals("Tu prends : Bâton", staffRack.interact(player));
        assertInstanceOf(Dps.class, player.getSpecialization());
    }
}
