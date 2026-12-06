package fr.deadmansarena.cutscene;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Vérifie les cinématiques plan par plan : plan affiché, caméra, fondus au noir, textes et validation. */
class ShotSequenceTest {

    private static final float EPS = 1e-4f;

    /** Deux plans de 4 s et 2 s : un zoom de 1 à 2, puis un plan fixe. */
    private static ShotSequence twoShots() {
        return new ShotSequence(List.of(
                new Shot("a.png", 4, Framing.FULL, new Framing(2f, 0.5f, 0.5f), 0, "Premier", null, null),
                new Shot("b.png", 2, Framing.FULL, Framing.FULL, 0, null, null, null)));
    }

    @Test
    void refusesAnEmptySequenceOrABadShot() {
        assertThrows(IllegalArgumentException.class, () -> new ShotSequence(null));
        assertThrows(IllegalArgumentException.class, () -> new ShotSequence(List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Shot("a.png", 0, Framing.FULL, Framing.FULL, 0, null, null, null));
        assertThrows(IllegalArgumentException.class, () -> new Shot("a.png", 1, null, Framing.FULL, 0, null, null, null));
    }

    @Test
    void durationIsTheSumOfTheShots() {
        assertEquals(6f, twoShots().duration(), EPS);
    }

    @Test
    void findsTheShotShownAtEachMoment() {
        ShotSequence s = twoShots();
        assertEquals(0, s.indexAt(-1f));
        assertEquals(0, s.indexAt(3.9f));
        assertEquals(1, s.indexAt(4f));     // pile au changement : le plan suivant
        assertEquals(1, s.indexAt(99f));    // après la fin : le dernier
        assertEquals(1.5f, s.localTime(5.5f), EPS);
    }

    @Test
    void theCameraMovesAtConstantSpeedDuringAShot() {
        ShotSequence s = twoShots();
        assertEquals(1f, s.framingAt(0f).zoom(), EPS);
        assertEquals(1.5f, s.framingAt(2f).zoom(), EPS);   // à mi-plan, à mi-zoom
        assertEquals(1f, s.framingAt(5f).zoom(), EPS);     // le plan suivant repart de son propre cadrage
    }

    @Test
    void eachShotFadesInFromBlackAndOutToBlack() {
        ShotSequence s = twoShots();
        assertEquals(1f, s.blackAt(0f), EPS);                           // noir au tout début
        assertEquals(0.5f, s.blackAt(ShotSequence.FADE / 2), EPS);      // à mi-fondu
        assertEquals(0f, s.blackAt(2f), EPS);                           // image pleine au milieu du plan
        assertEquals(0.5f, s.blackAt(4f - ShotSequence.FADE / 2), EPS); // repart vers le noir avant la fin
    }

    @Test
    void aBlackShotIsAlwaysBlack() {
        ShotSequence s = new ShotSequence(List.of(Shot.black(3, "…", null)));
        assertEquals(1f, s.blackAt(1.5f), EPS);
        assertEquals("…", s.textAt(1.5f));
    }

    @Test
    void givesTheTextOfTheShownShot() {
        ShotSequence s = twoShots();
        assertEquals("Premier", s.textAt(1f));
        assertNull(s.textAt(5f));
    }

    @Test
    void isFinishedOnlyAtTheEnd() {
        ShotSequence s = twoShots();
        assertFalse(s.isFinished(5.9f));
        assertTrue(s.isFinished(6f));
    }

    @Test
    void framingLerpMixesEachValue() {
        Framing f = new Framing(1f, 0.2f, 0.4f).lerp(new Framing(2f, 0.6f, 0.8f), 0.25f);
        assertEquals(1.25f, f.zoom(), EPS);
        assertEquals(0.3f, f.centerX(), EPS);
        assertEquals(0.5f, f.centerY(), EPS);
    }

    @Test
    void theCaptureFollowsTheScript() {
        ShotSequence capture = CutsceneScripts.capture();
        assertEquals(6, capture.shots().size());
        assertEquals(32f, capture.duration(), EPS);                      // durée de SCRIPTS.md
        assertEquals("cutscenes/c2_p2.png", capture.shots().get(1).image()); // le combat à 2 contre 1
        assertNull(capture.shots().get(5).image());                      // le dernier plan est noir
        assertNull(capture.shots().get(4).overlay());                    // le chariot n'a plus d'animation
        assertEquals("Direction : l'arène.", capture.textAt(25f));       // le chariot va de 22 s à 28 s
        assertEquals("…", capture.textAt(29f));                          // puis le noir final
    }

    @Test
    void theArenaEntranceAndTheIntroEndFollowTheScript() {
        ShotSequence entrance = CutsceneScripts.arenaEntrance();
        assertEquals(5, entrance.shots().size());
        assertEquals("Combats.", entrance.textAt(entrance.duration() - 1));
        ShotSequence end = CutsceneScripts.introEnd();
        assertEquals(6, end.shots().size());
        assertEquals("À suivre.", end.textAt(end.duration() - 1));
        // chaque plan a une image : ces deux cinématiques n'ont pas de plan noir
        assertTrue(end.shots().stream().allMatch(shot -> shot.image() != null));
    }
}
