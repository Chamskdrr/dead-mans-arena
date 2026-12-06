package fr.deadmansarena.cutscene;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Vérifie la timeline des cinématiques : validation, durée et interpolation adoucie (smoothstep). */
class TimelineTest {

    private static final float EPS = 1e-4f;

    /** Marche de 0 à 1000 entre 0 s et 4 s, puis lève la torche entre 4 s et 5 s. */
    private static Timeline walkThenRaise() {
        return new Timeline(List.of(
                new Keyframe(0f, 0f, 0f),
                new Keyframe(4f, 1000f, 0f),
                new Keyframe(5f, 1000f, 1f)), List.of());
    }

    @Test
    void refusesNullOrEmptyList() {
        assertThrows(IllegalArgumentException.class, () -> new Timeline(null, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Timeline(List.of(), List.of()));
    }

    @Test
    void refusesTimesThatDoNotStrictlyIncrease() {
        assertThrows(IllegalArgumentException.class, () -> new Timeline(List.of(
                new Keyframe(2f, 0f, 0f), new Keyframe(1f, 0f, 0f)), List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Timeline(List.of(
                new Keyframe(1f, 0f, 0f), new Keyframe(1f, 5f, 0f)), List.of()));
    }

    @Test
    void durationIsTheLastKeyframeTime() {
        assertEquals(5f, walkThenRaise().duration(), EPS);
        assertEquals(3f, new Timeline(List.of(new Keyframe(3f, 0f, 0f)), List.of()).duration(), EPS);
    }

    @Test
    void beforeTheStartGivesTheFirstKeyframe() {
        Keyframe k = walkThenRaise().sample(-1f);
        assertEquals(0f, k.cameraX(), EPS);
        assertEquals(0f, k.torchRaise(), EPS);
    }

    @Test
    void afterTheEndGivesTheLastKeyframe() {
        Keyframe k = walkThenRaise().sample(99f);
        assertEquals(1000f, k.cameraX(), EPS);
        assertEquals(1f, k.torchRaise(), EPS);
    }

    @Test
    void onAKeyframeGivesExactlyItsValues() {
        Keyframe k = walkThenRaise().sample(4f);
        assertEquals(1000f, k.cameraX(), EPS);
        assertEquals(0f, k.torchRaise(), EPS);
    }

    @Test
    void halfwayIsHalfway() {
        // smoothstep(0.5) = 0.5 : au milieu du temps, au milieu du chemin
        Keyframe k = walkThenRaise().sample(2f);
        assertEquals(2f, k.time(), EPS);
        assertEquals(500f, k.cameraX(), EPS);
    }

    @Test
    void movementIsSmoothedNotLinear() {
        // à un quart du temps : smoothstep(0.25) = 0.15625, donc 156.25 et non 250 (départ en douceur)
        assertEquals(156.25f, walkThenRaise().sample(1f).cameraX(), EPS);
        // à trois quarts : 0.84375, donc 843.75 (arrivée en douceur)
        assertEquals(843.75f, walkThenRaise().sample(3f).cameraX(), EPS);
    }

    @Test
    void usesTheRightSegmentAndInterpolatesTheTorch() {
        // 4.5 s est dans le 2e segment : la caméra est arrêtée, la torche est à mi-hauteur
        Keyframe k = walkThenRaise().sample(4.5f);
        assertEquals(1000f, k.cameraX(), EPS);
        assertEquals(0.5f, k.torchRaise(), EPS);
    }

    @Test
    void changingTheOriginalListDoesNotChangeTheTimeline() {
        List<Keyframe> frames = new ArrayList<>(List.of(new Keyframe(0f, 0f, 0f), new Keyframe(2f, 100f, 0f)));
        Timeline timeline = new Timeline(frames, List.of());
        frames.add(new Keyframe(10f, 9999f, 0f));
        assertEquals(2f, timeline.duration(), EPS);
    }

    /** Deux phrases : la première de 1 s à 3 s, la seconde de 4 s à 5 s. */
    private static Timeline withSubtitles() {
        return new Timeline(List.of(new Keyframe(0f, 0f, 0f), new Keyframe(6f, 0f, 0f)), List.of(
                new Subtitle(1f, 3f, "Autrefois, les dragons régnaient."),
                new Subtitle(4f, 5f, "Nul ne sait pourquoi.")));
    }

    @Test
    void textAtGivesThePhraseShownAtThatMoment() {
        assertEquals("Autrefois, les dragons régnaient.", withSubtitles().textAt(2f));
        assertEquals("Nul ne sait pourquoi.", withSubtitles().textAt(4.5f));
    }

    @Test
    void textAtIncludesStartAndEnd() {
        assertEquals("Autrefois, les dragons régnaient.", withSubtitles().textAt(1f));
        assertEquals("Autrefois, les dragons régnaient.", withSubtitles().textAt(3f));
    }

    @Test
    void textAtGivesNullWhenNothingIsShown() {
        assertNull(withSubtitles().textAt(0.5f));   // avant la première phrase
        assertNull(withSubtitles().textAt(3.5f));   // entre deux phrases
        assertNull(withSubtitles().textAt(5.5f));   // après la dernière
        assertNull(walkThenRaise().textAt(2f));     // timeline sans sous-titres
    }
}