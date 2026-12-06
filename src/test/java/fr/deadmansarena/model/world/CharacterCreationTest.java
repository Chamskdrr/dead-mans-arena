package fr.deadmansarena.model.world;

import fr.deadmansarena.model.being.Gender;
import fr.deadmansarena.model.being.Player;
import fr.deadmansarena.model.race.NorthBarbarian;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/** L'écran de création : race et stats tirées, prénom et sexe choisis, pas de spécialisation. */
class CharacterCreationTest {

    /** Cherche une naissance de barbare du Nord : son nom dépend du sexe (« fils de » / « fille de »). */
    private static CharacterCreation northBarbarianCreation() {
        for (int seed = 0; seed < 1000; seed++) {
            CharacterCreation creation = new CharacterCreation(new Random(seed));
            if (creation.getBirth().race() instanceof NorthBarbarian) {
                return creation;
            }
        }
        throw new AssertionError("aucun barbare du Nord en 1000 tirages");
    }

    @Test
    void birthIsRolledAtStart() {
        Birth birth = new CharacterCreation(new Random(1)).getBirth();
        assertNotNull(birth.race());
        assertNotNull(birth.gender());
        assertNotNull(birth.stats());
    }

    @Test
    void sameSeedGivesSameBirth() {
        Birth a = new CharacterCreation(new Random(7)).getBirth();
        Birth b = new CharacterCreation(new Random(7)).getBirth();
        assertEquals(a.race().getClass(), b.race().getClass());
        assertEquals(a.gender(), b.gender());
    }

    @Test
    void aFirstNameIsEnough() {
        assertTrue(new CharacterCreation(new Random(1)).canCreate("Aldric"));
    }

    @Test
    void blankFirstNameIsRefused() {
        CharacterCreation creation = new CharacterCreation(new Random(1));
        assertFalse(creation.canCreate(""));
        assertFalse(creation.canCreate("   "), "des espaces seuls ne font pas un prénom");
    }

    @Test
    void createKeepsRaceAndStatsButUsesTheChosenGender() {
        CharacterCreation creation = new CharacterCreation(new Random(1));
        Gender other = creation.getBirth().gender() == Gender.MALE ? Gender.FEMALE : Gender.MALE;

        Player player = creation.create("Aldric", other);

        assertEquals(other, player.getGender(), "le joueur peut changer le sexe proposé");
        assertSame(creation.getBirth().race(), player.getRace());
        assertSame(creation.getBirth().stats(), player.getStats());
        assertTrue(player.getName().contains("Aldric"), player.getName());
    }

    @Test
    void playerIsCreatedWithoutSpecialization() {
        Player player = new CharacterCreation(new Random(1)).create("Aldric", Gender.MALE);
        assertNull(player.getSpecialization(), "la spécialisation se choisit à l'armurerie");
    }

    @Test
    void familyNameFollowsTheChosenGender() {
        assertTrue(northBarbarianCreation().create("Bjorn", Gender.MALE).getName().contains(" fils de "));
        assertTrue(northBarbarianCreation().create("Sigrid", Gender.FEMALE).getName().contains(" fille de "));
    }

    @Test
    void createTrimsSpacesAroundTheFirstName() {
        Player player = new CharacterCreation(new Random(1)).create("  Aldric  ", Gender.MALE);
        assertTrue(player.getName().contains("Aldric"));
        assertFalse(player.getName().contains("  "), "pas de double espace : " + player.getName());
        assertEquals(player.getName().trim(), player.getName());
    }

    @Test
    void createRefusesABlankFirstName() {
        assertThrows(IllegalArgumentException.class,
                () -> new CharacterCreation(new Random(1)).create(" ", Gender.MALE));
    }
}
