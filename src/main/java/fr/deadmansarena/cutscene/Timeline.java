package fr.deadmansarena.cutscene;

import java.util.List;

/**
 * Le déroulé d'une cinématique : une suite d'instants clés ({@link Keyframe}) entre lesquels
 * la caméra et la torche se déplacent en douceur.
 */
public class Timeline {
    /**
     * Les instants clés, du premier au dernier ; la liste ne peut plus être modifiée.
     */
    private final List<Keyframe> frames;
    /** Les sous-titres, dans n'importe quel ordre ; la liste ne peut plus être modifiée. */
    private final List<Subtitle> subtitles;


    /**
     * Crée la timeline à partir de ses instants clés.
     *
     * @param frames les instants clés, rangés par temps strictement croissant
     * @param subtitles les sous-titres de la cinématique (la liste peut être vide)
     * @throws IllegalArgumentException si la liste est vide ou {@code null}, ou si un temps ne vient pas après le précédent
     */
    public Timeline(List<Keyframe> frames, List<Subtitle> subtitles) {
        // 1. Sans aucun instant clé, il n'y a rien à jouer : on refuse tout de suite
        if (frames == null || frames.isEmpty()) {
            throw new IllegalArgumentException("Il faut au moins un instant clé");
        }
        // 2. Chaque instant doit venir strictement après le précédent (sinon sample() ne trouverait pas le bon segment).
        //    On commence à 1 car on compare chaque instant à celui d'avant (i - 1).
        for (int i = 1; i < frames.size(); i++) {
            if (frames.get(i).time() <= frames.get(i - 1).time()) {
                throw new IllegalArgumentException("Les temps doivent croître : instant " + i);
            }
        }
        // 3. On garde une copie non modifiable : si l'appelant change sa liste plus tard, la timeline ne bouge pas
        this.frames = List.copyOf(frames);
        this.subtitles = List.copyOf(subtitles);
    }

    /**
     * Durée totale de la cinématique.
     *
     * @return le temps du dernier instant clé, en secondes
     */
    public float duration() {
        // Le dernier instant clé marque la fin de la cinématique
        return frames.get(frames.size() - 1).time();
    }

    /**
     * Calcule l'état de la cinématique à un instant donné. Entre deux instants clés, les valeurs sont
     * mélangées avec un départ et une arrivée en douceur (smoothstep) plutôt qu'en ligne droite.
     *
     * @param t le temps, en secondes depuis le début
     * @return l'état à cet instant ; avant le début le premier instant clé, après la fin le dernier
     */
    public Keyframe sample(float t) {
        Keyframe first = frames.get(0);
        Keyframe last = frames.get(frames.size() - 1);

        // 1. En dehors de la cinématique, on reste figé sur le premier ou le dernier instant
        if (t <= first.time()) {
            return first;
        }
        if (t >= last.time()) {
            return last;
        }

        // 2. On cherche le segment [a, b] qui contient t : le premier b situé après t
        for (int i = 1; i < frames.size(); i++) {
            Keyframe a = frames.get(i - 1);
            Keyframe b = frames.get(i);
            if (t <= b.time()) {
                // 3. u = la part du trajet déjà faite entre a et b : 0 au départ, 1 à l'arrivée
                float u = (t - a.time()) / (b.time() - a.time());
                // 4. Smoothstep : u avance lentement au début et à la fin, plus vite au milieu (mouvement naturel)
                u = u * u * (3 - 2 * u);
                // 5. Mélange de chaque valeur : départ + (arrivée - départ) × u
                float cameraX = a.cameraX() + (b.cameraX() - a.cameraX()) * u;
                float torchRaise = a.torchRaise() + (b.torchRaise() - a.torchRaise()) * u;
                return new Keyframe(t, cameraX, torchRaise);
            }
        }
        // Jamais atteint (t est forcément dans un segment), mais Java exige un return
        return last;
    }

    /**
     * Donne la phrase à afficher à un instant donné.
     *
     * @param t le temps, en secondes depuis le début
     * @return le texte du sous-titre en cours, ou {@code null} si aucun n'est affiché à cet instant
     */
    public String textAt(float t) {
        // On renvoie le premier sous-titre dont l'intervalle [début, fin] contient t
        for (Subtitle s : subtitles) {
            if (t >= s.start() && t <= s.end()) {
                return s.text();
            }
        }
        return null;
    }
}
