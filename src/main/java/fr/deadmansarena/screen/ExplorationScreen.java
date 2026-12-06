package fr.deadmansarena.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.ScreenUtils;
import fr.deadmansarena.DeadMansArena;
import fr.deadmansarena.model.being.Player;
import fr.deadmansarena.model.mobility.Direction;
import fr.deadmansarena.model.mobility.KeyboardController;
import fr.deadmansarena.model.mobility.Walker;
import fr.deadmansarena.model.world.WalkArea;

import java.util.Locale;

/**
 * Base commune des salles vues de dessus (cellule, armurerie) : le décor assombri, le joueur qui marche
 * avec ses collisions, et le menu pause.
 *
 * <p>Cette classe écrit le déroulé d'une image dans {@link #render(float)}. Chaque salle le complète avec
 * {@link #drawRoom()} (obligatoire), {@link #updateRoom()} et {@link #drawOverlay()} (facultatifs).
 *
 * <p>Les personnages sont dessinés <b>par leurs pieds</b> : c'est le point qui touche le sol, celui
 * qu'utilisent les collisions.
 */
public abstract class ExplorationScreen extends ScreenAdapter {
    /**
     * Taille d'une case des planches vues de dessus (9 colonnes × 4 lignes), en pixels.
     */
    protected static final int FRAME_W = 175, FRAME_H = 185;
    /**
     * Les pieds sont à 181 px du haut de la case, donc à 4 px de son bas.
     */
    protected static final float FEET_OFFSET = 4;
    /**
     * Lignes des planches : la direction regardée par le personnage.
     */
    protected static final int DOWN = 0, LEFT = 1, RIGHT = 2, UP = 3;

    /**
     * Teinte de la scène (décor et personnages) : un peu sombre et bleutée.
     */
    private static final float DARK_R = 0.55f, DARK_G = 0.55f, DARK_B = 0.65f;
    /**
     * Vitesse du joueur, en pixels par seconde, et vitesse de son animation de marche, en images par seconde.
     */
    private static final float WALK_SPEED = 180, WALK_FPS = 10;

    /**
     * Le jeu, pour son pinceau et pour changer d'écran.
     */
    protected final DeadMansArena game;
    /**
     * Le joueur créé à la naissance.
     */
    protected final Player player;
    /**
     * La position, la direction et le mouvement du joueur dans la salle.
     */
    protected final Walker walker;

    /**
     * Le décor de la salle, affiché sur tout l'écran.
     */
    private final Texture background;
    /**
     * La planche du joueur, choisie selon sa race et son sexe : 9 colonnes (repos puis 8 images de marche)
     * sur 4 lignes (directions).
     */
    private final Texture playerSheet;
    /**
     * Les cases découpées de la planche du joueur : [ligne = direction][colonne].
     */
    private final TextureRegion[][] playerFrames;
    /**
     * Les endroits où le joueur peut marcher dans cette salle.
     */
    private final WalkArea walkArea;
    /**
     * Lit les touches de déplacement et les transmet au {@link #walker}.
     */
    private final KeyboardController controller = new KeyboardController();
    /**
     * Le menu pause, ouvert avec Échap.
     */
    private final PauseMenu pauseMenu = new PauseMenu();
    /**
     * Le temps passé à marcher, en secondes : il choisit l'image de l'animation.
     */
    private float walkTime = 0;

    /**
     * Prépare une salle : son décor, sa zone de marche et le joueur à son point de départ.
     *
     * @param game           le jeu, pour son pinceau et pour changer d'écran
     * @param player         le joueur créé à la naissance
     * @param walkArea       les endroits où le joueur peut marcher
     * @param backgroundPath le chemin de l'image du décor, dans assets/
     * @param startX         la position de départ des pieds, en pixels depuis la gauche
     * @param startY         la position de départ des pieds, en pixels depuis le bas
     */
    protected ExplorationScreen(DeadMansArena game, Player player, WalkArea walkArea, String backgroundPath, float startX, float startY) {
        this.game = game;
        this.player = player;
        this.walkArea = walkArea;
        walker = new Walker(startX, startY, WALK_SPEED);
        background = new Texture(backgroundPath);
        // Le sprite dépend de la race et du sexe du joueur, par exemple « prisoner_dwarf_female.png ».
        // name() donne le nom de la constante (FEMALE), toLowerCase() le met en minuscules (female) comme les fichiers
        playerSheet = new Texture("characters_topdown/prisoner_" + player.getRace().getAssetName() + "_" + player.getGender().name().toLowerCase() + ".png");
        // Découpage de la planche en cases de 175 × 185 : [ligne][colonne]
        playerFrames = TextureRegion.split(playerSheet, FRAME_W, FRAME_H);
    }

    /**
     * Dessine ce qui est propre à la salle, sur le décor et sous le joueur. Chaque salle doit l'écrire :
     * c'est pour ça que la méthode est abstraite.
     */
    protected abstract void drawRoom();

    /**
     * Dessine ce qui s'affiche par-dessus la scène, sans sa teinte sombre (textes, indications).
     * Ne fait rien par défaut : une salle ne la réécrit que si elle en a besoin.
     */
    protected void drawOverlay() {
    }

    /**
     * Gère les actions propres à la salle, quand le menu pause est fermé.
     * Ne fait rien par défaut : une salle ne la réécrit que si elle en a besoin.
     *
     * @return l'écran où aller, ou {@code null} pour rester dans la salle
     */
    protected Screen updateRoom() {
        return null;
    }

    /**
     * Appelé à chaque image : gère le menu pause, déplace le joueur, puis dessine toute la salle.
     *
     * @param delta le temps écoulé depuis l'image d'avant, en secondes
     */
    @Override
    public void render(float delta) {
        // 1. Le menu dit ce que le joueur a validé ; c'est l'écran qui agit.
        // return : après dispose() les images sont libérées, il ne faut plus rien dessiner
        PauseMenu.Choice choice = pauseMenu.update();
        if (choice == PauseMenu.Choice.MAIN_MENU) {
            game.setScreen(new MainMenuScreen(game));
            dispose();
            return;
        }
        if (choice == PauseMenu.Choice.QUIT) {
            Gdx.app.exit();
        }

        // 2. Pendant la pause, le joueur et la salle restent figés
        if (!pauseMenu.isOpen()) {
            controller.update(walker, delta, walkArea);
            if (walker.isMoving()) {
                walkTime += delta;
            }
            // La salle dit où aller, et c'est ici qu'on change d'écran : comme pour le menu, plus rien à dessiner ensuite
            Screen next = updateRoom();
            if (next != null) {
                game.setScreen(next);
                dispose();
                return;
            }
        }

        // 3. Effacer l'image précédente et teinter tout ce qui suit : décor et personnages restent assortis
        ScreenUtils.clear(0, 0, 0, 1);
        game.batch.begin();
        game.batch.setColor(DARK_R, DARK_G, DARK_B, 1f);

        // 4. L'ordre de dessin fait les couches : le décor, la salle, puis le joueur par-dessus
        game.batch.draw(background, 0, 0, 1280, 720);
        drawRoom();
        // Colonne 0 au repos ; en marche, les colonnes 1 à 8 tournent en boucle grâce au modulo (% 8)
        int column = walker.isMoving() ? 1 + (int) (walkTime * WALK_FPS) % 8 : 0;
        drawCharacter(playerFrames[rowOf(walker.getFacing())][column], walker.getX(), walker.getY());

        // 5. Couleur normale : les textes et le menu ne doivent pas prendre la teinte de la salle
        game.batch.setColor(Color.WHITE);
        drawOverlay();
        if (pauseMenu.isOpen()) {
            pauseMenu.draw(game.batch);
        }
        game.batch.end();
    }

    /**
     * Donne la ligne de la planche qui correspond à une direction.
     *
     * @param direction la direction regardée
     * @return le numéro de ligne dans la planche
     */
    private int rowOf(Direction direction) {
        switch (direction) {
            case LEFT:
                return LEFT;
            case RIGHT:
                return RIGHT;
            case UP:
                return UP;
            default:
                return DOWN;
        }
    }

    /**
     * Dessine une case de planche pour que le milieu des pieds tombe sur (feetX, feetY).
     * {@code draw} place l'image par son coin bas gauche : on recule donc d'une demi-case en x,
     * et de {@link #FEET_OFFSET} en y.
     *
     * @param frame la case à dessiner
     * @param feetX la position des pieds, en pixels depuis la gauche
     * @param feetY la position des pieds, en pixels depuis le bas
     */
    protected void drawCharacter(TextureRegion frame, float feetX, float feetY) {
        // « / 2f » garde la moitié exacte : 175 / 2 donnerait 87 avec deux entiers, 175 / 2f donne 87,5
        float drawX = feetX - FRAME_W / 2f;
        float drawY = feetY - FEET_OFFSET;
        game.batch.draw(frame, drawX, drawY);
    }

    /**
     * Libère le décor, la planche du joueur et le menu pause.
     */
    @Override
    public void dispose() {
        background.dispose();
        playerSheet.dispose();
        pauseMenu.dispose();
    }

}
