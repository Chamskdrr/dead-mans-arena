package fr.deadmansarena.model.world;

import fr.deadmansarena.model.being.Gender;
import fr.deadmansarena.model.race.*;

import java.util.List;
import java.util.Random;

/**
 * Donne un nom complet à un être qui vient de naître : son prénom + un nom qui dépend de sa race
 * (et, pour un humain, de son origine et de son royaume). Les listes viennent de docs/noms.md.
 * Le hasard est donné au constructeur : une graine fixe donne toujours les mêmes noms (utile pour les tests).
 */
public class NameGenerator {
    // --- Noms de famille (docs/noms.md) ---

    /**
     * Humain civil : un métier ou un lieu.
     */
    private static final List<String> COMMONER_NAMES = List.of(
            "Meunier", "Forgeron", "Tisserand", "Charron", "Tanneur", "Berger", "Potier",
            "du Gué", "du Moulin", "des Ormes", "de la Croisée", "du Pont-Vieux");

    /**
     * Humain des bas-fonds : un surnom, pas de nom de famille.
     */
    private static final List<String> GUTTER_NICKNAMES = List.of(
            "le Rat", "la Fouine", "Sans-Nom", "le Borgne", "Main-Leste",
            "le Corbeau", "la Cendre", "Deux-Doigts", "le Muet", "la Gouttière");

    /**
     * Humain mercenaire : sa compagnie.
     */
    private static final List<String> MERCENARY_COMPANIES = List.of(
            "des Lames-Grises", "du Loup-Noir", "des Cent-Lances", "de la Dernière Bannière",
            "des Fers-Rouges", "du Serment Brisé", "des Chiens de Guerre");

    /**
     * Maisons nobles de l'Empire de Veyrath (racine Veyr-).
     */
    private static final List<String> VEYRATH_HOUSES = List.of(
            "de Veyrasthe", "de Veyriane", "de Veyrhaël", "de Veyrellis");

    /**
     * Maisons nobles du Royaume de Draker (racine Drak-).
     */
    private static final List<String> DRAKER_HOUSES = List.of(
            "de Drakhiel", "de Draksoria", "de Drakaël", "de Drakmyrrhe");

    /**
     * Maisons nobles du Royaume de Vaelith (racine Vael-).
     */
    private static final List<String> VAELITH_HOUSES = List.of(
            "de Vaelisandre", "de Vaelorien", "de Vaelithar", "de Vaelunë");

    /**
     * Elfe : sa lignée de la cour de Sylvarenn.
     */
    private static final List<String> ELF_LINEAGES = List.of(
            "Sylvaren-Thal", "Aelwyn", "Ithrandel", "Vaerendil", "Lothaniel", "Mirethas", "Celanor");

    /**
     * Barbare du Nord : le prénom d'un parent (« fils de » / « fille de » ajouté dans le code).
     */
    private static final List<String> NORTH_PARENTS = List.of(
            "Hrolf", "Brannoc", "Ulvar", "Sigrun", "Torvald", "Eydis", "Kaelmar", "Halvor");

    /**
     * Barbare du Sud : son navire ou son équipage.
     */
    private static final List<String> SOUTH_CREWS = List.of(
            "du Corbeau-Noir", "de la Lame-d'Écume", "du Requin-Gris", "de la Veuve-Rouge",
            "du Grappin", "de l'Ocre-Marée", "de la Dent-de-Sel");

    /**
     * Nain : son ancêtre (« de la lignée de » ajouté dans le code).
     */
    private static final List<String> DWARF_ANCESTORS = List.of(
            "Borrek", "Durgan", "Thrain-Fer", "Kolvar", "Brandur", "Ostmar", "Gruhild");

    // --- Prénoms des ennemis (le joueur choisit le sien) : une liste pour les hommes, une pour les femmes ---

    private static final List<String> HUMAN_MALE_NAMES = List.of("Aldric", "Mathis", "Bertrand", "Gauvain", "Renaud", "Thibaut");
    private static final List<String> HUMAN_FEMALE_NAMES = List.of("Eloane", "Isaure", "Maëlle", "Aveline", "Mahaut", "Clémence");
    private static final List<String> ELF_MALE_NAMES = List.of("Elarion", "Thalanis", "Aerin", "Lysandre");
    private static final List<String> ELF_FEMALE_NAMES = List.of("Sylvaë", "Neriel", "Elowen", "Ithiel");
    private static final List<String> NORTH_MALE_NAMES = List.of("Bjorn", "Ulfgar", "Grimnar", "Haldor");
    private static final List<String> NORTH_FEMALE_NAMES = List.of("Ragna", "Hilda", "Solveig", "Astrid");
    private static final List<String> SOUTH_MALE_NAMES = List.of("Kaelo", "Tavi", "Rahim", "Oren");
    private static final List<String> SOUTH_FEMALE_NAMES = List.of("Mareva", "Yssa", "Naoru", "Lisha");
    private static final List<String> DWARF_MALE_NAMES = List.of("Dorin", "Balgrim", "Krom", "Thorek");
    private static final List<String> DWARF_FEMALE_NAMES = List.of("Helga", "Thora", "Brunhild", "Dagna");

    private final Random random;

    /**
     * Crée un générateur de noms.
     *
     * @param random le générateur de hasard ({@code new Random()} dans le jeu, une graine fixe dans les tests)
     */
    public NameGenerator(Random random) {
        this.random = random;
    }

    /**
     * Tire un nom au hasard dans une liste (chaque nom a la même chance).
     *
     * @param names la liste où piocher
     * @return un des noms de la liste
     */
    private String pick(List<String> names) {
        // Un indice au hasard entre 0 et size − 1 : un nom de la liste, chacun avec la même chance
        return names.get(random.nextInt(names.size()));
    }

    /**
     * Tire le prénom d'un ennemi, dans la liste de sa race et de son sexe
     * (une naine reçoit « Helga », jamais « Dorin »). Le joueur, lui, choisit son prénom.
     *
     * @param birth la naissance de l'ennemi : sa race et son sexe choisissent la liste
     * @return un prénom tiré au hasard dans la bonne liste
     * @throws IllegalArgumentException si la race n'est pas une des 5 races du jeu
     */
    public String randomFirstName(Birth birth) {
        boolean male = birth.gender() == Gender.MALE;
        Race race = birth.race();
        if (race instanceof Human) {
            return pick(male ? HUMAN_MALE_NAMES : HUMAN_FEMALE_NAMES);
        }
        if (race instanceof Dwarf) {
            return pick(male ? DWARF_MALE_NAMES : DWARF_FEMALE_NAMES);
        }
        if (race instanceof Elf) {
            return pick(male ? ELF_MALE_NAMES : ELF_FEMALE_NAMES);
        }
        if (race instanceof NorthBarbarian) {
            return pick(male ? NORTH_MALE_NAMES : NORTH_FEMALE_NAMES);
        }
        if (race instanceof SouthBarbarian) {
            return pick(male ? SOUTH_MALE_NAMES : SOUTH_FEMALE_NAMES);
        }
        throw new IllegalArgumentException("race inconnue");
    }

    /**
     * Construit le nom complet selon la race :
     * <ul>
     *     <li>humain : dépend de son origine (voir {@link #humanName}) ;</li>
     *     <li>nain : « Prénom de la lignée de Ancêtre » ;</li>
     *     <li>elfe : « Prénom Lignée » ;</li>
     *     <li>barbare du Nord : « Prénom fils de Parent » ou « Prénom fille de Parent » selon le sexe ;</li>
     *     <li>barbare du Sud : « Prénom Équipage ».</li>
     * </ul>
     *
     * @param firstName le prénom (choisi par le joueur, ou tiré pour un ennemi)
     * @param birth     la naissance : sa race et son sexe décident du nom
     * @return le nom complet, par exemple « Aldric de la lignée de Borrek »
     * @throws IllegalArgumentException si la race n'est pas une des 5 races du jeu
     */
    public String fullName(String firstName, Birth birth) {
        Race race = birth.race();
        if (race instanceof Human human) {
            return humanName(firstName, birth.gender(), human);
        }
        if (race instanceof Dwarf) {
            return firstName + " de la lignée de " + pick(DWARF_ANCESTORS);
        }
        if (race instanceof Elf) {
            return firstName + " " + pick(ELF_LINEAGES);
        }
        if (race instanceof NorthBarbarian) {
            String link = birth.gender() == Gender.MALE ? " fils de " : " fille de ";
            return firstName + link + pick(NORTH_PARENTS);
        }
        if (race instanceof SouthBarbarian) {
            return firstName + " " + pick(SOUTH_CREWS);
        }
        throw new IllegalArgumentException("race inconnue");
    }

    /**
     * Nom d'un humain selon son origine :
     * <ul>
     *     <li>civil : un métier ou un lieu (« Aldric Meunier ») ;</li>
     *     <li>bas-fonds : un surnom (« Aldric le Rat ») ;</li>
     *     <li>mercenaire : sa compagnie (« Aldric des Lames-Grises ») ;</li>
     *     <li>Église : « Frère » ou « Sœur » selon le sexe (« Frère Aldric de la Veille ») ;</li>
     *     <li>noble déchu : le nom de sa maison (voir {@link #nobleName}).</li>
     * </ul>
     *
     * @param firstName le prénom
     * @param gender    le sexe (seule l'Église s'en sert)
     * @param human     l'humain, pour son origine et son royaume
     * @return le nom complet de l'humain
     * @throws IllegalArgumentException si l'origine n'est pas connue
     */
    private String humanName(String firstName, Gender gender, Human human) {
        switch (human.getOrigin()) {
            case COMMONER:
                return firstName + " " + pick(COMMONER_NAMES);
            case GUTTER:
                return firstName + " " + pick(GUTTER_NICKNAMES);
            case MERCENARY:
                return firstName + " " + pick(MERCENARY_COMPANIES);
            case CHURCH:
                String title = gender == Gender.MALE ? "Frère " : "Sœur ";
                return title + firstName + " de la Veille";
            case FALLEN_NOBLE:
                return firstName + " " + nobleName(human);
        }
        throw new IllegalArgumentException("origine inconnue");
    }

    /**
     * Nom de maison d'un noble déchu, selon son royaume.
     * Une lignée pure porte le nom du royaume lui-même (« de Veyrath ») ;
     * les autres nobles portent une maison mineure tirée au hasard (« de Veyriane »).
     *
     * @param human le noble déchu
     * @return son nom de maison
     * @throws IllegalArgumentException si le royaume n'est pas connu
     */
    private String nobleName(Human human) {
        if (human.getKingdom() == Kingdom.VEYRATH) {
            return human.isPureLineage() ? "de Veyrath" : pick(VEYRATH_HOUSES);
        }
        if (human.getKingdom() == Kingdom.DRAKER) {
            return human.isPureLineage() ? "de Draker" : pick(DRAKER_HOUSES);
        }
        if (human.getKingdom() == Kingdom.VAELITH) {
            return human.isPureLineage() ? "de Vaelith" : pick(VAELITH_HOUSES);
        }
        throw new IllegalArgumentException("royaume inconnu");
    }
}
