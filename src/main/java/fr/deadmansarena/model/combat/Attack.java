package fr.deadmansarena.model.combat;

import fr.deadmansarena.model.being.Being;
import java.util.Random;
import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.world.WorldRules;

/**
 * Une attaque est un coup physique,
 * la cible peut l’esquiver.
 * Les dégâts dépendront de la Force de l’attaquant et de l’Endurance de la cible
 */
public class Attack implements Action {
    private final Random random;

    /** Crée une attaque avec un hasard normal. */
    public Attack() {
        this(new Random());
    }

    /**
     * Un deuxième constructeur existe pour donner une chance à l'attaque
     * @param random est un générateur de nombres aléatoires
     */
    public Attack(Random random) {
        this.random = java.util.Objects.requireNonNull(random, "random must not be null");
    }

    /**
     * execute l'action d'attaquer
     * @param caster le lanceur de l'action
     * @param target celui qui est visé par l'action
     */
    @Override
    public ActionResult execute(Fighter caster, Fighter target) {
        if (caster == null || target == null) {
            throw new IllegalArgumentException("caster and target must not be null");
        }
        if (!caster.isAlive() || !target.isAlive()) {
            return new ActionResult(ActionResult.Type.DAMAGE, caster, target, 0);
        }
        if (isDodged(target.getBeing())) {
            return new ActionResult(ActionResult.Type.DODGE, caster, target, 0);
        }
        int damage = computeDamage(caster.getBeing(), target.getBeing());
        if (target.isDefending()) {
            damage = Math.max(WorldRules.MIN_DAMAGE, damage / 2);
        }
        int hpBefore = target.getBeing().getHp();
        target.getBeing().takeDamage(damage);
        int actualDamage = hpBefore - target.getBeing().getHp();
        return new ActionResult(ActionResult.Type.DAMAGE, caster, target, actualDamage);
    }

    /**
     * sert à calculer les dégats que va prendre la cible suite à une attaque
     * @param caster le lanceur de l'attaque
     * @param target celui qui reçoit l'attaque
     * @return
     */
    public int computeDamage(Being caster, Being target) {
        int raw = WorldRules.physicalDamage(caster.getStats().get(StatType.STRENGTH)); // dégâts bruts : Force de l'attaquant
        double reduction = WorldRules.damageReduction(target.getStats().get(StatType.ENDURANCE)); // part évitée : Endurance de la cible
        int damage = (int) Math.round(raw * (1 - reduction)); // dégâts bruts réduits, arrondis
        return Math.max(WorldRules.MIN_DAMAGE, damage);  // jamais moins que le minimum de WorldRules
    }

    /**
     * sert calculer la chance d'éviter l'attaque
     * @param target la cible visé par l'attaque
     * @return la chance d'esquivé l'attaque
     */
    public boolean isDodged(Being target) {
        double chance = WorldRules.dodgeChance(target.getStats().get(StatType.AGILITY));
        return random.nextDouble() < chance;
    }


}

