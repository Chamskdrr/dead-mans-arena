package fr.deadmansarena.model.world;

import fr.deadmansarena.model.being.Gender;
import fr.deadmansarena.model.race.Dwarf;
import fr.deadmansarena.model.race.Elf;
import fr.deadmansarena.model.race.Human;
import fr.deadmansarena.model.race.HumanOrigin;
import fr.deadmansarena.model.race.Kingdom;
import fr.deadmansarena.model.race.NorthBarbarian;
import fr.deadmansarena.model.race.Race;
import fr.deadmansarena.model.race.SouthBarbarian;
import fr.deadmansarena.model.stat.Stats;

import java.util.Random;

/**
 * La fabrique des naissances : elle tire au hasard tout ce qu'un être reçoit en naissant.
 * Le joueur et les ennemis de l'arène naissent de la même façon.
 * Le hasard est donné au constructeur : une graine fixe donne toujours les mêmes naissances (utile pour les tests).
 */
public class BirthGenerator {
    private final Random random;

    /**
     * Crée un générateur de naissances.
     *
     * @param random le générateur de hasard ({@code new Random()} dans le jeu, une graine fixe dans les tests)
     */
    public BirthGenerator(Random random) {
        this.random = random;
    }

    /**
     * Tire une race : 20 % de chances chacune.
     * Pour un humain, tire aussi son origine (et, pour un noble, son royaume et sa lignée).
     *
     * @return la race du nouvel être
     */
    public Race rollRace() {
        // nextInt(5) tire 0, 1, 2, 3 ou 4 avec la même chance : une des 5 races au hasard
        switch (random.nextInt(5)) {
            case 0:
                return rollHuman();
            case 1:
                return new NorthBarbarian();
            case 2:
                return new SouthBarbarian();
            case 3:
                return new Dwarf();
            case 4:
                return new Elf();
        }
        throw new IllegalStateException("race inconnue");  // sécurité : n'arrive jamais avec nextInt(5)
    }

    /**
     * Tire l'origine d'un humain. Un noble déchu reçoit en plus un royaume (un tiers chacun)
     * et a 5 % de chances d'être une lignée pure.
     *
     * @return le nouvel humain
     */
    private Human rollHuman() {
        HumanOrigin origin = HumanOrigin.roll(random);
        if (origin == HumanOrigin.FALLEN_NOBLE) {
            Kingdom kingdom = Kingdom.roll(random);
            // Vrai avec la probabilité PURE_LINEAGE_CHANCE (nextDouble() tire entre 0 et 1)
            boolean pureLineage = random.nextDouble() < Human.PURE_LINEAGE_CHANCE;
            return new Human(kingdom, pureLineage);
        }
        return new Human(origin);
    }

    /**
     * Tire un sexe : une chance sur deux chacun.
     *
     * @return le sexe du nouvel être
     */
    public Gender rollGender() {
        if (random.nextBoolean()) {
            return Gender.MALE;
        }
        return Gender.FEMALE;
    }

    /**
     * Fait naître un être : tire sa race, son sexe, puis ses stats.
     * C'est la race qui tire les stats, avec ses propres règles (bonus, malus, dons).
     *
     * @return tout ce que la naissance donne (il manque encore le nom)
     */
    public Birth rollBirth() {
        Race race = rollRace();
        Gender gender = rollGender();
        Stats stats = race.rollStats(random);
        return new Birth(race, gender, stats);
    }
}
