package fr.deadmansarena.model.world;

import fr.deadmansarena.model.being.Player;

/**
 * Un objet d'une salle dont le joueur peut se servir avec la touche E (présentoir d'arme…).
 * Pour ajouter un objet, on écrit une nouvelle classe qui implémente cette interface.
 */
public interface Interactable {
    /**
     * Indique si le joueur est assez près pour se servir de l'objet.
     *
     * @param feetX le milieu de ses pieds, en pixels depuis la gauche
     * @param feetY le bas de ses pieds, en pixels depuis le bas
     * @return {@code true} si l'objet est à portée
     */
    boolean isInReach(float feetX, float feetY);

    /**
     * Le texte affiché quand l'objet est à portée.
     *
     * @return l'indication pour le joueur, par exemple « Épée : E pour prendre »
     */
    String getPrompt();

    /**
     * Utilise l'objet.
     *
     * @param player le joueur qui s'en sert
     * @return le message à lui afficher
     */
    String interact(Player player);
}
