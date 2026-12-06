package fr.deadmansarena.model.mobility;

/**
 * Les quatre directions dans lesquelles un personnage peut se déplacer dx va vers la droite et dy va vers le haut
 */
public enum Direction {
    UP(0, 1),
    DOWN(0, -1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    private final int dx;
    private final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    /** @return le décalage horizontal : -1 vers la gauche, 0, +1 vers la droite */
    public int getDx() {
        return dx;
    }

    /** @return le décalage vertical : -1 vers le bas, 0, +1 vers le haut */
    public int getDy() {
        return dy;
    }
}