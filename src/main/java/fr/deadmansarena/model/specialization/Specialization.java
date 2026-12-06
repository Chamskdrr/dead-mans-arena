package fr.deadmansarena.model.specialization;

import fr.deadmansarena.model.stat.Stats;

/**
 * Le rôle que le joueur choisit pour son personnage : Guerrier, DPS (physique ou Mage) ou Soigneur.
 * Le choix est libre, mais chaque spécialisation dit elle-même si les stats de l'être lui conviennent
 * (voir {@link #check(Stats)}).
 */
public abstract class Specialization {
    private final String name;

    /**
     * Crée une spécialisation avec son nom.
     *
     * @param name le nom affiché au joueur (« Guerrier », « Soigneur »…)
     */
    protected Specialization(String name) {
        this.name = name;
    }

    /**
     * Le nom affiché au joueur.
     *
     * @return le nom affiché au joueur
     */
    public String getName() {
        return name;
    }

    /**
     * Dit si un être peut prendre cette spécialisation, selon ses stats de naissance.
     * Chaque spécialisation a ses propres règles (par exemple, le Soigneur a besoin de Holy ou de Forêt).
     *
     * @param stats les stats de l'être
     * @return OK, WEAK ou BLOCKED, avec la raison à afficher
     */
    public abstract Availability check(Stats stats);
}
