package fr.deadmansarena.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;

/**
 * Le menu pause, ouvert et fermé avec Échap : Reprendre, Sauvegarder (pas encore disponible),
 * Menu principal et Quitter. On choisit avec Z/S ou les flèches, on valide avec Entrée.
 *
 * <p>Le menu ne connaît pas le jeu : {@link #update()} dit seulement ce que le joueur a validé, et c'est
 * l'écran qui agit (changer d'écran, quitter). Le même menu peut ainsi servir dans plusieurs écrans.
 *
 * <p><b>Utilisation, à chaque image :</b> {@link #update()} au début de {@code render}, puis
 * {@link #draw} après la scène si {@link #isOpen()} est vrai.
 */
public class PauseMenu implements Disposable {

    /** Ce que le joueur a validé à cette image. */
    public enum Choice {
        /** Rien de validé. */
        NONE,
        /** Reprendre la partie : le menu vient de se fermer. */
        RESUME,
        /** Revenir au menu principal. */
        MAIN_MENU,
        /** Quitter le jeu. */
        QUIT
    }

    /** Les options, de haut en bas. */
    private static final String[] OPTIONS = {"Reprendre", "Sauvegarder", "Menu principal", "Quitter"};
    /** Le numéro de « Sauvegarder » : affiché en gris, Entrée n'y fait rien. */
    private static final int SAVE = 1;
    /** Position et taille du panneau à l'écran, en pixels (y depuis le bas). */
    private static final float PANEL_X = 403, PANEL_Y = 60, PANEL_W = 474, PANEL_H = 600;
    /** Position et taille des boutons : bas du premier bouton, puis écart entre le bas de deux boutons. */
    private static final float BUTTON_X = 450, BUTTON_W = 380, BUTTON_H = 73, FIRST_BUTTON_Y = 450, BUTTON_GAP = 90;

    /** Le panneau de fer et de cuir derrière les boutons. */
    private final Texture panel = new Texture("ui/pause_panel.png");
    /** Un bouton au repos (sans texte : le jeu écrit l'option dessus). */
    private final Texture button = new Texture("ui/pause_button.png");
    /** Le bouton choisi, avec sa lueur de braise. */
    private final Texture buttonSelected = new Texture("ui/pause_button_selected.png");
    /** La police du titre et des options. */
    private final BitmapFont font = new BitmapFont();
    /** Un pixel blanc, étiré et teinté pour dessiner le voile sombre. */
    private final Texture pixel;
    /** Vrai quand le menu est affiché. */
    private boolean open = false;
    /** Le numéro de l'option choisie dans {@link #OPTIONS}. */
    private int selected = 0;

    /** Charge les images et prépare le pixel du voile (à libérer avec {@link #dispose()}). */
    public PauseMenu() {
        font.getData().setScale(2);   // la police par défaut est minuscule

        // Un SpriteBatch ne sait dessiner que des images : pour un rectangle de couleur, on fabrique une image
        // d'un seul pixel blanc, qu'on étirera et teintera (blanc × couleur = cette couleur).
        // Pixmap = image en mémoire ; Texture = sa copie dans la carte graphique
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        pixel = new Texture(pm);
        pm.dispose();                 // copié dans la Texture : le Pixmap ne sert plus
    }

    /**
     * Indique si le menu est affiché.
     *
     * @return {@code true} si le menu est ouvert
     */
    public boolean isOpen() {
        return open;
    }

    /**
     * Lit le clavier : Échap ouvre ou ferme le menu ; quand il est ouvert, Z/S ou les flèches changent
     * l'option et Entrée la valide. À appeler à chaque image, avant de dessiner.
     *
     * @return le choix validé à cette image, ou {@link Choice#NONE}
     */
    public Choice update() {
        // 1. Échap : ouvrir ou fermer (!open inverse la valeur), en revenant sur « Reprendre »
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            open = !open;
            selected = 0;
            return Choice.NONE;
        }
        // 2. Menu fermé : ses touches ne doivent rien faire
        if (!open) {
            return Choice.NONE;
        }

        // 3. Monter ou descendre (W = la touche Z sur un clavier AZERTY).
        //    Les options sont listées de haut en bas : monter, c'est aller vers un numéro plus petit
        if (Gdx.input.isKeyJustPressed(Input.Keys.W) || Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            selected--;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.S) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            selected++;
        }
        // 4. Faire le tour : après la dernière option on revient à la première, et inversement
        if (selected > OPTIONS.length - 1) {
            selected = 0;
        } else if (selected < 0) {
            selected = OPTIONS.length - 1;
        }

        // 5. Entrée : dire à l'écran ce qui a été choisi (chaque return sort de la méthode, pas besoin de break)
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            switch (selected) {
                case 0:
                    open = false;
                    return Choice.RESUME;
                case SAVE:
                    return Choice.NONE;   // pas encore disponible
                case 2:
                    return Choice.MAIN_MENU;
                case 3:
                    return Choice.QUIT;
            }

        }
        return Choice.NONE;
    }

    /**
     * Dessine le menu par-dessus la scène : le voile sombre, le panneau, le titre et les boutons.
     * À appeler entre {@code batch.begin()} et {@code end()}, après la scène.
     *
     * @param batch le pinceau du jeu, déjà ouvert par {@code begin()}
     */
    public void draw(SpriteBatch batch) {
        // 1. Le voile : le pixel étiré sur tout l'écran, noir à 60 % (la scène reste visible, assombrie)
        batch.setColor(0, 0, 0, 0.6f);
        batch.draw(pixel, 0, 0, 1280, 720);
        batch.setColor(Color.WHITE);      // sinon le panneau et les boutons seraient teintés aussi

        // 2. Le panneau, puis le titre centré dans sa largeur, sous le cadre de fer
        batch.draw(panel, PANEL_X, PANEL_Y, PANEL_W, PANEL_H);
        font.draw(batch, "Pause", PANEL_X, 590, PANEL_W, Align.center, false);

        // 3. Les boutons, de haut en bas : y monte vers le haut, donc on retire un écart à chaque bouton
        for (int i = 0; i < OPTIONS.length; i++) {
            float y = FIRST_BUTTON_Y - i * BUTTON_GAP;
            // Opérateur ternaire : « condition ? valeur si vrai : valeur si faux »
            Texture texture = (i == selected) ? buttonSelected : button;
            batch.draw(texture, BUTTON_X, y, BUTTON_W, BUTTON_H);
            font.setColor(i == SAVE ? Color.GRAY : Color.WHITE);
            // font.draw place le texte par le HAUT de ses lettres : y + 47 le centre dans le bouton
            font.draw(batch, OPTIONS[i], BUTTON_X, y + 47, BUTTON_W, Align.center, false);
        }
        font.setColor(Color.WHITE);       // couleur normale pour le prochain dessin
    }

    /** Libère les images et la police de la mémoire graphique. */
    @Override
    public void dispose() {
        pixel.dispose();
        panel.dispose();
        button.dispose();
        buttonSelected.dispose();
        font.dispose();

    }

}
