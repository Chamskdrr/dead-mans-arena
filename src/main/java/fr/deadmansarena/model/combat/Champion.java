package fr.deadmansarena.model.combat;

import fr.deadmansarena.model.being.Being;
import fr.deadmansarena.model.being.Gender;
import fr.deadmansarena.model.race.Human;
import fr.deadmansarena.model.race.HumanOrigin;
import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.stat.Stats;

/**
 * Le Champion du Syndicat, boss de l'arène. Il ne naît pas au hasard : ses stats sont fixes et bien
 * au-dessus de celles d'un être ordinaire (environ 2,3 fois les PV d'un combattant moyen).
 */
public class Champion extends Being {
    /** Le nom affiché du Champion. */
    public static final String NAME = "Le Champion du Syndicat";

    /** Crée le Champion avec ses stats de boss. */
    public Champion() {
        super(NAME, Gender.MALE, new Human(HumanOrigin.COMMONER), bossStats());
    }

    private static Stats bossStats() {
        Stats stats = new Stats();
        stats.set(StatType.STRENGTH, 10);
        stats.set(StatType.VITALITY, 20);
        stats.set(StatType.ENDURANCE, 10);
        stats.set(StatType.AGILITY, 5);
        return stats;
    }
}
