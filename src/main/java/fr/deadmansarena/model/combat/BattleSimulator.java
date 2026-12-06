package fr.deadmansarena.model.combat;

/**
 * Simule un combat complet en faisant choisir une action à l'IA de chaque équipe.
 */
public class BattleSimulator {

    /**
     * Joue le combat jusqu'à la victoire d'une équipe ou jusqu'à la limite d'actions.
     * Chaque action exécutée par un combattant compte pour un tour dans {@code maxTurns}.
     * Si la limite est atteinte, le combat reste dans son état courant et son résultat
     * est {@link Battle.Outcome#ONGOING} tant qu'aucune équipe n'a gagné.
     *
     * @param battle le combat à simuler
     * @param alliesStrategy stratégie des alliés
     * @param enemiesStrategy stratégie des ennemis
     * @param maxTurns nombre maximal d'actions à exécuter
     * @return l'issue du combat, éventuellement {@code ONGOING} si la limite est atteinte
     * @throws IllegalArgumentException si un argument est invalide ou si {@code maxTurns} est négatif
     * @throws IllegalStateException si une stratégie renvoie une décision invalide
     */
    public Battle.Outcome play(Battle battle, AiStrategy alliesStrategy,
                               AiStrategy enemiesStrategy, int maxTurns) {
        if (battle == null) {
            throw new IllegalArgumentException("battle must not be null");
        }
        if (alliesStrategy == null) {
            throw new IllegalArgumentException("alliesStrategy must not be null");
        }
        if (enemiesStrategy == null) {
            throw new IllegalArgumentException("enemiesStrategy must not be null");
        }
        if (maxTurns < 0) {
            throw new IllegalArgumentException("maxTurns must not be negative");
        }

        int turns = 0;
        while (!battle.isOver() && turns < maxTurns) {
            Fighter current = battle.getCurrentFighter();
            AiStrategy strategy = battle.getAllies().contains(current)
                    ? alliesStrategy
                    : enemiesStrategy;

            Decision decision = strategy.chooseAction(current, battle);
            validateDecision(battle, decision);
            decision.action().execute(current, decision.target());

            turns++;
            if (!battle.isOver()) {
                battle.nextTurn();
            }
        }
        return battle.getOutcome();
    }

    private void validateDecision(Battle battle, Decision decision) {
        if (decision == null) {
            throw new IllegalStateException("AI strategy returned no decision");
        }
        if (decision.action() == null) {
            throw new IllegalStateException("AI strategy returned no action");
        }
        Fighter target = decision.target();
        if (target == null) {
            throw new IllegalStateException("AI strategy returned no target");
        }
        boolean belongsToBattle = battle.getAllies().contains(target)
                || battle.getEnemies().contains(target);
        if (!belongsToBattle) {
            throw new IllegalStateException("AI strategy selected a target outside this battle");
        }
        if (!target.isAlive()) {
            throw new IllegalStateException("AI strategy selected a dead target");
        }
    }
}
