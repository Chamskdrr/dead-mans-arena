package fr.deadmansarena.model.combat;

import fr.deadmansarena.model.being.Being;   // Being

/**
 * représente la défense d'une IA
 */
public class DefensiveAi implements AiStrategy {

    /** Part des PV maximum en dessous de laquelle l'IA se défend. */
    private static final double LOW_HP_RATIO = 0.3;

    private final AiStrategy attackStrategy = new AggressiveAi();

    /**
     * L'IA va choisir si elle doit se défendre ou pas
     *
     * @param self représente l'IA
     * @param battle représente le combat qui se déroule
     * @return si l'IA doit se défendre ou non
     */
    @Override
    public Decision chooseAction(Fighter self, Battle battle) {
        Being being = self.getBeing();
        if (being.getHp() < LOW_HP_RATIO * being.getMaxHp()) {
            return new Decision(new Defend(), self);
        }
        return attackStrategy.chooseAction(self, battle);
    }
}