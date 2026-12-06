package fr.deadmansarena.model.specialization;

import fr.deadmansarena.model.stat.Stats;

/**
 * Le Soigneur : il soigne ses alliés grâce au Holy (la foi) ou à la Forêt (le lien elfique).
 * Règle : bloqué si l'être n'a ni Holy ni Forêt utilisable.
 */
public class Healer extends Specialization {

    /**
     * Crée la spécialisation Soigneur.
     */
    public Healer() {
        super("Soigneur");
    }

    /**
     * OK si l'être a du Holy ou de la Forêt (au moins 1), BLOCKED sinon.
     *
     * @param stats les stats de l'être
     * @return OK ou BLOCKED, avec la raison
     */
    @Override
    public Availability check(Stats stats) {
        if (stats.canHeal()) {
            return new Availability(Availability.Status.OK, "Peut soigner grâce au Holy ou à la Forêt");
        } else {
            return new Availability(Availability.Status.BLOCKED, "Il faut du Holy ou de la Forêt pour soigner");
        }
    }
}
