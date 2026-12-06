package fr.deadmansarena.model.combat;

/**
 * permet de définir si le personnage se defend ou pas
 */
public class Defend implements Action {
    /**
     * permet l'execution
     *
     * @param caster celui qui doit se défendre
     * @param target celui qui ne se défend pas
     */
    @Override
    public ActionResult execute(Fighter caster, Fighter target) {
        if (caster == null) {
            throw new IllegalArgumentException("caster must not be null");
        }
        if (!caster.isAlive()) {
            return new ActionResult(ActionResult.Type.DEFEND, caster, caster, 0);
        }
        caster.setDefending(true);
        return new ActionResult(ActionResult.Type.DEFEND, caster, caster, 0);
    }
}