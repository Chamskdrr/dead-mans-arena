package fr.deadmansarena.cutscene;

/**
 * Un plan de cinématique : une image, combien de temps elle reste, comment la caméra bouge dessus,
 * et ce qu'on lit et entend pendant ce temps.
 *
 * @param image    le chemin de l'image (dans assets/), ou {@code null} pour un plan noir
 * @param duration la durée du plan, en secondes (plus de 0)
 * @param from     le cadrage au début du plan
 * @param to       le cadrage à la fin du plan (le même que {@code from} pour un plan fixe)
 * @param shake    l'amplitude du tremblement de la caméra, en pixels écran (0 = aucun)
 * @param text     la phrase de narration, ou {@code null}
 * @param sound    le son joué au début du plan (dans assets/), ou {@code null}
 * @param overlay  une zone animée posée sur l'image, ou {@code null}
 */
public record Shot(String image, float duration, Framing from, Framing to, float shake,
                   String text, String sound, Overlay overlay) {

    /**
     * Vérifie que le plan est jouable.
     *
     * @throws IllegalArgumentException si la durée n'est pas positive ou si un cadrage manque
     */
    public Shot {
        if (duration <= 0) {
            throw new IllegalArgumentException("La durée d'un plan doit être positive : " + duration);
        }
        if (from == null || to == null) {
            throw new IllegalArgumentException("Un plan a besoin d'un cadrage de début et de fin");
        }
    }

    /**
     * Un plan noir, sans image ni caméra (fin de cinématique, transition).
     *
     * @param duration la durée, en secondes
     * @param text     la phrase affichée, ou {@code null}
     * @param sound    le son joué au début, ou {@code null}
     * @return le plan noir
     */
    public static Shot black(float duration, String text, String sound) {
        return new Shot(null, duration, Framing.FULL, Framing.FULL, 0, text, sound, null);
    }
}
