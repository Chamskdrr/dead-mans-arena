package fr.deadmansarena.cutscene;

/**
 * Une petite zone animée posée par-dessus l'image d'un plan (par exemple une torche qui brûle) :
 * une suite d'images carrées jouées en boucle, à la même place que la zone qu'elles remplacent.
 *
 * @param framePath  le début du chemin des images, complété par le numéro et « .png » (ex. {@code "cutscenes/anim/c2_p5_torch_"})
 * @param frameCount le nombre d'images, numérotées de 0 à frameCount − 1
 * @param fps        la vitesse de l'animation, en images par seconde
 * @param x          le bord gauche de la zone, en pixels de l'image d'origine
 * @param y          le bord haut de la zone, en pixels de l'image d'origine (depuis le haut)
 * @param size       le côté de la zone, en pixels de l'image d'origine
 */
public record Overlay(String framePath, int frameCount, float fps, float x, float y, float size) {
}
