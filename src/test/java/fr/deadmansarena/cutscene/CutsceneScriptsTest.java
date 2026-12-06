package fr.deadmansarena.cutscene;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CutsceneScriptsTest {

    /** Chaque image et chaque son cités doivent exister, sinon le jeu plante en ouvrant la cinématique. */
    private static void assertFilesExist(ShotSequence sequence) {
        for (Shot shot : sequence.shots()) {
            for (String file : new String[]{shot.image(), shot.sound()}) {
                if (file != null) {
                    assertTrue(Files.exists(Path.of("assets", file)), "fichier manquant : " + file);
                }
            }
        }
    }

    @Test
    void defeatHasSevenShotsEndingOnToBeContinued() {
        List<Shot> shots = CutsceneScripts.defeat().shots();
        assertEquals(7, shots.size());
        assertNull(shots.get(3).image(), "le plan 4 est un écran noir");
        assertNull(shots.get(5).image(), "un noir sépare les yeux du corbeau");
        assertEquals("À suivre.", shots.get(6).text());
    }

    @Test
    void allCutsceneFilesExist() {
        assertFilesExist(CutsceneScripts.capture());
        assertFilesExist(CutsceneScripts.arenaEntrance());
        assertFilesExist(CutsceneScripts.introEnd());
        assertFilesExist(CutsceneScripts.defeat());
        assertTrue(Files.exists(Path.of("assets", CutsceneScripts.DEFEAT_MUSIC)));
        assertTrue(Files.exists(Path.of("assets", CutsceneScripts.INTRO_END_MUSIC)));
    }
}
