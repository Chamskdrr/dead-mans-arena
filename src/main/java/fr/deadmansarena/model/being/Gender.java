package fr.deadmansarena.model.being;

/**
 * Le sexe d'un être : il choisit son sprite et certaines formes de nom (« fils de » / « fille de »).
 * Choisi par le joueur à la création, tiré au hasard pour les ennemis.
 */
public enum Gender {
    /** Homme. */
    MALE("Homme"),
    /** Femme. */
    FEMALE("Femme");

    /** Le nom affiché au joueur, en français. */
    private final String displayName;

    /**
     * @param displayName le nom affiché au joueur
     */
    Gender(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Le nom affiché au joueur : « Homme » ou « Femme ».
     *
     * @return le nom affiché au joueur : « Homme » ou « Femme »
     */
    public String getDisplayName() {
        return displayName;
    }
}
