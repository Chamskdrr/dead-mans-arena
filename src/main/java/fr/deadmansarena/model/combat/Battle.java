package fr.deadmansarena.model.combat;

import java.util.ArrayList;
import java.util.List;
import fr.deadmansarena.model.combat.Fighter;

/**
 * Un combat entre deux équipes, tour par tour.
 * Les combattants jouent dans l'ordre de {@link TurnOrder} (Agilité décroissante, l'IA d'abord à égalité).
 * Les morts sont sautés. Le combat se termine quand une équipe n'a plus aucun combattant en vie.
 * <p>
 * {@code Battle} ne décide pas de ce que fait un combattant : il dit seulement à qui c'est le tour
 * et si le combat est fini. Les actions (attaque, défense…) appliquent leurs effets sur les êtres,
 * et {@code Battle} relit ensuite leur état.
 */
public class Battle {

    /** Où en est le combat. */
    public enum Outcome {
        /** Les deux équipes ont encore au moins un combattant en vie. */
        ONGOING,
        /** L'équipe des alliés a gagné. */
        ALLIES_WIN,
        /** L'équipe des ennemis a gagné. */
        ENEMIES_WIN,
        /** Les deux équipes sont tombées en même temps. */
        DRAW
    }

    private final List<Fighter> allies;
    private final List<Fighter> enemies;
    private final TurnOrder turnOrder;
    private int currentIndex;
    private int round = 1;

    /**
     * Prépare un combat. Le premier à jouer est le plus rapide encore en vie.
     *
     * @param allies  l'équipe des alliés (le joueur et ses compagnons), au moins un combattant
     * @param enemies l'équipe des ennemis, au moins un combattant
     * @throws IllegalArgumentException si une équipe est vide, contient {@code null},
     *                                  ou si un combattant est dans les deux équipes
     */
    public Battle(List<Fighter> allies, List<Fighter> enemies) {
        checkTeam(allies, "allies");
        checkTeam(enemies, "enemies");
        for (Fighter fighter : allies) {
            if (enemies.contains(fighter)) {
                throw new IllegalArgumentException("a fighter cannot be in both teams: " + fighter.getName());
            }
        }
        this.allies = List.copyOf(allies);
        this.enemies = List.copyOf(enemies);

        List<Fighter> everyone = new ArrayList<>(this.allies);
        everyone.addAll(this.enemies);
        for (Fighter fighter : everyone) {
            fighter.restoreResources();
        }
        this.turnOrder = new TurnOrder(everyone);

        // Premier combattant en vie, dans l'ordre de passage.
        while (currentIndex < turnOrder.size() - 1 && !turnOrder.getFighterAt(currentIndex).isAlive()) {
            currentIndex++;
        }
    }

    private static void checkTeam(List<Fighter> team, String label) {
        if (team == null || team.isEmpty()) {
            throw new IllegalArgumentException(label + " must have at least one fighter");
        }
        for (Fighter fighter : team) {
            // Pas de contains(null) : une liste immuable (List.of) lève une NullPointerException.
            if (fighter == null) {
                throw new IllegalArgumentException(label + " must not contain null");
            }
        }
    }

    // --- Équipes ---

    /** @return les alliés (liste en lecture seule) */
    public List<Fighter> getAllies() {
        return allies;
    }

    /** @return les ennemis (liste en lecture seule) */
    public List<Fighter> getEnemies() {
        return enemies;
    }

    /** @return l'ordre de passage de tous les combattants */
    public TurnOrder getTurnOrder() {
        return turnOrder;
    }

    /**
     * Les adversaires encore en vie d'un combattant : les cibles possibles de ses attaques.
     *
     * @param fighter un combattant de ce combat
     * @return les combattants vivants de l'autre équipe, dans l'ordre de passage
     * @throws IllegalArgumentException si ce combattant n'est dans aucune des deux équipes
     */
    public List<Fighter> getLivingOpponentsOf(Fighter fighter) {
        List<Fighter> opposite;
        if (allies.contains(fighter)) {
            opposite = enemies;
        } else if (enemies.contains(fighter)) {
            opposite = allies;
        } else {
            throw new IllegalArgumentException("fighter is not in this battle");
        }
        List<Fighter> targets = new ArrayList<>();
        for (Fighter candidate : turnOrder.getFighters()) {
            if (opposite.contains(candidate) && candidate.isAlive()) {
                targets.add(candidate);
            }
        }
        return targets;
    }

    // --- Tours ---

    /**
     * @return le combattant dont c'est le tour
     * @throws IllegalStateException si le combat est terminé
     */
    public Fighter getCurrentFighter() {
        if (isOver()) {
            throw new IllegalStateException("the battle is over");
        }
        return turnOrder.getFighterAt(currentIndex);
    }

    /** @return le numéro du tour de table en cours (1 au début, +1 quand tout le monde a joué) */
    public int getRound() {
        return round;
    }

    /**
     * Passe au combattant suivant en vie. Les morts sont sautés.
     * À appeler quand le combattant courant a fini son action, et si le combat n'est pas terminé.
     *
     * @throws IllegalStateException si le combat est terminé
     */
    public void nextTurn() {
        if (isOver()) {
            throw new IllegalStateException("the battle is over");
        }
        do {
            currentIndex++;
            if (currentIndex == turnOrder.size()) {
                currentIndex = 0;
                round++;
            }
        } while (!turnOrder.getFighterAt(currentIndex).isAlive());
        turnOrder.getFighterAt(currentIndex).setDefending(false);
    }

    // --- Fin du combat ---

    /** @return l'état du combat, recalculé à chaque appel d'après les PV des combattants */
    public Outcome getOutcome() {
        boolean alliesAlive = hasLivingFighter(allies);
        boolean enemiesAlive = hasLivingFighter(enemies);
        if (alliesAlive && enemiesAlive) {
            return Outcome.ONGOING;
        }
        if (alliesAlive) {
            return Outcome.ALLIES_WIN;
        }
        if (enemiesAlive) {
            return Outcome.ENEMIES_WIN;
        }
        return Outcome.DRAW;
    }

    /** @return {@code true} si une équipe (ou les deux) n'a plus personne en vie */
    public boolean isOver() {
        return getOutcome() != Outcome.ONGOING;
    }

    private static boolean hasLivingFighter(List<Fighter> team) {
        for (Fighter fighter : team) {
            if (fighter.isAlive()) {
                return true;
            }
        }
        return false;
    }
}