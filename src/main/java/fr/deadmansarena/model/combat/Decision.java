package fr.deadmansarena.model.combat;

/**
 * Désigne le choix que va effectué une IA
 *
 * @param action designe l'action qui va être effectué par l'IA
 * @param target le combattant ciblé de l'IA
 */
public record Decision(Action action, Fighter target) {
}