package fr.deadmansarena.model.combat;

/**
 * Fait avancer un combat tour par tour quand le joueur affronte une IA.
 * Le joueur choisit ses actions et la stratégie choisit celles des combattants contrôlés
 * par l'IA. Le contrôleur vérifie les choix avant de les exécuter.
 */
public class BattleController {

    private final Battle battle;
    private final AiStrategy aiStrategy;

    /**
     * Crée le contrôleur d'un combat.
     *
     * @param battle le combat à faire avancer
     * @param aiStrategy la stratégie utilisée par les combattants contrôlés par l'IA
     * @throws IllegalArgumentException si un argument est {@code null}
     */
    public BattleController(Battle battle, AiStrategy aiStrategy) {
        if (battle == null) {
            throw new IllegalArgumentException("battle must not be null");
        }
        if (aiStrategy == null) {
            throw new IllegalArgumentException("aiStrategy must not be null");
        }
        this.battle = battle;
        this.aiStrategy = aiStrategy;
    }

    /** @return le combat contrôlé */
    public Battle getBattle() {
        return battle;
    }

    /**
     * @return {@code true} si le combat n'est pas terminé et si le combattant courant
     * n'est pas contrôlé par l'IA
     */
    public boolean isPlayerTurn() {
        return !battle.isOver() && !battle.getCurrentFighter().isAI();
    }

    /**
     * @return {@code true} si le combat n'est pas terminé et si le combattant courant
     * est contrôlé par l'IA
     */
    public boolean isAiTurn() {
        return !battle.isOver() && battle.getCurrentFighter().isAI();
    }

    /**
     * Exécute l'action choisie par le joueur, puis passe au combattant suivant.
     * Une cible alliée ou le lanceur lui-même reste autorisé : certaines actions futures,
     * comme les soins et la défense, en auront besoin.
     *
     * @param action l'action choisie par le joueur
     * @param target le combattant ciblé
     * @throws IllegalStateException si ce n'est pas le tour du joueur
     * @throws IllegalArgumentException si l'action ou la cible est invalide
     */
    public ActionResult playerAct(Action action, Fighter target) {
        if (!isPlayerTurn()) {
            throw new IllegalStateException("it is not the player's turn");
        }

        validatePlayerChoice(action, target);

        Fighter current = battle.getCurrentFighter();
        ActionResult result = action.execute(current, target);

        endTurn();

        return result;
    }

    /**
     * Fait jouer le combattant contrôlé par l'IA.
     *
     * @return la décision choisie, afin que l'écran puisse animer l'action
     * @throws IllegalStateException si ce n'est pas le tour d'une IA ou si sa stratégie
     * renvoie une décision invalide
     */
    public ActionResult aiAct() {
        if (!isAiTurn()) {
            throw new IllegalStateException("it is not an AI's turn");
        }

        Fighter current = battle.getCurrentFighter();
        Decision decision = aiStrategy.chooseAction(current, battle);

        validateAiDecision(decision);

        ActionResult result = decision.action().execute(
                current,
                decision.target()
        );

        endTurn();

        return result;
    }

    private void validatePlayerChoice(Action action, Fighter target) {
        if (action == null) {
            throw new IllegalArgumentException("action must not be null");
        }
        if (target == null) {
            throw new IllegalArgumentException("target must not be null");
        }
        if (!belongsToBattle(target)) {
            throw new IllegalArgumentException("target does not belong to this battle");
        }
        if (!target.isAlive()) {
            throw new IllegalArgumentException("target is not alive");
        }
    }

    private void validateAiDecision(Decision decision) {
        if (decision == null) {
            throw new IllegalStateException("AI strategy returned no decision");
        }
        if (decision.action() == null) {
            throw new IllegalStateException("AI strategy returned no action");
        }
        if (decision.target() == null) {
            throw new IllegalStateException("AI strategy returned no target");
        }
        if (!belongsToBattle(decision.target())) {
            throw new IllegalStateException("AI strategy selected a target outside this battle");
        }
        if (!decision.target().isAlive()) {
            throw new IllegalStateException("AI strategy selected a dead target");
        }
    }

    private boolean belongsToBattle(Fighter fighter) {
        return battle.getAllies().contains(fighter) || battle.getEnemies().contains(fighter);
    }

    /** Passe au combattant suivant uniquement si le combat continue. */
    private void endTurn() {
        if (!battle.isOver()) {
            battle.nextTurn();
        }
    }
}
