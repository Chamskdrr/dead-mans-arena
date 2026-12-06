package fr.deadmansarena.cutscene;

/**
 * Le cadrage de la caméra sur une image de cinématique : le grossissement et le point de l'image
 * placé au centre de l'écran. Entre le cadrage de début et celui de fin d'un plan, la caméra glisse
 * (zoom, glissement ou recul lent).
 *
 * @param zoom    le grossissement : 1 = l'image entière remplit l'écran, 1,2 = 20 % plus près
 * @param centerX le point de l'image au centre de l'écran, de 0 (bord gauche) à 1 (bord droit)
 * @param centerY le point de l'image au centre de l'écran, de 0 (bord haut) à 1 (bord bas)
 */
public record Framing(float zoom, float centerX, float centerY) {
    /** L'image entière, sans zoom. */
    public static final Framing FULL = new Framing(1f, 0.5f, 0.5f);

    /**
     * Le cadrage intermédiaire entre deux cadrages.
     *
     * @param to l'autre cadrage
     * @param u  la part du chemin faite : 0 = ce cadrage, 1 = {@code to}
     * @return le cadrage mélangé (départ + (arrivée − départ) × u pour chaque valeur)
     */
    public Framing lerp(Framing to, float u) {
        return new Framing(zoom + (to.zoom - zoom) * u,
                centerX + (to.centerX - centerX) * u,
                centerY + (to.centerY - centerY) * u);
    }
}
