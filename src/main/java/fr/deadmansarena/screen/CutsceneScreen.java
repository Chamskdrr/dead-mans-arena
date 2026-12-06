package fr.deadmansarena.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.Timer;
import fr.deadmansarena.DeadMansArena;
import fr.deadmansarena.cutscene.Framing;
import fr.deadmansarena.cutscene.Overlay;
import fr.deadmansarena.cutscene.Shot;
import fr.deadmansarena.cutscene.ShotSequence;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Joue une cinématique « plan par plan » ({@link ShotSequence}) : chaque image avec son mouvement de caméra
 * (zoom, glissement, recul, tremblement), les fondus au noir, la narration en bas, la musique et un son
 * au début de chaque plan. Échap, Entrée ou Espace la passent. À la fin, on passe à l'écran suivant.
 *
 * <p>Réutilisable pour toutes les cinématiques de ce type (capture, entrée dans l'arène, fin de l'intro) :
 * seules les données changent (voir {@code CutsceneScripts}).
 */
public class CutsceneScreen extends ScreenAdapter {
    /** Taille de l'écran, en pixels. */
    private static final float SCREEN_W = 1280, SCREEN_H = 720;
    /** Temps laissé au son du dernier plan pour finir sur l'écran suivant avant d'être libéré, en secondes. */
    private static final float TAIL_SECONDS = 15;

    /** Le jeu, pour son pinceau et pour changer d'écran. */
    private final DeadMansArena game;
    /** Les plans à jouer. */
    private final ShotSequence sequence;
    /** Fabrique l'écran suivant au moment où la cinématique se termine (pas avant : il chargerait ses images trop tôt). */
    private final Supplier<Screen> next;

    /** Les images des plans, chargées une seule fois chacune (par chemin). */
    private final Map<String, Texture> images = new HashMap<>();
    /** Les images des zones animées, par chemin de base. */
    private final Map<String, Texture[]> overlays = new HashMap<>();
    /** Les sons des plans, par chemin. */
    private final Map<String, Sound> sounds = new HashMap<>();
    /** La musique de fond, ou {@code null}. */
    private final Music music;
    /** Un pixel blanc, étiré et teinté pour dessiner le voile noir des fondus. */
    private final Texture pixel;
    /** Police de la narration et de l'aide. */
    private final BitmapFont font = new BitmapFont();

    /** Le temps écoulé depuis le début de la cinématique, en secondes. */
    private float time = 0;
    /** Le plan affiché à l'image précédente, pour jouer son son une seule fois quand il commence. */
    private int lastShot = -1;
    /** Le son du plan en cours (ou {@code null}) et son numéro de lecture, pour l'arrêter au plan suivant. */
    private Sound playing;
    /** Numéro de lecture renvoyé par {@link Sound#play()}, qui identifie ce son précis à arrêter. */
    private long playingId;

    /**
     * Charge les images, les sons et la musique de la cinématique, et lance la musique.
     *
     * @param game     le jeu
     * @param sequence les plans à jouer
     * @param music    le chemin de la musique de fond (dans assets/), ou {@code null}
     * @param next     fabrique l'écran affiché après la cinématique
     */
    public CutsceneScreen(DeadMansArena game, ShotSequence sequence, String music, Supplier<Screen> next) {
        this.game = game;
        this.sequence = sequence;
        this.next = next;

        // 1. Tout charger d'avance, une fois par fichier (deux plans peuvent partager une image ou un son)
        //    computeIfAbsent(clé, fabrique) : si la clé n'est pas encore dans la Map, appelle la fabrique et range
        //    le résultat ; sinon ne fait rien. « Texture::new » est une référence de méthode, le raccourci de
        //    « chemin -> new Texture(chemin) » ; « path -> ... » est une lambda, une petite fonction écrite sur place
        for (Shot shot : sequence.shots()) {
            if (shot.image() != null) {
                images.computeIfAbsent(shot.image(), Texture::new);
            }
            if (shot.sound() != null) {
                sounds.computeIfAbsent(shot.sound(), path -> Gdx.audio.newSound(Gdx.files.internal(path)));
            }
            Overlay overlay = shot.overlay();
            if (overlay != null) {
                overlays.computeIfAbsent(overlay.framePath(), base -> {
                    Texture[] frames = new Texture[overlay.frameCount()];
                    for (int i = 0; i < frames.length; i++) {
                        frames[i] = new Texture(base + i + ".png");
                    }
                    return frames;
                });
            }
        }

        // 2. Le pixel blanc du voile
        //    Un SpriteBatch ne sait dessiner que des images : pour un rectangle de couleur, on fabrique une image
        //    d'un seul pixel blanc, qu'on étire sur l'écran et qu'on teinte avec setColor (blanc × couleur = cette
        //    couleur). Pixmap = image dessinée en Java ; Texture = la même, envoyée à la carte graphique
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        pixel = new Texture(pm);
        pm.dispose();

        // 3. La musique, en boucle et un peu en retrait pour laisser entendre les sons
        if (music != null) {
            this.music = Gdx.audio.newMusic(Gdx.files.internal(music));
            this.music.setLooping(true);
            this.music.setVolume(0.4f);
            this.music.play();
        } else {
            this.music = null;
        }
        font.getData().setScale(2);   // la police par défaut est minuscule
    }

    /**
     * Appelé à chaque image : avance la cinématique et dessine le plan en cours.
     *
     * @param delta le temps écoulé depuis l'image d'avant, en secondes
     */
    @Override
    public void render(float delta) {
        // 0. Passer la cinématique ; return : après finish() tout est libéré, il ne faut plus rien dessiner
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)
                || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
                || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            finish();
            return;
        }

        // 1. Avancer le temps. Quand un plan commence : couper le son du plan précédent (souvent plus long
        //    que son plan ; la coupure tombe dans le fondu au noir, elle ne s'entend pas), puis jouer le sien
        time += delta;
        int index = sequence.indexAt(time);
        Shot shot = sequence.shots().get(index);
        if (index != lastShot) {
            lastShot = index;
            if (playing != null) {
                playing.stop(playingId);
                playing = null;
            }
            if (shot.sound() != null) {
                playing = sounds.get(shot.sound());
                playingId = playing.play(0.8f);
            }
        }
        float local = sequence.localTime(time);

        ScreenUtils.clear(0, 0, 0, 1);
        game.batch.begin();

        // 2. L'image du plan, cadrée par la caméra (un plan noir n'a pas d'image)
        if (shot.image() != null) {
            drawFramed(shot, images.get(shot.image()), sequence.framingAt(time), local);
        }

        // 3. Le voile noir des fondus, par-dessus l'image
        game.batch.setColor(0, 0, 0, sequence.blackAt(time));
        game.batch.draw(pixel, 0, 0, SCREEN_W, SCREEN_H);
        game.batch.setColor(Color.WHITE);

        // 4. La narration : elle apparaît et disparaît en fondu avec son plan, centrée en bas, sur deux lignes au besoin
        String text = sequence.textAt(time);
        if (text != null) {
            // alpha (opacité) = la distance au bord du plan le plus proche (début ou fin), divisée par la durée d'un fondu,
            // puis coincée entre 0 et 1 : invisible au bord du plan, pleinement visible au-delà d'un fondu
            float alpha = Math.max(0, Math.min(1, Math.min(local, shot.duration() - local) / ShotSequence.FADE));
            font.setColor(1, 1, 1, alpha);
            // font.draw(pinceau, texte, x, y du HAUT du texte, largeur de la zone, alignement dans la zone,
            // true = revenir à la ligne si le texte est plus large que la zone)
            font.draw(game.batch, text, 40, 90, SCREEN_W - 80, Align.center, true);
            font.setColor(Color.WHITE);
        }

        // 5. L'aide, plus petite, en haut à droite (on remet la taille des sous-titres juste après)
        font.getData().setScale(1.2f);
        font.draw(game.batch, "Échap : passer", 0, 700, 1260, Align.right, false);
        font.getData().setScale(2);
        game.batch.end();

        // 6. Fin de la cinématique. Après end() : on ne change pas d'écran au milieu d'un dessin
        if (sequence.isFinished(time)) {
            finish();
        }
    }

    /**
     * Dessine l'image d'un plan avec son cadrage : grossie de {@code zoom}, le point (centerX, centerY)
     * placé au centre de l'écran, sans jamais laisser voir de bord noir ; puis sa zone animée éventuelle.
     *
     * @param shot    le plan
     * @param image   son image
     * @param framing le cadrage à cet instant
     * @param local   le temps depuis le début du plan, en secondes (pour l'animation)
     */
    private void drawFramed(Shot shot, Texture image, Framing framing, float local) {
        // 1. Taille à l'écran : l'image remplit la largeur de l'écran au zoom 1, puis est grossie
        float scale = SCREEN_W / image.getWidth() * framing.zoom();
        float w = image.getWidth() * scale, h = image.getHeight() * scale;

        // 2. Position : le point (centerX, centerY) de l'image au centre de l'écran.
        //    centerY se compte depuis le HAUT de l'image, alors que libGDX compte y depuis le bas
        float x = SCREEN_W / 2 - framing.centerX() * w;
        float y = SCREEN_H / 2 - (1 - framing.centerY()) * h;
        // 3. Ne jamais montrer de bord noir : l'image doit toujours couvrir tout l'écran
        //    MathUtils.clamp(valeur, min, max) coince la valeur entre min et max : le bord gauche de l'image reste
        //    entre 1280 − w (son bord droit touche celui de l'écran) et 0 (son bord gauche touche celui de l'écran)
        x = MathUtils.clamp(x, SCREEN_W - w, 0);
        y = MathUtils.clamp(y, SCREEN_H - h, 0);
        // 4. Le tremblement : un petit décalage au hasard à chaque image
        if (shot.shake() > 0) {
            x += MathUtils.random(-shot.shake(), shot.shake());
            y += MathUtils.random(-shot.shake(), shot.shake());
        }
        game.batch.draw(image, x, y, w, h);

        // 5. La zone animée, posée exactement sur la zone qu'elle remplace, avec la même échelle
        Overlay overlay = shot.overlay();
        if (overlay != null) {
            Texture[] frames = overlays.get(overlay.framePath());
            Texture frame = frames[(int) (local * overlay.fps()) % frames.length];
            float size = overlay.size() * scale;
            float ox = x + overlay.x() * scale;
            float oy = y + h - overlay.y() * scale - size;   // y de la zone compté depuis le haut de l'image
            game.batch.draw(frame, ox, oy, size, size);
        }
    }

    /**
     * Termine la cinématique : passe à l'écran suivant et libère celui-ci (la musique s'arrête dans dispose).
     * Le son du dernier plan (la porte qui claque) continue sur l'écran suivant au lieu d'être coupé net :
     * on le retire de la liste à libérer, et on ne le libère qu'une fois qu'il a eu le temps de finir.
     */
    private void finish() {
        if (playing != null && lastShot == sequence.shots().size() - 1) {
            Sound tail = playing;
            sounds.values().remove(tail);                        // dispose() ne le coupera pas
            // Timer.schedule lance une tâche plus tard (dans TAIL_SECONDS secondes) sans bloquer le jeu.
            // « new Timer.Task() { ... } » est une classe anonyme : une tâche créée sur place, dont on écrit seulement run()
            Timer.schedule(new Timer.Task() {
                @Override
                public void run() {
                    tail.dispose();                              // assez tard pour qu'il soit fini
                }
            }, TAIL_SECONDS);
        }
        game.setScreen(next.get());
        dispose();
    }

    /** Libère les images, les sons, la musique, le voile et la police. */
    @Override
    public void dispose() {
        // values() : toutes les valeurs de la Map ; forEach(Texture::dispose) appelle dispose() sur chacune
        images.values().forEach(Texture::dispose);
        overlays.values().forEach(frames -> {
            for (Texture frame : frames) {
                frame.dispose();
            }
        });
        sounds.values().forEach(Sound::dispose);
        if (music != null) {
            music.stop();
            music.dispose();
        }
        pixel.dispose();
        font.dispose();
    }
}
