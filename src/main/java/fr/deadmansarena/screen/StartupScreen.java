package fr.deadmansarena.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.ScreenUtils;
import fr.deadmansarena.DeadMansArena;

/**
 * L'écran de démarrage, le premier affiché au lancement du jeu : une image et un air de piano en boucle.
 * N'importe quelle touche mène au menu principal.
 *
 * <p>Le titre, « Jouer » et « Appuyez sur un bouton pour commencer » font partie de l'image : cet écran
 * n'a donc aucun texte à écrire.
 */
public class StartupScreen extends ScreenAdapter {
    /**
     * Le jeu, pour son pinceau et pour changer d'écran.
     */
    private final DeadMansArena game;

    /**
     * L'image de l'écran, avec tous ses textes.
     */
    private final Texture background = new Texture("ui/startup_background.png");
    /**
     * La musique du menu principal. {@link Music} lit le fichier au fur et à mesure : c'est fait pour les sons longs.
     */
    private final Music music = Gdx.audio.newMusic(Gdx.files.internal("music/menu_theme.mp3"));

    /**
     * Prépare l'écran de démarrage. L'image et la musique sont chargées avec les champs.
     *
     * @param game le jeu, pour son pinceau et pour changer d'écran
     */
    public StartupScreen(DeadMansArena game) {
        this.game = game;
    }

    /**
     * Appelé quand l'écran s'affiche : lance la musique en boucle.
     */
    @Override
    public void show() {
        // En boucle : le joueur peut rester sur cet écran plus longtemps que le morceau (1 min 33)
        music.setLooping(true);
        music.setVolume(0.2f);
        music.play();
    }

    /**
     * Appelé à chaque image : passe au menu si une touche est pressée, sinon dessine l'écran.
     *
     * @param delta le temps écoulé depuis l'image d'avant, en secondes
     */
    @Override
    public void render(float delta) {
        // ANY_KEY : vrai pour n'importe quelle touche. « JustPressed » : seulement à l'image où elle est enfoncée
        if (Gdx.input.isKeyJustPressed(Input.Keys.ANY_KEY)) {
            // setScreen appelle hide(), qui coupe la musique ; dispose() libère ensuite l'image et le son
            game.setScreen(new MainMenuScreen(game));
            dispose();
            // return : l'image vient d'être libérée, il ne faut plus la dessiner
            return;
        }

        // Effacer l'image précédente, puis dessiner le fond sur tout l'écran
        ScreenUtils.clear(0, 0, 0, 1);
        game.batch.begin();
        // L'image fait 1672 × 941 : draw la met à la taille de l'écran, 1280 × 720, avec les mêmes proportions
        game.batch.draw(background, 0, 0, 1280, 720);
        game.batch.end();
    }

    /**
     * Appelé quand on quitte l'écran : coupe la musique.
     */
    @Override
    public void hide() {
        music.stop();
    }

    /**
     * Libère l'image et la musique de la mémoire : libGDX ne le fait pas tout seul.
     */
    @Override
    public void dispose() {
        background.dispose();
        music.dispose();
    }
}
