package fr.deadmansarena.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.ScreenUtils;
import fr.deadmansarena.DeadMansArena;

/**
 * Le menu principal : 5 boutons, qu'on choisit avec Z/S (ou les flèches) et qu'on valide avec Entrée.
 */
public class MainMenuScreen extends ScreenAdapter {
    private final DeadMansArena game;
    private final Texture background = new Texture("ui/main_menu_background.png");
    private final Music music = Gdx.audio.newMusic(Gdx.files.internal("music/menu_theme.mp3"));
    /**
     * Une image par bouton surligné : 0 Nouvelle partie, 1 Continuer, 2 Options, 3 Crédits, 4 Quitter.
     */
    private final Texture[] buttons = new Texture[5];
    /**
     * Le numéro du bouton choisi.
     */
    private int selected = 0;


    /**
     * Charge les images des boutons.
     *
     * @param game le jeu, pour utiliser son pinceau
     */
    public MainMenuScreen(DeadMansArena game) {
        this.game = game;
        for (int i = 0; i < buttons.length; i++) {
            buttons[i] = new Texture("ui/button_selected_" + i + ".png");
        }
    }

    /**
     * Appelé à chaque image (60 fois par seconde) : lit le clavier, puis dessine le menu.
     *
     * @param delta le temps écoulé depuis l'image d'avant, en secondes
     */
    @Override
    public void render(float delta) {
        // 1. Monter ou descendre dans le menu (W = la touche Z sur un clavier AZERTY)
        if (Gdx.input.isKeyJustPressed(Input.Keys.W) || Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            selected--;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.S) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            selected++;
        }

        // 2. Faire le tour : après le dernier bouton on revient au premier, et inversement
        if (selected > buttons.length - 1) {
            selected = 0;
        } else if (selected < 0) {
            selected = buttons.length - 1;
        }
        // 3. Entrée : lancer l'action du bouton choisi
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            switch (selected) {
                case 0:
                    game.setScreen(new PrologueScreen(game));
                    break;
                case 1:
                    System.out.println("coooontinuer paaaaarty");
                    break;
                case 2:
                    System.out.println("les options");
                    break;
                case 3:
                    System.out.println("les creds");
                    break;
                case 4:
                    Gdx.app.exit();
                    break;
            }
        }
        // 4. Dessiner : le fond, puis le bouton surligné par-dessus
        ScreenUtils.clear(0, 0, 0, 1);
        game.batch.begin();
        game.batch.draw(background, 0, 0, 1280, 720);
        Texture button = buttons[selected];
        float width = 408;
        float height = width * button.getHeight() / button.getWidth(); // garde les proportions de l'image
        float y = 398 - selected * 64.5f - height / 2;                  // centre du bouton, 64.5 px plus bas par bouton
        game.batch.draw(button, 370 - width / 2, y, width, height);
        game.batch.end();
    }

    /**
     * Appelé quand le menu s'affiche : lance la musique en boucle.
     */
    @Override
    public void show() {
        music.setLooping(true);
        music.setVolume(0.25f);
        music.play();
    }

    /**
     * Appelé quand on quitte le menu : coupe la musique.
     */
    @Override
    public void hide() {
        music.stop();
    }

    /**
     * Libère les images et la musique de la mémoire.
     */
    @Override
    public void dispose() {
        background.dispose();
        music.dispose();
        for (Texture button : buttons) {
            button.dispose();
        }
    }
}
