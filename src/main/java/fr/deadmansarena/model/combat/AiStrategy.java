package fr.deadmansarena.model.combat;

/**
 * représente le comportement de l'IA
 */
public interface AiStrategy {

    /**
     * représente le choix que va effectuer l'IA
     *
     * @param self represente l'IA qui doit jouer
     * @param battle designe le combat qui se déroule
     * @return le choix de l’IA : l’action à jouer et sa cible
     */
    public Decision chooseAction(Fighter self, Battle battle);
}