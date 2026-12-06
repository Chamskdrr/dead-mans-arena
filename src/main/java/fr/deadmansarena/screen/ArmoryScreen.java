package fr.deadmansarena.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Align;
import fr.deadmansarena.DeadMansArena;
import fr.deadmansarena.cutscene.CutsceneScripts;
import fr.deadmansarena.model.being.Player;
import fr.deadmansarena.model.specialization.Weapon;
import fr.deadmansarena.model.world.Interactable;
import fr.deadmansarena.model.world.WalkArea;
import fr.deadmansarena.model.world.WeaponRack;

import java.util.List;

/**
 * L'armurerie, vue de dessus : le joueur s'approche d'un présentoir et prend une arme avec E, ce qui fixe
 * sa spécialisation. Une fois armé, il rejoint la herse pour entrer dans l'arène.
 *
 * <p>Le décor, le joueur, ses déplacements et le menu pause sont gérés par {@link ExplorationScreen}. Cette
 * classe ajoute les présentoirs, la herse et les textes d'aide. Zones mesurées dans {@code docs/ASSETS.md}.
 */
public class ArmoryScreen extends ExplorationScreen {
    /**
     * Le sol où l'on peut marcher (repère libGDX : x, y depuis le bas, largeur, hauteur).
     * Les présentoirs sont au-dessus : pas besoin d'en faire des obstacles.
     */
    private static final Rectangle FLOOR = new Rectangle(161, 61, 973, 437);
    /**
     * La herse vers l'arène, dans le mur de droite, même repère.
     */
    private static final Rectangle GATE = new Rectangle(1141, 138, 100, 352);
    /**
     * Les pieds doivent être au moins à cette position pour atteindre la herse : contre le mur de droite.
     */
    private static final float GATE_REACH_X = 1070;

    /**
     * Les objets dont le joueur peut se servir : les quatre présentoirs, de gauche à droite.
     * {@code List.of} crée une liste qu'on ne peut plus modifier.
     */
    private final List<Interactable> interactables = List.of(
            new WeaponRack(Weapon.SHIELD, new Rectangle(180, 498, 146, 126)),
            new WeaponRack(Weapon.SWORD, new Rectangle(417, 498, 173, 126)),
            new WeaponRack(Weapon.STAFF, new Rectangle(659, 498, 187, 126)),
            new WeaponRack(Weapon.RELIC, new Rectangle(942, 498, 134, 126)));

    /**
     * La police des textes d'aide et des messages.
     */
    private final BitmapFont font = new BitmapFont();
    /**
     * La dernière phrase à montrer au joueur (arme prise, refusée…). Vide au départ : rien ne s'affiche.
     */
    private String message = "";

    /**
     * Prépare l'armurerie : le joueur part au milieu de la salle.
     *
     * @param game   le jeu, pour son pinceau et pour changer d'écran
     * @param player le joueur créé à la naissance
     */
    public ArmoryScreen(DeadMansArena game, Player player) {
        // List.of() : une liste vide, il n'y a aucun obstacle sur le sol de l'armurerie
        super(game, player, new WalkArea(FLOOR, List.of()), "backgrounds/armory_background.png", 640, 250);
    }

    /**
     * Rien à ajouter : les présentoirs font partie du décor.
     */
    @Override
    protected void drawRoom() {
    }

    /**
     * Cherche l'objet que le joueur peut atteindre.
     *
     * @return cet objet, ou {@code null} s'il n'y en a aucun à portée
     */
    private Interactable nearbyInteractable() {
        // Chaque objet sait lui-même s'il est à portée : l'écran n'a pas besoin de savoir que c'est un présentoir
        for (Interactable interactable : interactables) {
            if (interactable.isInReach(walker.getX(), walker.getY())) {
                return interactable;
            }
        }
        return null;
    }

    /**
     * Indique si le joueur peut atteindre la herse : contre le mur de droite, et en face d'elle.
     *
     * @return {@code true} s'il est juste devant
     */
    private boolean isNearGate() {
        // Tout à droite, ET pas plus bas que le bas de la herse, ET pas plus haut que son haut
        if (walker.getX() >= GATE_REACH_X && walker.getY() >= GATE.getY() && walker.getY() <= GATE.getY() + GATE.getHeight()) {
            return true;
        }
        return false;
    }

    /**
     * Gère la touche E : se servir d'un objet, ou passer la herse une fois armé.
     *
     * @return la cinématique de l'arène quand le joueur passe la herse, sinon {@code null}
     */
    @Override
    protected Screen updateRoom() {
        // 1. Sans appui sur E, rien à faire : on sort tout de suite (retour anticipé)
        if (!Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            return null;
        }

        // 2. La herse : on ne la passe qu'armé. ExplorationScreen change d'écran avec ce qu'on renvoie
        if (isNearGate()) {
            if (player.getSpecialization() == null) {
                message = "Choisis d'abord une arme";
            } else {
                // Le menu après la cinématique, en attendant l'écran de l'arène
                return new CutsceneScreen(
                        game,
                        CutsceneScripts.arenaEntrance(),
                        CutsceneScripts.ARENA_ENTRANCE_MUSIC,
                        () -> new ArenaScreen(game, player)
                );
            }
        }

        // 3. Un présentoir : c'est lui qui décide (pris, refusé, à confirmer) et qui donne le message
        Interactable nearbyObject = nearbyInteractable();
        if (nearbyObject != null) {
            message = nearbyObject.interact(player);
        }
        return null;
    }

    /**
     * Écrit les indications par-dessus la salle, sans la teinte sombre : le message en bas, et au-dessus
     * ce qu'on peut faire avec l'objet à portée.
     */
    @Override
    protected void drawOverlay() {
        // x = 0 et largeur 1280 : la zone fait tout l'écran, Align.center centre le texte dedans
        font.draw(game.batch, message, 0, 60, 1280, Align.center, false);
        Interactable nearbyObject = nearbyInteractable();
        if (nearbyObject != null) {
            font.draw(game.batch, nearbyObject.getPrompt(), 0, 100, 1280, Align.center, false);
        }
    }

    /**
     * Libère la police, puis laisse {@link ExplorationScreen} libérer le reste (décor, joueur, menu pause).
     */
    @Override
    public void dispose() {
        font.dispose();
        super.dispose();
    }
}
