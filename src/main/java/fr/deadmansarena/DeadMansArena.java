package fr.deadmansarena;


import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import fr.deadmansarena.screen.StartupScreen;

/**
 * Le jeu lui-même : il garde l'écran affiché et le pinceau ({@link SpriteBatch}) partagé par tous les écrans.
 */
public class DeadMansArena extends Game {
    /** Le pinceau qui dessine les images ; un seul pour tout le jeu. */
    public SpriteBatch batch;

    /** Appelé une fois au lancement : crée le pinceau et affiche l'écran de démarrage. */
    @Override
    public void create() {
        batch = new SpriteBatch();
        setScreen(new StartupScreen(this));
    }

    /** Appelé à la fermeture : libère l'écran et le pinceau. */
    @Override
    public void dispose() {
        getScreen().dispose();
        batch.dispose();
    }
}
