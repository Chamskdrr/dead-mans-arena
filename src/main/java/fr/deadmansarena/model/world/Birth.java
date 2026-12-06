package fr.deadmansarena.model.world;

import fr.deadmansarena.model.being.Gender;
import fr.deadmansarena.model.race.Race;
import fr.deadmansarena.model.stat.Stats;

/**
 * Tout ce qu'une naissance donne, avant de mettre un nom dessus.
 * Un record : Java écrit tout seul les champs, le constructeur et les getters ({@code race()}, {@code gender()}, {@code stats()}).
 *
 * @param race   la race tirée (avec son origine, son royaume et sa lignée pour un humain)
 * @param gender le sexe tiré
 * @param stats  les stats tirées par la race
 */
public record Birth(Race race, Gender gender, Stats stats) {
}
