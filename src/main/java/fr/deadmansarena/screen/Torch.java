package fr.deadmansarena.screen;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Disposable;

/**
 * La torche tenue par le vieil homme dans la cinématique du prologue, en vue subjective :
 * où est sa flamme à l'écran, quelle taille a son halo, et le dessin de la main qui la tient.
 *
 * <p>Elle regroupe tout ce qui concerne la torche pour que {@link PrologueScreen} ne fasse
 * qu'orchestrer la scène. {@link LightMap} lit sa position avec les getters pour placer le halo.
 *
 * <p><b>Utilisation, à chaque image :</b> {@link #update} avec la hauteur de la timeline,
 * puis les getters pour la lumière, puis {@link #draw} après la lumière (la main n'est jamais dans l'ombre).
 */
public class Torch implements Disposable {
    /**
     * Échelle de la main à l'écran (l'image fait 1047 × 1503).
     */
    private static final float HAND_SCALE = 0.36f;
    /**
     * Centre de la flamme dans l'image de la main, en pixels depuis la gauche et depuis le BAS.
     */
    private static final float FLAME_X = 165, FLAME_Y = 1313;

    /**
     * L'image de la main du vieil homme et de sa torche, flamme comprise.
     */
    private final Texture hand = new Texture("cutscenes/c1_main_torche.png");
    /**
     * Le centre de la flamme à l'écran, en pixels depuis la gauche. Recalculé à chaque image.
     */
    private float x;
    /**
     * Le centre de la flamme à l'écran, en pixels depuis le bas. Recalculé à chaque image.
     */
    private float y;
    /**
     * Le rayon du halo, en pixels. Recalculé à chaque image.
     */
    private float radius;
    /**
     * Une petite variation aléatoire de la flamme, qui évolue en douceur d'une image à l'autre.
     * Contrairement à x, y et radius, elle n'est pas recalculée de zéro : elle garde sa valeur
     * d'une image à l'autre, c'est ce qui rend la variation fluide.
     */
    private float flickerNoise = 0;

    /**
     * Charge l'image de la main (à libérer avec {@link #dispose()}).
     */
    public Torch() {
    }

    /**
     * Calcule où est la torche à cette image. La hauteur sert de curseur entre la position
     * baissée et la position levée : valeur = baissée + (levée − baissée) × raise.
     *
     * <p>Le rayon du halo vacille aussi en permanence, comme une vraie flamme.
     *
     * @param raise 0 torche baissée (pendant la marche), 1 levée (devant une fresque), entre les deux pendant le geste
     * @param time  le temps écoulé depuis le début de la cinématique, en secondes (fait vaciller la flamme)
     */
    public void update(float raise, float time) {
        // Pas de « float » devant : on remplit les CHAMPS (lus ensuite par les getters),
        // on ne crée pas de variables locales qui disparaîtraient à la fin de la méthode
        x = 980 + 70 * raise;          // de 980 à 1050 : un peu vers la droite
        y = 320 + 150 * raise;         // de 320 à 470 : la main monte

        // Le vacillement : un nombre autour de 1 (environ 0,9 à 1,1) qui multiplie le rayon du halo.
        // 1. Le bruit : on lui ajoute un petit sursaut au hasard, puis on le ramène vers 0 (× 0,88).
        //    Sans ce « × 0,88 », les sursauts s'additionneraient et le bruit dériverait sans fin
        //    (halo énorme ou éteint) ; avec, il tremble autour de 0 comme une flamme qui sursaute puis se calme
        flickerNoise += MathUtils.random(-0.045f, 0.045f);
        flickerNoise *= 0.88f;
        // 2. Deux sinus de vitesses différentes (13 et 31) : leur mélange respire de façon irrégulière ;
        //    un seul sinus ferait une pulsation trop régulière, mécanique
        float flicker = 1 + 0.04f * MathUtils.sin(time * 13) + 0.025f * MathUtils.sin(time * 31 + 1) + flickerNoise;
        // 3. De 560 à 980 selon la hauteur, le tout × flicker. Parenthèses obligatoires : la multiplication
        //    passe avant l'addition, et sans elles le halo ne vacillerait pas pendant la marche (raise = 0)
        radius = (560 + 420 * raise) * flicker;
    }

    /**
     * Le centre de la flamme, à l'horizontale.
     *
     * @return x à l'écran, en pixels depuis la gauche
     */
    public float getX() {
        return x;
    }

    /**
     * Le centre de la flamme, à la verticale.
     *
     * @return y à l'écran, en pixels depuis le bas
     */
    public float getY() {
        return y;
    }

    /**
     * La taille du halo de la torche.
     *
     * @return le rayon du halo, en pixels
     */
    public float getRadius() {
        return radius;
    }

    /**
     * Dessine la main et sa torche, la flamme peinte pile sur (x, y), au centre du halo.
     * À appeler entre {@code batch.begin()} et {@code end()}, après la lumière.
     *
     * @param batch le pinceau du jeu, déjà ouvert par {@code begin()}
     */
    public void draw(SpriteBatch batch) {
        // 1. Taille de la main à l'écran : l'image réduite à HAND_SCALE
        float w = hand.getWidth() * HAND_SCALE;
        float h = hand.getHeight() * HAND_SCALE;
        // 2. draw() place l'image par son coin bas gauche : on recule de la position de la flamme
        //    DANS l'image (mise à l'échelle), pour que ce soit la flamme qui tombe sur (x, y)
        float drawX = x - FLAME_X * HAND_SCALE;
        float drawY = y - FLAME_Y * HAND_SCALE;
        batch.draw(hand, drawX, drawY, w, h);
    }

    /**
     * Libère l'image de la main de la mémoire de la carte graphique.
     */
    @Override
    public void dispose() {
        hand.dispose();
    }
}
