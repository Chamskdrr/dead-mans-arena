package fr.deadmansarena.model.world;

import com.badlogic.gdx.math.Rectangle;

import java.util.List;

/**
 * La zone où l'on peut marcher dans une salle vue de dessus (cellule, armurerie) : un sol et des obstacles
 * posés dessus (lit, seau…). Un personnage peut se tenir à un endroit si sa <b>boîte des pieds</b> est
 * entièrement sur le sol et ne touche aucun obstacle. On ne teste que les pieds, pas tout le sprite : sinon
 * la tête, qui dépasse sur le mur du fond en vue 3/4, bloquerait le personnage.
 *
 * <p>Le déplacement s'en sert axe par axe, pour glisser le long des murs au lieu de s'y coller :
 * {@code if (walkArea.canStandAt(x + dx, y)) x += dx;} puis la même chose en y.
 */
public class WalkArea {
    /**
     * Taille de la boîte des pieds : assez large pour que les bras ne passent pas sur les murs et les objets.
     */
    public static final float FEET_W = 72, FEET_H = 16;

    /** Le sol où l'on peut marcher (repère libGDX : x, y depuis le bas, largeur, hauteur). En dehors, ce sont les murs. */
    private final Rectangle floor;
    /** Les obstacles posés sur le sol ; la liste ne peut plus être modifiée. */
    private final List<Rectangle> obstacles;

    /**
     * Crée la zone de marche d'une salle.
     *
     * @param floor     le sol où l'on peut marcher
     * @param obstacles les obstacles posés sur le sol (la liste est copiée : la modifier ensuite ne change rien)
     */
    public WalkArea(Rectangle floor, List<Rectangle> obstacles) {
        this.floor = floor;
        this.obstacles = List.copyOf(obstacles);
    }

    /**
     * Indique si un personnage peut se tenir à cet endroit.
     *
     * @param feetX le milieu de ses pieds, en pixels depuis la gauche
     * @param feetY le bas de ses pieds, en pixels depuis le bas
     * @return {@code true} si ses pieds sont entièrement sur le sol et ne touchent aucun obstacle
     */
    public boolean canStandAt(float feetX, float feetY) {
        // 1. La boîte des pieds, centrée sur feetX (les pieds sont au milieu du personnage)
        Rectangle feet = new Rectangle(feetX - FEET_W / 2, feetY, FEET_W, FEET_H);
        // 2. Hors du sol : c'est un mur
        if (!floor.contains(feet)) {
            return false;
        }
        // 3. Sur un obstacle (lit, seau…)
        for (Rectangle obstacle : obstacles) {
            if (obstacle.overlaps(feet)) {
                return false;
            }
        }
        // 4. Sur le sol et sur aucun obstacle : on peut s'y tenir
        return true;
    }
}
