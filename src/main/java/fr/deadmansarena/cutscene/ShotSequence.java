package fr.deadmansarena.cutscene;

import java.util.List;

/**
 * Une cinématique « plan par plan » : une suite de {@link Shot} joués l'un après l'autre, avec un fondu
 * au noir entre deux plans. Sait dire, à chaque instant, quel plan est affiché, où en est sa caméra,
 * à quel point l'écran est noir et quelle phrase s'affiche. Ne dessine rien : c'est le rôle de l'écran.
 */
public class ShotSequence {
    /** Durée d'un fondu (au début et à la fin de chaque plan), en secondes. */
    public static final float FADE = 0.6f;

    /** Les plans, dans l'ordre ; la liste ne peut plus être modifiée. */
    private final List<Shot> shots;

    /**
     * Crée la séquence.
     *
     * @param shots les plans, dans l'ordre
     * @throws IllegalArgumentException si la liste est vide ou {@code null}
     */
    public ShotSequence(List<Shot> shots) {
        if (shots == null || shots.isEmpty()) {
            throw new IllegalArgumentException("Une cinématique a besoin d'au moins un plan");
        }
        this.shots = List.copyOf(shots);
    }

    /**
     * Les plans de la séquence.
     *
     * @return la liste non modifiable des plans
     */
    public List<Shot> shots() {
        return shots;
    }

    /**
     * Durée totale de la cinématique.
     *
     * @return la somme des durées des plans, en secondes
     */
    public float duration() {
        float total = 0;
        for (Shot shot : shots) {
            total += shot.duration();
        }
        return total;
    }

    /**
     * Le numéro du plan affiché à un instant donné.
     *
     * @param t le temps depuis le début, en secondes
     * @return l'indice du plan (0 avant le début, le dernier après la fin)
     */
    public int indexAt(float t) {
        float end = 0;
        for (int i = 0; i < shots.size(); i++) {
            end += shots.get(i).duration();
            if (t < end) {
                return i;
            }
        }
        return shots.size() - 1;
    }

    /**
     * Le temps écoulé depuis le début du plan affiché.
     *
     * @param t le temps depuis le début de la cinématique, en secondes
     * @return le temps dans le plan, entre 0 et sa durée
     */
    public float localTime(float t) {
        int index = indexAt(t);
        float start = 0;
        for (int i = 0; i < index; i++) {
            start += shots.get(i).duration();
        }
        // Coincer une valeur entre deux bornes : Math.min garde la plus petite (jamais plus que la durée),
        // Math.max la plus grande (jamais moins que 0)
        return Math.max(0, Math.min(shots.get(index).duration(), t - start));
    }

    /**
     * Le cadrage de la caméra à un instant donné. La caméra glisse à vitesse constante du cadrage
     * de début au cadrage de fin du plan (un mouvement lent régulier, comme au cinéma).
     *
     * @param t le temps depuis le début, en secondes
     * @return le cadrage du plan affiché à cet instant
     */
    public Framing framingAt(float t) {
        Shot shot = shots.get(indexAt(t));
        return shot.from().lerp(shot.to(), localTime(t) / shot.duration());
    }

    /**
     * L'opacité du voile noir à un instant donné : l'image apparaît depuis le noir au début de
     * chaque plan et y retourne à la fin ({@link #FADE} secondes de chaque côté).
     *
     * @param t le temps depuis le début, en secondes
     * @return 0 = image entièrement visible, 1 = écran noir
     */
    public float blackAt(float t) {
        Shot shot = shots.get(indexAt(t));
        if (shot.image() == null) {
            return 1;   // plan noir
        }
        float local = localTime(t);
        float fadeIn = 1 - local / FADE;                          // vaut 1 au début du plan, 0 après FADE secondes
        float fadeOut = 1 - (shot.duration() - local) / FADE;     // vaut 0 jusqu'à FADE secondes de la fin, puis 1
        // Le plus fort des deux fondus (Math.max), et jamais moins de 0 : au milieu du plan, les deux sont négatifs
        return Math.max(0, Math.max(fadeIn, fadeOut));
    }

    /**
     * La phrase de narration à un instant donné.
     *
     * @param t le temps depuis le début, en secondes
     * @return le texte du plan affiché, ou {@code null} s'il n'en a pas
     */
    public String textAt(float t) {
        return shots.get(indexAt(t)).text();
    }

    /**
     * Indique si la cinématique est terminée.
     *
     * @param t le temps depuis le début, en secondes
     * @return vrai dès que t atteint la durée totale
     */
    public boolean isFinished(float t) {
        return t >= duration();
    }
}
