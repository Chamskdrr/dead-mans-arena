package fr.deadmansarena.model.combat;

/**
 * sert à exécuter tous types d'actions effectuées: attaque defense magie...
 */
public interface Action {
    /**
     * la méthode va pouvoir apllique l'effet de l'action sur la cible
     * @param caster le lanceur de l'action
     * @param target celui qui est visé par l'action
     */
    public ActionResult execute(Fighter caster, Fighter target);
}
