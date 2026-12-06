package fr.deadmansarena.model.world;

import com.badlogic.gdx.math.Rectangle;
import fr.deadmansarena.model.being.Player;
import fr.deadmansarena.model.specialization.Availability;
import fr.deadmansarena.model.specialization.Specialization;
import fr.deadmansarena.model.specialization.Weapon;

/**
 * Un présentoir de l'armurerie : y prendre l'arme donne sa spécialisation au joueur, si ses stats le permettent.
 * Une arme bloquée est refusée ; une arme faible est prise au second appui, après un avertissement.
 */
public class WeaponRack implements Interactable {
    /**
     * Les pieds peuvent être jusqu'à cette distance sous le présentoir pour l'atteindre, en pixels.
     */
    private static final float REACH_BELOW = 68;

    /**
     * L'arme posée sur ce présentoir.
     */
    private final Weapon weapon;
    /**
     * La place du présentoir (repère libGDX : x, y depuis le bas, largeur, hauteur).
     */
    private final Rectangle zone;

    /**
     * L'arme est faible et le joueur a déjà été prévenu : le prochain appui la lui donne.
     */
    private boolean waitingConfirmation = false;

    /**
     * Crée un présentoir.
     *
     * @param weapon l'arme posée dessus
     * @param zone   sa place dans la salle
     */
    public WeaponRack(Weapon weapon, Rectangle zone) {
        this.weapon = weapon;
        this.zone = zone;
    }

    /**
     * {@inheritDoc}
     * Il faut être sous le présentoir, entre ses bords gauche et droit, et pas plus de
     * {@value #REACH_BELOW} px en dessous.
     */
    @Override
    public boolean isInReach(float feetX, float feetY) {
        // Pas de limite haute : le mur du fond empêche déjà de monter plus haut
        if (feetX >= zone.getX() && feetX <= zone.getX() + zone.getWidth() && feetY >= zone.getY() - REACH_BELOW) {
            return true;
        }
        return false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getPrompt() {
        return weapon.getDisplayName() + " : E pour prendre";
    }

    /**
     * Essaie de donner l'arme au joueur. Une arme bloquée est refusée ; une arme faible demande
     * un second appui pour confirmer.
     *
     * @param player le joueur qui prend l'arme
     * @return le message à lui afficher
     */
    @Override
    public String interact(Player player) {
        // La spécialisation de l'arme, et ce que les stats du joueur en permettent (OK, WEAK ou BLOCKED)
        Specialization specialization = weapon.specialization();
        Availability availability = specialization.check(player.getStats());

        // 1. Bloquée : on explique pourquoi, sans rien donner
        if (availability.status() == Availability.Status.BLOCKED) {
            return availability.reason();
        }

        // 2. Faible, premier appui : on prévient seulement. Le champ retient qu'il a été prévenu
        if (availability.status() == Availability.Status.WEAK && !waitingConfirmation) {
            waitingConfirmation = true;
            return availability.reason() + " (E pour confirmer)";
        } else {
            // 3. OK, ou faible confirmée : le joueur prend l'arme, et l'avertissement repart à zéro
            player.chooseSpecialization(specialization);
            waitingConfirmation = false;
            return "Tu prends : " + weapon.getDisplayName();
        }
    }
}
