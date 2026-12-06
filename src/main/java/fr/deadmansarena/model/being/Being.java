package fr.deadmansarena.model.being;

import fr.deadmansarena.model.race.Race;
import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.stat.Stats;
import fr.deadmansarena.model.world.WorldRules;

/**
 * Un être de Pandragon : le joueur ou un ennemi de l'arène.
 * Il a un nom, un sexe, une race, une fiche de stats et des points de vie (PV).
 * Abstrait : on crée toujours un joueur ou un combattant, jamais un « être » tout court.
 */
public abstract class Being {
    private final String name;
    private final Gender gender;
    private final Race race;
    private final Stats stats;
    /**
     * PV actuels : entre 0 (mort) et {@link #getMaxHp()}.
     */
    private int hp;

    /**
     * Crée un être avec tous ses PV. Ses stats sont tirées avant, par le générateur de naissance.
     *
     * @param name   son nom complet (par exemple « Aldric de Veyrasthe »)
     * @param gender son sexe
     * @param race   sa race
     * @param stats  sa fiche de stats
     */
    protected Being(String name, Gender gender, Race race, Stats stats) {
        this.name = name;
        this.gender = gender;
        this.race = race;
        this.stats = stats;
        this.hp = getMaxHp();
    }

    /**
     * Le nom complet de l'être.
     *
     * @return son nom complet
     */
    public String getName() {
        return name;
    }

    /**
     * Le sexe de l'être.
     *
     * @return son sexe
     */
    public Gender getGender() {
        return gender;
    }

    /**
     * La race de l'être.
     *
     * @return sa race
     */
    public Race getRace() {
        return race;
    }

    /**
     * La fiche de stats de l'être.
     *
     * @return sa fiche de stats
     */
    public Stats getStats() {
        return stats;
    }

    /**
     * PV max = 40 + 6 × Vitalité (70 pour une Vitalité de 5), formule réglée dans {@link WorldRules#maxHp(int)}.
     * Calculé à chaque fois : si la Vitalité est entraînée, le max monte tout seul.
     *
     * @return ses PV maximum
     */
    public int getMaxHp() {
        return WorldRules.maxHp(stats.get(StatType.VITALITY));
    }

    /**
     * Les points de vie actuels de l'être.
     *
     * @return ses PV actuels
     */
    public int getHp() {
        return hp;
    }

    /**
     * Retire des PV. Les PV ne descendent jamais sous 0.
     *
     * @param amount les dégâts reçus
     */
    public void takeDamage(int amount) {
        // Math.max(0, …) : les PV ne descendent jamais sous 0
        hp = Math.max(0, hp - amount);
    }

    /**
     * Rend des PV. Les PV ne dépassent jamais le maximum.
     *
     * @param amount les PV rendus
     */
    public void heal(int amount) {
        // Math.min(max, …) : un soin ne dépasse jamais les PV maximum
        hp = Math.min(getMaxHp(), hp + amount);
    }

    /**
     * Remet tous les PV, par exemple entre deux combats.
     */
    public void restoreHp() {
        hp = getMaxHp();
    }

    /**
     * Indique si l'être n'a plus aucun PV.
     *
     * @return {@code true} si l'être n'a plus aucun PV
     */
    public boolean isDead() {
        return hp == 0;
    }
}
