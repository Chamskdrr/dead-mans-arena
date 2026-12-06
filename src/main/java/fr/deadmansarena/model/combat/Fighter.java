package fr.deadmansarena.model.combat;

import fr.deadmansarena.model.being.Being;
import fr.deadmansarena.model.stat.StatType;

import java.util.EnumMap;
import java.util.Map;

/**
 * Représente un combattant participant à un combat.
 */
public class Fighter {

    private final Being being;
    private final boolean ai;
    private boolean defending;

    // Réserves actuelles et maximales des quatre ressources.
    private final Map<StatType, Integer> resources =
            new EnumMap<>(StatType.class);

    private final Map<StatType, Integer> maxResources =
            new EnumMap<>(StatType.class);

    public Fighter(Being being, boolean ai) {
        this.being = java.util.Objects.requireNonNull(being, "being must not be null");
        this.ai = ai;

        // Chaque réserve commence à trois fois la stat correspondante.
        for (StatType type : new StatType[]{
                StatType.MANA,
                StatType.AURA,
                StatType.HOLY,
                StatType.FOREST
        }) {
            int max = being.getStats().get(type) * 3;

            maxResources.put(type, max);
            resources.put(type, max);
        }
    }

    /**
     * Retourne l'être représenté par ce combattant.
     */
    public Being getBeing() {
        return being;
    }

    /**
     * Indique si le combattant est contrôlé par l'IA.
     */
    public boolean isAI() {
        return ai;
    }

    /**
     * Indique si le combattant est encore vivant.
     */
    public boolean isAlive() {
        return !being.isDead();
    }

    /**
     * Retourne l'agilité du combattant.
     */
    public int getAgility() {
        return being.getStats().get(StatType.AGILITY);
    }

    /**
     * Retourne le nom du combattant.
     */
    public String getName() {
        return being.getName();
    }

    /**
     * Retourne la quantité actuelle d'une ressource.
     */
    public int getResource(StatType type) {
        checkResourceType(type);
        return resources.get(type);
    }

    /**
     * Retourne la quantité maximale d'une ressource.
     */
    public int getMaxResource(StatType type) {
        checkResourceType(type);
        return maxResources.get(type);
    }

    /**
     * Dépense une quantité de ressource si le combattant en possède assez.
     *
     * @return true si la dépense a été effectuée, false sinon
     */
    public boolean spendResource(StatType type, int amount) {
        checkResourceType(type);

        if (amount < 0) {
            throw new IllegalArgumentException(
                    "La quantité à dépenser ne peut pas être négative."
            );
        }

        int current = resources.get(type);

        if (current < amount) {
            return false;
        }

        resources.put(type, current - amount);
        return true;
    }

    /**
     * Restaure toutes les ressources à leur maximum.
     * À appeler entre deux combats.
     */
    public void restoreResources() {
        for (StatType type : maxResources.keySet()) {
            resources.put(type, maxResources.get(type));
        }
    }

    /**
     * Vérifie qu'il s'agit bien d'une ressource et non d'une stat physique.
     */
    private void checkResourceType(StatType type) {
        if (type == null || !type.isLatent()) {
            throw new IllegalArgumentException(
                    "Cette statistique n'est pas une ressource valide."
            );
        }
    }

    /**
     * Indique si le combattant se défend.
     */
    public boolean isDefending() {
        return defending;
    }

    /**
     * Change l'état défensif du combattant.
     */
    public void setDefending(boolean defending) {
        this.defending = defending;
    }
}