package fr.deadmansarena.model.combat;

import fr.deadmansarena.model.stat.StatType;

public class Spell implements Action {
    private static final int COST = 6;

    @Override
    public ActionResult execute(Fighter caster, Fighter target) {
        if (!caster.isAlive() || !target.isAlive()) {
            return new ActionResult(ActionResult.Type.DAMAGE, caster, target, 0);
        }
        if (!caster.spendResource(StatType.MANA, COST)) {
            return new ActionResult(ActionResult.Type.DAMAGE, caster, target, 0);
        }

        int manaValue = caster.getBeing().getStats().get(StatType.MANA);

        int damage = 2 + 3 * manaValue;

        target.getBeing().takeDamage(damage);

        return new ActionResult(ActionResult.Type.DAMAGE, caster, target, damage);
    }
}
