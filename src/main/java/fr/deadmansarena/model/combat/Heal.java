package fr.deadmansarena.model.combat;

import fr.deadmansarena.model.race.Elf;
import fr.deadmansarena.model.stat.StatType;

/**
 * Action permettant à un combattant de soigner une cible.
 */
public class Heal implements Action {

    /** Coût du soin en points de ressource. */
    public static final int COST = 3;

    /**
     * Indique si un combattant a de quoi lancer un soin : la Forêt pour un elfe, le Sacré pour les autres.
     *
     * @param caster le combattant
     * @return vrai s'il lui reste au moins {@link #COST} points de cette ressource
     */
    public static boolean canCast(Fighter caster) {
        StatType resource = caster.getBeing().getRace() instanceof Elf ? StatType.FOREST : StatType.HOLY;
        return caster.getResource(resource) >= COST;
    }

    /**
     * Exécute le soin.
     *
     * @param caster le combattant qui soigne
     * @param target le combattant qui reçoit le soin
     */
    @Override
    public ActionResult execute(Fighter caster, Fighter target) {
        if (!caster.isAlive() || !target.isAlive()) {
            return new ActionResult(ActionResult.Type.HEAL, caster, target, 0);
        }
        if (target.getBeing().getHp() >= target.getBeing().getMaxHp()) {
            return new ActionResult(ActionResult.Type.HEAL, caster, target, 0);
        }

        // Un Elf utilise FOREST, les autres utilisent HOLY.
        StatType resource =
                caster.getBeing().getRace() instanceof Elf
                        ? StatType.FOREST
                        : StatType.HOLY;

        // Utilise la méthode spendResource() de Fighter.
        if (!caster.spendResource(resource, COST)) {
            return new ActionResult(ActionResult.Type.HEAL, caster, target, 0);
        }

        int giftValue = caster.getBeing().getStats().get(resource);

        int healing = COST + 2 * giftValue;

        int hpBefore = target.getBeing().getHp();

        target.getBeing().heal(healing);

        int hpRecover = target.getBeing().getHp() - hpBefore;

        return new ActionResult(ActionResult.Type.HEAL, caster, target, hpRecover);
    }
}