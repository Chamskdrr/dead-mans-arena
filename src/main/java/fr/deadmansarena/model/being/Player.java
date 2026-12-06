package fr.deadmansarena.model.being;

import fr.deadmansarena.model.specialization.Availability;
import fr.deadmansarena.model.specialization.Specialization;
import fr.deadmansarena.model.world.Birth;

/**
 * Le personnage du joueur : un être né au hasard (race, stats), à qui le joueur a donné un prénom et un sexe.
 * Il naît sans spécialisation : il la choisit plus tard, à l'armurerie, en prenant une arme.
 */
public class Player extends Being {
    /** {@code null} tant que le joueur n'a pas pris d'arme à l'armurerie. */
    private Specialization specialization;

    /**
     * Crée le joueur à partir de sa naissance, sans spécialisation.
     *
     * @param name  son nom complet (prénom choisi par le joueur + nom de famille)
     * @param birth sa naissance : race, sexe et stats
     */
    public Player(String name, Birth birth) {
        super(name, birth.gender(), birth.race(), birth.stats());
    }

    /**
     * La spécialisation choisie à l'armurerie, ou {@code null} s'il n'a pas encore choisi.
     *
     * @return la spécialisation choisie à l'armurerie, ou {@code null} s'il n'a pas encore choisi
     */
    public Specialization getSpecialization() {
        return specialization;
    }

    /**
     * Donne une spécialisation au joueur, quand il prend une arme à l'armurerie.
     * Une spécialisation WEAK est acceptée (le joueur a été prévenu) ; BLOCKED est refusée.
     *
     * @param specialization la spécialisation de l'arme prise
     * @throws IllegalArgumentException si ses stats la bloquent (le message donne la raison)
     */
    public void chooseSpecialization(Specialization specialization) {
        Availability availability = specialization.check(getStats());
        if (availability.status() == Availability.Status.BLOCKED) {
            throw new IllegalArgumentException(availability.reason());
        }
        this.specialization = specialization;
    }
}
