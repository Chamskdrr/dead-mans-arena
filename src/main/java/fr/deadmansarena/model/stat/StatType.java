package fr.deadmansarena.model.stat;

/**
 * Les 8 statistiques d'un être.
 * Les 4 premières sont physiques ; les 4 dernières sont des dons de naissance (voir {@link #isLatent()}).
 */
public enum StatType {
    /** Force : les dégâts des coups physiques. */
    STRENGTH("Force"),
    /** Vitalité : les points de vie. */
    VITALITY("Vitalité"),
    /** Agilité : l'ordre de passage en combat et l'esquive. */
    AGILITY("Agilité"),
    /** Endurance : réduit les dégâts reçus. */
    ENDURANCE("Endurance"),
    /** Mana (un don) : lancer des sorts. */
    MANA("Mana"),
    /** Aura (un don, seulement sans Mana) : renforce les coups et la garde. */
    AURA("Aura"),
    /** Sacré (un don) : soigner. */
    HOLY("Holy"),
    /** Forêt (le don des elfes) : soigner. */
    FOREST("Forêt");

    /** Le nom affiché au joueur, en français (le nom de la constante reste en anglais pour le code). */
    private final String displayName;

    /**
     * Appelé une fois par constante, par Java lui-même : on ne peut pas créer d'autre stat.
     *
     * @param displayName le nom affiché au joueur
     */
    StatType(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Le nom affiché au joueur, par exemple « Force » pour {@code STRENGTH}.
     *
     * @return le nom affiché au joueur, par exemple « Force » pour {@code STRENGTH}
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Une stat latente est un don de naissance : à 0 à la naissance, elle est perdue à vie.
     *
     * @return {@code true} pour le Mana, l'Aura, le Sacré et la Forêt
     */
    public boolean isLatent() {
        return this == MANA || this == HOLY || this == FOREST || this == AURA;
    }

}
