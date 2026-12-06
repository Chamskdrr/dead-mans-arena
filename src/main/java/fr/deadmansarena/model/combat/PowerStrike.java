package fr.deadmansarena.model.combat;
import fr.deadmansarena.model.stat.StatType;

public class PowerStrike implements Action{
    private static final int COST = 4;

    @Override
    public ActionResult execute(Fighter caster, Fighter target) {
        if (!caster.isAlive() || !target.isAlive()) {
            return new ActionResult(ActionResult.Type.DAMAGE, caster, target, 0);
        }
        int aura = caster.getBeing().getStats().get(StatType.AURA);
        int holy = caster.getBeing().getStats().get(StatType.HOLY);
        int forest = caster.getBeing().getStats().get(StatType.FOREST);

        int maximum = Math.max(aura, holy);
        int max2 = Math.max(maximum,forest);

        StatType resource;
        if (max2 == aura) {
            resource = StatType.AURA;
        } else if (max2 == holy) {
            resource = StatType.HOLY;
        } else {
            resource = StatType.FOREST;
        }

        if (!caster.spendResource(resource, COST)) {
            return new ActionResult(ActionResult.Type.DAMAGE, caster, target, 0);
        }

        int strength = caster.getBeing().getStats().get(StatType.STRENGTH);

        int value = caster.getBeing().getStats().get(resource);

        int damage = 2+2*strength+2*value;

        target.getBeing().takeDamage(damage);

        return new ActionResult(ActionResult.Type.DAMAGE, caster, target, damage);

    }
}
