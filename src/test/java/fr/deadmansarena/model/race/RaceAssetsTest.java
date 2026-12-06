package fr.deadmansarena.model.race;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Chaque race doit trouver ses images : une faute de frappe dans {@link Race#getAssetName()}
 * ferait planter le jeu au lancement (« File not found »). Ce test l'attrape avant.
 */
class RaceAssetsTest {

    private static final List<Race> ALL_RACES = List.of(
            new Dwarf(), new Elf(), new Human(HumanOrigin.COMMONER), new NorthBarbarian(), new SouthBarbarian());

    @Test
    void eachRaceHasItsBirthBackground() {
        for (Race race : ALL_RACES) {
            File background = new File("assets/backgrounds/birth_" + race.getAssetName() + ".png");
            assertTrue(background.isFile(), "image manquante : " + background.getPath());
        }
    }

    @Test
    void eachRaceHasItsFourSpecializationSprites() {
        for (Race race : ALL_RACES) {
            for (String sprite : List.of("warrior", "dps", "mage", "healer")) {
                for (String gender : List.of("male", "female")) {
                    File file = new File("assets/characters/" + race.getAssetName() + "/" + sprite + "_" + gender + ".png");
                    assertTrue(file.isFile(), "sprite manquant : " + file.getPath());
                }
            }
        }
    }

    @Test
    void eachRaceHasAPortraitForEachGender() {
        for (Race race : ALL_RACES) {
            for (String gender : List.of("male", "female")) {
                File file = new File("assets/portraits/" + race.getAssetName() + "_" + gender + ".png");
                assertTrue(file.isFile(), "portrait manquant : " + file.getPath());
            }
        }
    }

    @Test
    void assetNamesAreLowercaseWithUnderscores() {
        for (Race race : ALL_RACES) {
            assertTrue(race.getAssetName().matches("[a-z_]+"), race.getAssetName());
        }
    }
}
