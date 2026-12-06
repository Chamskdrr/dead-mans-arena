package fr.deadmansarena.cutscene;

/**
 * Une phrase de narration affichée en bas de l'écran pendant une cinématique.
 *
 * @param start le moment où la phrase apparaît, en secondes depuis le début
 * @param end   le moment où elle disparaît, en secondes
 * @param text  la phrase
 */
public record Subtitle(float start, float end, String text) {
}
