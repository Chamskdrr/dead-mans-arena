package fr.deadmansarena.model.mobility;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import fr.deadmansarena.model.world.WalkArea;


/**
 * Gère la détection des touches du clavier
 * pour contrôler le déplacement du personnage.
 */
public class KeyboardController {

    /**
     * Détecte les touches et transmet les directions au Walker.
     *
     * @param walker personnage à déplacer
     * @param delta temps écoulé depuis la dernière image
     */
    public void update(Walker walker, float delta, WalkArea walkArea) {
        int inputX = axis(
                Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT),
                Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT));
        int inputY = axis(
                Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN),
                Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP));
        walker.move(inputX, inputY, delta, walkArea);
    }

    /**
     * Transforme deux touches opposées en un seul axe.
     *
     * @param negativePressed la touche qui va vers le négatif (gauche ou bas)
     * @param positivePressed la touche qui va vers le positif (droite ou haut)
     * @return -1, 0 ou +1 ; les deux touches ensemble s'annulent
     */
    static int axis(boolean negativePressed, boolean positivePressed) {
        return (positivePressed ? 1 : 0) - (negativePressed ? 1 : 0);
    }
}