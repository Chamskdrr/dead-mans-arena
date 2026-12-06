package fr.deadmansarena.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ScreenUtils;

/**
 * L'obscurité d'une scène et le halo d'une torche, réutilisable dans tous les écrans.
 *
 * <p><b>Principe (carte de lumière) :</b> on dessine d'abord, dans une image cachée de la taille de
 * l'écran, un fond presque noir et un halo orange. Puis on pose cette image sur la scène déjà dessinée
 * en <i>multiplication</i> : là où la carte est noire, la scène disparaît ; là où elle est orange,
 * la scène reste visible et prend la teinte de la flamme.
 *
 * <p><b>Utilisation, à chaque image :</b>
 * <ol>
 *     <li>{@link #prepare} avant de dessiner la scène (en dehors de {@code begin / end}) ;</li>
 *     <li>dessiner la scène ;</li>
 *     <li>{@link #applyTo} juste après la scène, avant le texte (qui doit rester lisible).</li>
 * </ol>
 * Les modes de mélange (<i>blending</i>) sont des réglages OpenGL : comment la carte graphique combine
 * la couleur qu'on dessine avec celle déjà présente. On remet toujours le mode normal après usage, car
 * le pinceau est partagé par tout le jeu.
 */
public class LightMap implements Disposable {
    /** Le halo : un disque blanc qui s'efface vers les bords, teinté en orange au moment du dessin. */
    private final Texture light = new Texture("cutscenes/light.png");
    /** L'image cachée, de la taille de l'écran, où l'on dessine la lumière avant de la poser sur la scène. */
    private final FrameBuffer buffer = new FrameBuffer(Pixmap.Format.RGBA8888, 1280, 720, false);

    /** Charge le halo et crée l'image cachée (à libérer avec {@link #dispose()}). */
    public LightMap() {
    }

    /**
     * Dessine la carte de lumière de cette image : la pièce presque noire et le halo de la torche.
     * À appeler avant de dessiner la scène, en dehors de {@code batch.begin()} / {@code end()}.
     *
     * @param batch  le pinceau du jeu
     * @param x      le centre de la torche à l'écran, en pixels depuis la gauche
     * @param y      le centre de la torche à l'écran, en pixels depuis le bas
     * @param radius le rayon du halo, en pixels
     */
    public void prepare(SpriteBatch batch, float x, float y, float radius) {
        // 1. À partir d'ici, tout ce qu'on dessine va dans l'image cachée, pas à l'écran
        buffer.begin();
        // 2. Fond presque noir (pas tout à fait noir) : on devine encore faiblement les murs dans l'ombre
        ScreenUtils.clear(0.03f, 0.02f, 0.015f, 1);

        batch.begin();
        // 3. Mode ADDITIF : la couleur du halo s'ajoute au fond, elle l'éclaircit
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        // 4. Le halo blanc devient orange chaud (un peu de bleu garde les couleurs naturelles des fresques)
        batch.setColor(1f, 0.72f, 0.45f, 1f);
        // 5. draw() place l'image par son coin bas gauche : on recule d'un rayon pour centrer le halo sur la torche
        batch.draw(light, x - radius, y - radius, radius * 2, radius * 2);
        // 6. On remet le pinceau comme on l'a trouvé : couleur blanche et mode de mélange normal
        batch.setColor(Color.WHITE);
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        // 7. C'est nous qui avons ouvert le dessin, c'est nous qui le fermons
        batch.end();

        // 8. Retour au dessin à l'écran
        buffer.end();
    }

    /**
     * Pose la carte de lumière sur la scène déjà dessinée : ce qui est hors du halo devient noir.
     * À appeler entre {@code batch.begin()} et {@code end()}, après la scène et avant le texte.
     * Ne fait ni {@code begin} ni {@code end} : c'est l'écran appelant qui a ouvert le dessin.
     *
     * @param batch le pinceau du jeu, déjà ouvert par {@code begin()}
     */
    public void applyTo(SpriteBatch batch) {
        // 1. Mode MULTIPLICATION : nouvelle couleur × couleur déjà à l'écran (noir = caché, orange = éclairé)
        batch.setBlendFunction(GL20.GL_DST_COLOR, GL20.GL_ZERO);
        // 2. La carte sur tout l'écran ; 0, 0, 1, 1 la retourne, car un FrameBuffer est stocké la tête en bas
        batch.draw(buffer.getColorBufferTexture(), 0, 0, 1280, 720, 0, 0, 1, 1);
        // 3. Retour au mode normal, sinon le texte et les écrans suivants seraient eux aussi multipliés
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
    }

    /** Libère le halo et l'image cachée de la mémoire de la carte graphique. */
    @Override
    public void dispose() {
        light.dispose();
        buffer.dispose();
    }
}
