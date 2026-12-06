package fr.deadmansarena.screen;

import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import fr.deadmansarena.DeadMansArena;
import fr.deadmansarena.cutscene.Keyframe;
import fr.deadmansarena.cutscene.Subtitle;
import fr.deadmansarena.cutscene.Timeline;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Music;

import java.util.List;

/**
 * Cinématique 1, partie A « La légende » : en vue subjective, un vieil homme longe un couloir de
 * 4 fresques et s'arrête devant chacune ; la narration s'affiche en bas. À la fin, on passe à la
 * création du personnage.
 *
 * <p><b>Caméra :</b> le couloir est plus large que l'écran (environ 5 000 px). On ne déplace pas les
 * fresques : on les dessine décalées du bord gauche de la caméra
 * (position à l'écran = position dans le couloir − bord gauche de la caméra).
 * Le déroulé (où va la caméra, quand la torche se lève, quels textes) est dans la {@link Timeline}.
 */
public class PrologueScreen extends ScreenAdapter {
    /**
     * Taille d'une fresque à l'écran (images de 1672 × 941 réduites) et hauteur de son bord bas.
     */
    private static final float FRESCO_W = 900, FRESCO_H = 506, FRESCO_Y = 132;
    /**
     * Largeur d'un pilier entre deux fresques, et position de la première fresque dans le couloir.
     */
    private static final float PILLAR_W = 110, FIRST_FRESCO_X = 630;
    /**
     * Taille d'un morceau de mur à l'écran : l'image (1536 × 1024) mise à la hauteur de l'écran.
     * Elle se raccorde bord à bord, on la répète donc sur toute la longueur du couloir.
     */
    private static final float WALL_W = 1080, WALL_H = 720;
    /**
     * Taille d'un pilier à l'écran : l'image (371 × 1526) mise à la hauteur de l'écran. Il est plus large
     * que l'espace entre deux fresques (110) : son chapiteau et sa base débordent un peu sur leurs bords, voulu.
     */
    private static final float PILLAR_DRAW_W = 175, PILLAR_DRAW_H = 720;
    /**
     * Teinte du mur : 60 % de sa couleur, pour qu'il reste en retrait derrière les fresques.
     */
    private static final float WALL_SHADE = 0.6f;

    /**
     * Le jeu, pour utiliser son pinceau et changer d'écran.
     */
    private final DeadMansArena game;
    /**
     * Les 4 fresques, de gauche à droite.
     */
    private final Texture[] frescoes = new Texture[4];
    /**
     * Le mur de pierre en ruine, répété derrière les fresques.
     */
    private final Texture wall = new Texture("cutscenes/c1_mur.png");
    /**
     * Le pilier en ruine, posé entre deux fresques.
     */
    private final Texture pillar = new Texture("cutscenes/c1_pilier.png");
    /**
     * La police des sous-titres.
     */
    private final BitmapFont font = new BitmapFont();
    /**
     * Le déroulé de la cinématique : caméra, torche et sous-titres au fil du temps.
     */
    private final Timeline timeline;
    /**
     * Le temps écoulé depuis le début de la cinématique, en secondes.
     */
    private float time = 0;
    /**
     * L'obscurité du couloir et le halo de la torche.
     */
    private final LightMap lightMap = new LightMap();
    /**
     * La torche du vieil homme : sa position, son halo et la main qui la tient.
     */
    private final Torch torch = new Torch();
    /**
     * La musique du prologue, en boucle : « Whispers of the Past » (voir SONS.md).
     */
    private final Music music = Gdx.audio.newMusic(Gdx.files.internal("music/prologue_whispers_of_the_past.mp3"));


    /**
     * Charge les fresques et prépare le déroulé de la cinématique.
     *
     * @param game le jeu, pour utiliser son pinceau et passer à l'écran suivant
     */
    public PrologueScreen(DeadMansArena game) {
        this.game = game;
        // 1. Les fresques : fichiers c1_p1.png à c1_p4.png (numérotés à partir de 1, d'où le i + 1)
        for (int i = 0; i < frescoes.length; i++) {
            frescoes[i] = new Texture("cutscenes/c1_p" + (i + 1) + ".png");
        }
        font.getData().setScale(2);   // la police par défaut est minuscule

        // 2. Le déroulé, repris de la maquette (docs/cinematiques/maquette-prologue.html).
        //    Instant clé = (temps en s, centre de la caméra en px, torche 0 baissée / 1 levée).
        //    Pour chaque fresque : on marche jusqu'à elle, on lève la torche (1 s), on regarde, on la baisse (1 s).
        //    Centres des fresques : 1080, 2090, 3100, 4110 (une fresque + un pilier = 1010 px d'écart).
        timeline = new Timeline(
                List.of(new Keyframe(0f, 180f, 0f), new Keyframe(1.5f, 180f, 0f),
                        new Keyframe(6f, 1080f, 0f), new Keyframe(7f, 1080f, 1f), new Keyframe(11.5f, 1080f, 1f),
                        new Keyframe(12.5f, 1080f, 0f), new Keyframe(16.5f, 2090f, 0f), new Keyframe(17.5f, 2090f, 1f),
                        new Keyframe(22f, 2090f, 1f), new Keyframe(23f, 2090f, 0f), new Keyframe(27f, 3100f, 0f),
                        new Keyframe(28f, 3100f, 1f), new Keyframe(32.5f, 3100f, 1f), new Keyframe(33.5f, 3100f, 0f),
                        new Keyframe(37.5f, 4110f, 0f), new Keyframe(38.5f, 4110f, 1f), new Keyframe(46.5f, 4110f, 1f)),

                // Chaque phrase s'affiche pendant que la torche est levée devant sa fresque
                List.of(new Subtitle(7f, 11.5f, "Autrefois, les dragons régnaient sur tous les peuples."),
                        new Subtitle(17.5f, 22f, "L'un d'eux, Chronos, offrit à toutes les races un don : le Mana."),
                        new Subtitle(28f, 32.5f, "Puis un héros se leva, et libéra les races du joug des dragons."),
                        new Subtitle(38.5f, 44f, "Aujourd'hui, les dragons ont disparu. Nul ne sait pourquoi.")));
    }

    /**
     * Appelé à chaque image : fait avancer la cinématique, déplace la caméra et dessine le couloir.
     *
     * @param delta le temps écoulé depuis l'image d'avant, en secondes
     */
    @Override
    public void render(float delta) {
        // 0. Passer la cinématique : Échap, Entrée ou Espace (|| = « ou » : une seule touche suffit).
        //    isKeyJustPressed : vrai seulement à l'image où la touche est enfoncée, pour que l'Entrée
        //    encore appuyée depuis le menu ne passe pas la cinématique dès la première image.
        //    return : après finish() les images sont libérées, il ne faut plus rien dessiner
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)
                || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
                || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            finish();
            return;
        }
        // 1. Faire avancer le temps (delta ≈ 1/60 s) : la durée reste la même quelle que soit la vitesse du PC
        time += delta;

        // 2. Où est la caméra maintenant ? cameraX est son CENTRE ; l'écran fait 1280 de large,
        //    donc son bord gauche est 640 plus à gauche
        Keyframe k = timeline.sample(time);
        float cameraLeft = k.cameraX() - 640;

        // 2b. La torche, à l'écran : basse pendant la marche, levée (plus haut, un peu à droite) devant une fresque.
        //     Le calcul est dans Torch : on lui donne seulement la hauteur demandée par la timeline
        torch.update(k.torchRaise(), time);

        // 2c. La carte de lumière, préparée AVANT le dessin de la scène (elle a son propre begin / end)
        lightMap.prepare(game.batch, torch.getX(), torch.getY(), torch.getRadius());

        // 3. Effacer l'image précédente en noir, puis dessiner
        ScreenUtils.clear(0, 0, 0, 1);
        game.batch.begin();

        // 3a. Le mur, répété bout à bout. On ne dessine que les morceaux visibles : le premier est celui
        //     qui contient le bord gauche de la caméra (division arrondie vers le bas), puis on avance
        //     d'un morceau tant qu'on n'a pas dépassé le bord droit de l'écran (1280).
        //     Assombri par une teinte grise, pour laisser la vedette aux fresques
        game.batch.setColor(WALL_SHADE, WALL_SHADE, WALL_SHADE, 1f);
        int firstWall = (int) Math.floor(cameraLeft / WALL_W);
        for (int i = firstWall; i * WALL_W - cameraLeft < 1280; i++) {
            game.batch.draw(wall, i * WALL_W - cameraLeft, 0, WALL_W, WALL_H);
        }
        game.batch.setColor(Color.WHITE);   // couleur normale pour la suite

        // 3b. Les fresques : fixes dans le couloir, seule leur position à l'écran change avec la caméra
        for (int i = 0; i < frescoes.length; i++) {
            float worldX = FIRST_FRESCO_X + i * (FRESCO_W + PILLAR_W);   // position dans le couloir
            float screenX = worldX - cameraLeft;                          // position à l'écran
            game.batch.draw(frescoes[i], screenX, FRESCO_Y, FRESCO_W, FRESCO_H);
        }

        // 3c. Les piliers, un dans chaque espace : avant la 1re fresque, entre chaque fresque, après la dernière
        //     (5 en tout). Dessinés APRÈS les fresques : leur chapiteau et leur base cachent les bords trop nets.
        //     On centre le pilier (175 de large) sur le milieu de l'espace (110 de large)
        for (int i = 0; i <= frescoes.length; i++) {
            float gapCenter = FIRST_FRESCO_X - PILLAR_W / 2 + i * (FRESCO_W + PILLAR_W);   // milieu de l'espace
            game.batch.draw(pillar, gapCenter - PILLAR_DRAW_W / 2 - cameraLeft, 0, PILLAR_DRAW_W, PILLAR_DRAW_H);
        }

        // 3d. La lumière posée sur le décor : tout ce qui est hors du halo devient noir.
        //     Avant le texte, pour que le sous-titre reste lisible
        lightMap.applyTo(game.batch);

        // 3e. La main et sa torche, après la lumière : elle est juste devant la flamme, donc jamais dans l'ombre
        torch.draw(game.batch);

        // 3f. Le sous-titre en cours, centré en bas (null pendant la marche : on n'écrit rien)
        String text = timeline.textAt(time);
        if (text != null) {
            font.draw(game.batch, text, 0, 80, 1280, Align.center, false);
        }

        // 3g. L'aide, discrète en haut à droite : Align.right colle le texte au bord droit de la zone 0 → 1260
        //     (20 px de marge). Après la lumière, pour rester lisible.
        //     Plus petit que les sous-titres : on réduit la police le temps d'écrire l'aide,
        //     puis on remet OBLIGATOIREMENT la taille 2, sinon les sous-titres deviendraient petits eux aussi
        font.getData().setScale(1.2f);
        font.draw(game.batch, "Échap : passer", 0, 700, 1260, Align.right, false);
        font.getData().setScale(2);   // retour à la taille des sous-titres
        game.batch.end();

        // 4. Fin normale de la cinématique. Après end() : on ne change pas d'écran au milieu d'un dessin
        if (time >= timeline.duration()) {
            finish();
        }
    }

    /**
     * Termine la cinématique : passe à la création du personnage et libère cet écran.
     * Appelée à deux endroits, la fin normale et le passage par le joueur, pour ne pas répéter ces lignes.
     */
    private void finish() {
        game.setScreen(new CharacterCreationScreen(game));
        dispose();
    }

    /**
     * Appelé quand le prologue s'affiche : lance la musique en boucle.
     */
    @Override
    public void show() {
        music.setLooping(true);
        music.setVolume(0.2f);
        music.play();
    }

    /**
     * Appelé quand on quitte le prologue : coupe la musique.
     */
    @Override
    public void hide() {
        music.stop();
    }

    /**
     * Appelé quand l'écran n'est plus utilisé : libère les images (fresques, mur, piliers), la police, la lumière et la torche de la carte graphique.
     */
    @Override
    public void dispose() {
        for (Texture fresco : frescoes) {
            fresco.dispose();
        }
        wall.dispose();
        pillar.dispose();
        font.dispose();
        lightMap.dispose();
        torch.dispose();
        music.dispose();
    }
}
