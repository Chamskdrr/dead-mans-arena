package fr.deadmansarena.model.combat;

/**
 * Décrit ce qui s'est passé quand une action a été exécutée, pour que l'écran puisse l'animer
 * (coup porté, chiffre de dégâts flottant, « Esquivé ! », bouclier de défense…).
 *
 * @param type ce qui s'est passé : des dégâts, une esquive ou une mise en défense
 * @param caster le combattant qui a agi
 * @param target le combattant visé par l'action (pour une mise en défense, c'est le lanceur lui-même)
 * @param amount le nombre de PV retirés (DAMAGE) ou récupérés (HEAL) ;
 *                0 lorsqu'aucun effet n'a été appliqué
 */
public record ActionResult(Type type, Fighter caster, Fighter target, int amount) {

    /** Ce qui s'est passé pendant l'action. */
    public enum Type {
        /** La cible a subi des dégâts. */
        DAMAGE,
        /** La cible a esquivé le coup : aucun PV perdu. */
        DODGE,
        /** Le lanceur s'est mis en défense : les dégâts qu'il subira seront réduits jusqu'à son prochain tour. */
        DEFEND,
        HEAL
    }
}