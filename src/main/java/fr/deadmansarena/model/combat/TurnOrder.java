package fr.deadmansarena.model.combat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Gère l'ordre de passage des combattants.
 */
public class TurnOrder {

    private final List<Fighter> fighters;

    public TurnOrder(List<Fighter> fighters) {
        this.fighters = new ArrayList<>(fighters);
        sort();
    }

    /**
     * Classe les combattants par agilité décroissante.
     * En cas d'égalité, l'IA passe en premier.
     */
    public void sort() {
        fighters.sort(
            Comparator
                .comparingInt(Fighter::getAgility)
                .reversed()
                .thenComparing(
                    Fighter::isAI,
                    Comparator.reverseOrder()
                )
        );
    }

    /**
     * Retourne le combattant à une position donnée.
     */
    public Fighter getFighterAt(int index) {
        return fighters.get(index);
    }

    /**
     * Retourne la liste des combattants dans l'ordre.
     */
    public List<Fighter> getFighters() {
        return List.copyOf(fighters);
    }

    /**
     * Retourne le nombre de combattants.
     */
    public int size() {
        return fighters.size();
    }
}