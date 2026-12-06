package fr.deadmansarena.model.mobility;
import fr.deadmansarena.model.world.WalkArea;

/**
 * Représente un personnage capable de se déplacer dans un espace 2D.
 */
public class Walker {

    private float x;
    private float y;
    private final float speed; // en unités par seconde
    private Direction facing = Direction.DOWN;
    private boolean moving;

    /**
     * Crée un marcheur à une position donnée avec une vitesse définie.
     *
     * @param x position horizontale initiale
     * @param y position verticale initiale
     * @param speed vitesse de déplacement en unités par seconde
     */
    public Walker(float x, float y, float speed) {
        this.x = x;
        this.y = y;
        this.speed = speed;
    }

    /**
     * Fait avancer le marcheur pendant une image.
     *
     * @param inputX -1 (gauche), 0 ou +1 (droite)
     * @param inputY -1 (bas), 0 ou +1 (haut)
     * @param delta temps écoulé depuis la dernière image, en secondes
     * @param walkArea la zone où le personnage peut marcher
     */
    public void move(int inputX, int inputY, float delta, WalkArea walkArea) {
        if (inputX == 0 && inputY == 0) {
            moving = false;
            return;
        }
        moving = true;
        float length = (float) Math.sqrt(inputX * inputX + inputY * inputY);

        float dx = inputX / length * speed * delta;   // le déplacement sur x pour cette image
        float dy = inputY / length * speed * delta;   // le déplacement sur y pour cette image
        if (walkArea.canStandAt(x + dx, y)) {
            x += dx;
        }
        if (walkArea.canStandAt(x, y + dy)) {
            y += dy;
        }

        if (inputX != 0) {
            facing = inputX > 0 ? Direction.RIGHT : Direction.LEFT;
        } else {
            facing = inputY > 0 ? Direction.UP : Direction.DOWN;
        }
    }

    /**
     * Retourne la position horizontale du marcheur.
     *
     * @return position X
     */
    public float getX() {
        return x;
    }

    /**
     * Retourne la position verticale du marcheur.
     *
     * @return position Y
     */
    public float getY() {
        return y;
    }

    /**
     * Retourne la direction vers laquelle regarde le marcheur.
     *
     * @return direction actuelle
     */
    public Direction getFacing() {
        return facing;
    }

    /**
     * Indique si le marcheur est en mouvement.
     *
     * @return true si le marcheur bouge, false sinon
     */
    public boolean isMoving() {
        return moving;
    }
}