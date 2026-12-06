package fr.deadmansarena.model.specialization;

import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.stat.Stats;

/**
 * Le Guerrier (Tank) : il frappe avec sa Force et encaisse avec son Endurance.
 * Un don (Aura, Holy ou Forêt) lui donne des compétences de renfort (peau endurcie, bouclier de lumière, peau d'écorce).
 * Règle : jamais bloqué ; sans aucun de ces dons, il n'a que les attaques de base.
 */
public class Warrior extends Specialization {

    /**
     * Crée la spécialisation Guerrier.
     */
    public Warrior() {
        super("Guerrier");
    }

    /**
     * OK si l'être a au moins un don de renfort (Aura, Holy ou Forêt), WEAK sinon. Jamais BLOCKED.
     *
     * @param stats les stats de l'être
     * @return OK ou WEAK, avec la raison
     */
    @Override
    public Availability check(Stats stats) {
        if (stats.isUsable(StatType.AURA) || stats.isUsable(StatType.HOLY) || stats.isUsable(StatType.FOREST)) {
            return new Availability(Availability.Status.OK, "Possède un des 3 dons");
        } else {
            return new Availability(Availability.Status.WEAK, "Sans Aura, Holy ni Forêt : seulement les attaques de base");
        }
    }
}
