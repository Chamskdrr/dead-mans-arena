package fr.deadmansarena.model.world;

import com.badlogic.gdx.math.Rectangle;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Vérifie les collisions d'une salle vue de dessus, avec les vraies zones de la cellule (docs/ASSETS.md). */
class WalkAreaTest {

    private static final Rectangle FLOOR = new Rectangle(91, 73, 875, 479);    // haut du sol : y = 552
    private static final Rectangle BED = new Rectangle(84, 353, 150, 264);
    private static final Rectangle BUCKET = new Rectangle(77, 81, 72, 84);

    private static WalkArea cell() {
        return new WalkArea(FLOOR, List.of(BED, BUCKET));
    }

    @Test
    void theMiddleOfTheFloorIsWalkable() {
        assertTrue(cell().canStandAt(500, 300));
    }

    @Test
    void theStartUnderTheChainsIsWalkable() {
        assertTrue(cell().canStandAt(670, 525));   // le point de départ du joueur dans CellScreen
    }

    @Test
    void theBedAndTheBucketBlock() {
        assertFalse(cell().canStandAt(159, 450));  // au milieu du lit
        assertFalse(cell().canStandAt(113, 110));  // sur le seau
    }

    @Test
    void touchingAnObstacleWithTheEdgeOfTheFeetBlocks() {
        // pieds centrés à 15 px à droite du lit (qui finit en x = 234) : la boîte de 72 px déborde dessus
        assertFalse(cell().canStandAt(249, 400));
        // 30 px plus loin, elle ne le touche plus
        assertTrue(cell().canStandAt(279, 400));
    }

    @Test
    void outsideTheFloorIsAWall() {
        assertFalse(cell().canStandAt(40, 300));    // mur de gauche
        assertFalse(cell().canStandAt(1000, 300));  // porte et couloir, à droite
        assertFalse(cell().canStandAt(500, 60));    // mur du bas
        assertFalse(cell().canStandAt(500, 545));   // les pieds dépasseraient sur le mur du fond (545 + 16 > 552)
    }

    @Test
    void withoutObstaclesOnlyTheWallsBlock() {
        WalkArea empty = new WalkArea(FLOOR, List.of());
        assertTrue(empty.canStandAt(159, 450));     // là où était le lit
        assertFalse(empty.canStandAt(40, 300));
    }

    @Test
    void changingTheOriginalListDoesNotChangeTheArea() {
        List<Rectangle> obstacles = new ArrayList<>();
        WalkArea area = new WalkArea(FLOOR, obstacles);
        obstacles.add(new Rectangle(400, 200, 200, 200));   // ajouté APRÈS la création
        assertTrue(area.canStandAt(500, 300));
    }
}
