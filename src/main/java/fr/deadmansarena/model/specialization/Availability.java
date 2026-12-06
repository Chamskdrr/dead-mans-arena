package fr.deadmansarena.model.specialization;

/**
 * La réponse d'une spécialisation quand on lui demande si un être peut la prendre.
 * Le jeu n'interdit jamais en silence : il donne toujours un statut et une raison à afficher au joueur.
 *
 * @param status OK, WEAK (possible mais faible) ou BLOCKED (impossible)
 * @param reason la phrase qui explique le statut, affichée à l'écran de création
 */
public record Availability(Status status, String reason) {

    /**
     * Les trois réponses possibles.
     */
    public enum Status {
        /** La spécialisation lui convient. */
        OK,
        /** Possible, mais l'être sera faible (par exemple un Mage avec très peu de Mana). */
        WEAK,
        /** Impossible (par exemple un Soigneur sans Holy ni Forêt). */
        BLOCKED
    }
}
