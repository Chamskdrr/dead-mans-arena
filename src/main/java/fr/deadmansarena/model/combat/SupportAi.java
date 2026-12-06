package fr.deadmansarena.model.combat;

import java.util.List;

/**
 * L'IA des compagnons du joueur, dans cet ordre :
 * <ol>
 *   <li>s'il a de quoi soigner et qu'un coéquipier (ou lui-même) est sous la moitié de ses PV, il soigne
 *   le plus blessé ;</li>
 *   <li>sinon, s'il est lui-même sous le quart de ses PV, il se met en garde ;</li>
 *   <li>sinon, il attaque l'ennemi le plus faible pour le faire tomber vite.</li>
 * </ol>
 */
public class SupportAi implements AiStrategy {
    private static final double HEAL_BELOW = 0.5;
    private static final double DEFEND_BELOW = 0.25;

    private final AiStrategy attackStrategy = new AggressiveAi();

    @Override
    public Decision chooseAction(Fighter self, Battle battle) {
        if (Heal.canCast(self)) {
            Fighter mostWounded = mostWoundedTeammate(self, battle);
            if (mostWounded != null && ratio(mostWounded) < HEAL_BELOW) {
                return new Decision(new Heal(), mostWounded);
            }
        }
        if (ratio(self) < DEFEND_BELOW) {
            return new Decision(new Defend(), self);
        }
        return attackStrategy.chooseAction(self, battle);
    }

    private static Fighter mostWoundedTeammate(Fighter self, Battle battle) {
        List<Fighter> team = battle.getAllies().contains(self) ? battle.getAllies() : battle.getEnemies();
        Fighter mostWounded = null;
        for (Fighter fighter : team) {
            if (fighter.isAlive() && (mostWounded == null || ratio(fighter) < ratio(mostWounded))) {
                mostWounded = fighter;
            }
        }
        return mostWounded;
    }

    private static double ratio(Fighter fighter) {
        return (double) fighter.getBeing().getHp() / fighter.getBeing().getMaxHp();
    }
}
