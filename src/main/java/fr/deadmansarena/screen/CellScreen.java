package fr.deadmansarena.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import fr.deadmansarena.DeadMansArena;
import fr.deadmansarena.model.being.Player;
import fr.deadmansarena.model.world.WalkArea;

import java.util.List;

/**
 * La cellule, vue de dessus : le joueur vient d'être détaché sous les chaînes du mur du fond, le garde
 * du Syndicat attend dans le couloir, dos à la porte. La pièce est assombrie (ambiance de cachot).
 *
 * <p>Le décor, le joueur, ses déplacements et le menu pause sont gérés par {@link ExplorationScreen}. Cette
 * classe ajoute ce qui est propre à la cellule : ses zones ({@link #FLOOR}, {@link #BED}…, mesurées dans
 * {@code docs/ASSETS.md}), le garde, l'ambiance sonore, et la porte qui mène à l'armurerie avec E.
 */
public class CellScreen extends ExplorationScreen {

    /**
     * Le lit, en pixels écran (repère libGDX : x, y depuis le bas, largeur, hauteur) : on ne marche pas dessus.
     */
    private static final Rectangle BED = new Rectangle(84, 353, 150, 264);
    /**
     * Le seau, même repère : on ne marche pas dessus.
     */
    private static final Rectangle BUCKET = new Rectangle(77, 81, 72, 84);
    /**
     * La porte à barreaux qui mène au couloir, même repère.
     */
    private static final Rectangle DOOR = new Rectangle(968, 150, 100, 348);
    /**
     * Le sol où l'on peut marcher, même repère.
     */
    private static final Rectangle FLOOR = new Rectangle(91, 73, 875, 479);
    /**
     * Les pieds du garde : dans le couloir, juste en bas de la porte, dos à elle.
     */
    private static final float GUARD_X = 1130, GUARD_Y = 160;
    /**
     * La planche du garde du Syndicat.
     */
    private final Texture guardSheet = new Texture("characters_topdown/guard_syndicate.png");
    /**
     * Les cases découpées de la planche du garde : [ligne = direction][colonne = 0 repos, 1 à 8 marche].
     */
    private final TextureRegion[][] guardFrames;
    /**
     * Musique de la cellule, en boucle : « Atmosphere Dark Fantasy (Piano Verse) » de DeusLower (voir SONS.md).
     */
    private final Music music = Gdx.audio.newMusic(Gdx.files.internal("music/cell_dungeon_piano.mp3"));
    /**
     * Les gouttes d'eau, en boucle, très bas sous la musique : l'humidité du cachot.
     */
    private final Music caveDrips = Gdx.audio.newMusic(Gdx.files.internal("music/cell_cave_drips.mp3"));

    /**
     * Les pieds doivent être au moins à cette position pour atteindre la porte. Le sol s'arrête à x = 966 et
     * la boîte des pieds fait 72 px de large : les pieds ne dépassent donc jamais x = 930.
     */
    private static final float DOOR_REACH_X = 900;

    /**
     * Prépare la cellule : le joueur part sous les chaînes, le garde est découpé et l'ambiance sonore démarre.
     *
     * @param game   le jeu, pour son pinceau et pour changer d'écran
     * @param player le joueur créé à la naissance
     */
    public CellScreen(DeadMansArena game, Player player) {
        // super(...) appelle le constructeur d'ExplorationScreen : il doit venir en premier.
        // Zone de marche : le sol, sans le lit ni le seau ; départ sous les chaînes du mur du fond
        super(game, player, new WalkArea(FLOOR, List.of(BED, BUCKET)),
                "backgrounds/cell_background.png", 670, 525);
        // Découpage de la planche du garde en cases de 175 × 185 : [ligne][colonne]
        guardFrames = TextureRegion.split(guardSheet, FRAME_W, FRAME_H);

        // La musique et les gouttes, en boucle pendant tout le séjour dans la cellule. Elle démarre pendant que la porte
        // de fer de la cinématique finit de résonner, ce qui fait la transition
        music.setLooping(true);
        music.setVolume(0.5f);
        music.play();
        caveDrips.setLooping(true);
        caveDrips.setVolume(0.05f);
        caveDrips.play();
    }

    /**
     * Dessine le garde dans le couloir, en pose de repos, dos à la porte.
     */
    @Override
    protected void drawRoom() {
        drawCharacter(guardFrames[RIGHT][0], GUARD_X, GUARD_Y);
    }

    /**
     * Indique si le joueur peut atteindre la porte : contre le mur de droite, et en face d'elle.
     *
     * @return {@code true} s'il est juste devant
     */
    private boolean isNearDoor() {
        // Tout à droite, ET pas plus bas que le bas de la porte, ET pas plus haut que son haut
        if (walker.getX() >= DOOR_REACH_X && walker.getY() >= DOOR.getY() && walker.getY() <= DOOR.getY() + DOOR.getHeight()) {
            return true;
        }
        return false;
    }

    /**
     * Gère la touche E : devant la porte, le garde emmène le joueur à l'armurerie.
     *
     * @return l'armurerie quand le joueur passe la porte, sinon {@code null} pour rester dans la cellule
     */
    @Override
    protected Screen updateRoom() {
        // 1. Sans appui sur E, rien à faire : on sort tout de suite (retour anticipé)
        if (!Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            return null;
        }

        // 2. La porte : ExplorationScreen change d'écran avec ce qu'on renvoie, puis libère la cellule
        //    (son dispose() coupe la musique et les gouttes)
        if (isNearDoor()) {
            return new ArmoryScreen(game, player);
        }
        return null;
    }

    /**
     * Libère la planche du garde et arrête l'ambiance sonore, puis laisse {@link ExplorationScreen} libérer
     * le reste. Les cases découpées n'ont pas à être libérées : ce sont des vues sur la planche.
     */
    @Override
    public void dispose() {
        guardSheet.dispose();
        music.stop();
        music.dispose();
        caveDrips.stop();
        caveDrips.dispose();
        super.dispose();   // le décor, la planche du joueur et le menu pause
    }
}
