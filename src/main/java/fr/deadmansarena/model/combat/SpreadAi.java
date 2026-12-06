package fr.deadmansarena.model.combat;

import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * L'IA des gladiateurs : elle attaque un adversaire au hasard au lieu de s'acharner sur le plus faible,
 * pour que toute l'équipe adverse ne tombe pas sur la même cible. Un adversaire presque mort (moins de 30 %
 * de ses PV) est visé environ trois fois moins souvent : il peut encore être achevé, mais rarement.
 */
public class SpreadAi implements AiStrategy {
    private static final double LOW_HP_RATIO = 0.3;
    private static final double LOW_HP_WEIGHT = 0.35;

    private final Random random;

    /**
     * @param random le hasard du choix des cibles (et des esquives de l'attaque)
     */
    public SpreadAi(Random random) {
        this.random = Objects.requireNonNull(random, "random must not be null");
    }

    @Override
    public Decision chooseAction(Fighter self, Battle battle) {
        List<Fighter> targets = battle.getLivingOpponentsOf(self);
        double total = 0;
        for (Fighter target : targets) {
            total += weight(target);
        }
        double roll = random.nextDouble() * total;
        for (Fighter target : targets) {
            roll -= weight(target);
            if (roll < 0) {
                return new Decision(new Attack(random), target);
            }
        }
        return new Decision(new Attack(random), targets.get(targets.size() - 1));
    }

    private static double weight(Fighter target) {
        double ratio = (double) target.getBeing().getHp() / target.getBeing().getMaxHp();
        return ratio < LOW_HP_RATIO ? LOW_HP_WEIGHT : 1;
    }
}
