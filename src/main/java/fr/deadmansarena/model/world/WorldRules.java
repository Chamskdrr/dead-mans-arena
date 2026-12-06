package fr.deadmansarena.model.world;

/**
 * Les règles chiffrées du monde : échelles des stats et formules de combat (docs/tasks/plan.md, Formules).
 * On les règle toutes ici, à un seul endroit. Classe utilitaire : tout est statique, on ne crée jamais d'objet.
 */
public final class WorldRules {
    /**
     * Valeur maximale d'une stat tirée à la naissance.
     */
    public static final int BIRTH_STAT_MAX = 10;
    /**
     * Valeur maximale qu'une stat peut atteindre en progressant.
     */
    public static final int STAT_MAX = 100;
    /**
     * Une attaque qui touche fait toujours au moins ce nombre de dégâts.
     */
    public static final int MIN_DAMAGE = 1;
    /**
     * Chaque point de Mana, d'Aura, de Holy ou de Forêt donne ce nombre de points de ressource.
     */
    public static final int RESOURCE_PER_POINT = 3;
    /**
     * Plafond de l'esquive : 50 %, pour qu'un être très agile reste toujours touchable (pile ou face au pire).
     */
    public static final double MAX_DODGE = 0.5;

    private WorldRules() {
    }

    /**
     * PV max = 40 + 6 × Vitalité (environ 7 coups pour tuer un être moyen).
     *
     * @param vitality la Vitalité de l'être
     * @return ses PV maximum (70 pour une Vitalité de 5)
     */
    public static int maxHp(int vitality) {

        return 40 + 6 * vitality;
    }

    /**
     * Dégâts d'une attaque physique = 2 + 2 × Force, avant réduction par la cible.
     *
     * @param strength la Force de l'attaquant
     * @return les dégâts bruts (12 pour une Force de 5)
     */
    public static int physicalDamage(int strength) {
        return 2 + 2 * strength;
    }

    /**
     * Dégâts d'un sort = 2 + 3 × Mana : un sort frappe plus fort qu'un coup, mais coûte de la ressource.
     *
     * @param mana la Mana du lanceur
     * @return les dégâts bruts (17 pour une Mana de 5)
     */
    public static int spellDamage(int mana) {
        return 2 + 3 * mana;
    }

    /**
     * Soin = 3 + 2 × don (Holy ou Forêt).
     *
     * @param gift la valeur de Holy ou de Forêt du soigneur
     * @return les PV rendus (13 pour un don de 5)
     */
    public static int healAmount(int gift) {
        return 3 + 2 * gift;
    }

    /**
     * Réserve d'une ressource = 3 × stat. Elle ne se régénère pas pendant un combat,
     * et revient au maximum entre deux combats.
     *
     * @param stat la valeur de Mana, d'Aura, de Holy ou de Forêt
     * @return les points de ressource disponibles (15 pour une stat de 5)
     */
    public static int resourcePool(int stat) {
        return RESOURCE_PER_POINT * stat;
    }

    /**
     * Part des dégâts physiques que la cible ignore = Endurance / (Endurance + 20).
     * Elle grandit vite au début puis de moins en moins, sans jamais atteindre 100 %.
     * {@code 20.0} (et non {@code 20}) force une division décimale : sinon Java arrondirait à 0.
     *
     * @param endurance l'Endurance de la cible
     * @return la réduction entre 0 et 1 (0.2, soit 20 %, pour une Endurance de 5)
     */
    public static double damageReduction(int endurance) {
        return endurance / (endurance + 20.0);
    }

    /**
     * Chance d'esquiver une attaque = Agilité / (Agilité + 40), plafonnée à {@link #MAX_DODGE}.
     *
     * @param agility l'Agilité de la cible
     * @return la chance entre 0 et 0.5 (environ 0.11, soit 11 %, pour une Agilité de 5)
     */
    public static double dodgeChance(int agility) {
        // agility / (agility + 40) monte vite puis de plus en plus lentement (0 → 0 %, 40 → 50 %, 120 → 75 %).
        // 40.0 et non 40 : entre deux entiers, la division serait entière et donnerait toujours 0.
        // Math.min plafonne à MAX_DODGE : on ne peut jamais tout esquiver
        return Math.min(MAX_DODGE, agility / (agility + 40.0));
    }
}
