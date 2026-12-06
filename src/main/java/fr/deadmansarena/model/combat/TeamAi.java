package fr.deadmansarena.model.combat;

import java.util.Objects;

/**
 * Donne une stratégie différente à chaque camp : le contrôleur du combat n'en accepte qu'une, celle-ci
 * choisit selon que le combattant qui joue est un allié du joueur ou un ennemi.
 */
public class TeamAi implements AiStrategy {
    private final AiStrategy allies;
    private final AiStrategy enemies;

    /**
     * @param allies  la stratégie des compagnons du joueur
     * @param enemies la stratégie de leurs adversaires
     */
    public TeamAi(AiStrategy allies, AiStrategy enemies) {
        this.allies = Objects.requireNonNull(allies, "allies must not be null");
        this.enemies = Objects.requireNonNull(enemies, "enemies must not be null");
    }

    @Override
    public Decision chooseAction(Fighter self, Battle battle) {
        return battle.getAllies().contains(self) ? allies.chooseAction(self, battle)
                : enemies.chooseAction(self, battle);
    }
}
