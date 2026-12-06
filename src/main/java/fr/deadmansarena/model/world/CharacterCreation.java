package fr.deadmansarena.model.world;

import fr.deadmansarena.model.being.Gender;
import fr.deadmansarena.model.being.Player;

import java.util.Random;

/**
 * La logique de l'écran de création de personnage, sans libGDX (testable en JUnit).
 * <ul>
 *   <li>la race et les stats sont tirées au sort dès le début : le joueur ne les choisit pas ;</li>
 *   <li>le joueur choisit son prénom et son sexe (le sexe tiré ne sert que de proposition de départ) ;</li>
 *   <li>la spécialisation n'est pas choisie ici, mais plus tard à l'armurerie.</li>
 * </ul>
 */
public class CharacterCreation {
    private final Birth birth;
    private final NameGenerator names;

    /**
     * Tire la naissance du futur joueur.
     *
     * @param random le hasard : {@code new Random()} en jeu, {@code new Random(42)} en test pour un tirage toujours identique
     */
    public CharacterCreation(Random random) {
        BirthGenerator generator = new BirthGenerator(random);
        this.birth = generator.rollBirth();
        this.names = new NameGenerator(random);
    }

    /**
     * La naissance tirée, que l'écran affiche (race, sexe proposé, stats).
     *
     * @return la naissance tirée, que l'écran affiche (race, sexe proposé, stats)
     */
    public Birth getBirth() {
        return birth;
    }

    /**
     * Dit si la validation est possible.
     *
     * @param firstName le prénom tapé par le joueur
     * @return {@code true} si le prénom n'est pas vide (des espaces seuls ne comptent pas)
     */
    public boolean canCreate(String firstName) {
        return !firstName.isBlank();
    }

    /**
     * Fabrique le joueur, sans spécialisation : même race et mêmes stats que la naissance tirée,
     * mais avec le sexe choisi. Le nom de famille dépend de ce sexe (« fils de » / « fille de », « Frère » / « Sœur »).
     *
     * @param firstName le prénom tapé par le joueur (les espaces autour sont retirés)
     * @param gender    le sexe choisi par le joueur
     * @return le joueur, prêt pour l'aventure
     * @throws IllegalArgumentException si le prénom est vide (on échoue tôt plutôt que de créer un joueur sans nom)
     */
    public Player create(String firstName, Gender gender) {
        if (!canCreate(firstName)) {
            throw new IllegalArgumentException("Le prénom ne peut pas être vide");
        }
        Birth chosen = new Birth(birth.race(), gender, birth.stats());
        return new Player(names.fullName(firstName.trim(), chosen), chosen);
    }
}
