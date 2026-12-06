package fr.deadmansarena.model.combat;

import fr.deadmansarena.model.race.Elf;
import fr.deadmansarena.model.race.Race;
import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.stat.Stats;
import fr.deadmansarena.model.specialization.Dps;
import fr.deadmansarena.model.specialization.DpsVariant;
import fr.deadmansarena.model.specialization.Healer;
import fr.deadmansarena.model.specialization.Specialization;

/**
 * La compétence que donne chaque voie choisie à l'armurerie : le soigneur soigne un allié, le mage lance
 * un sort, les autres frappent un coup renforcé.
 */
public final class Skills {
    private Skills() {
    }

    /**
     * L'action de la compétence d'une voie.
     *
     * @param specialization la voie du combattant (peut être nulle : coup renforcé par défaut)
     * @return une nouvelle action prête à jouer
     */
    public static Action actionFor(Specialization specialization) {
        if (specialization instanceof Healer) {
            return new Heal();
        }
        if (isMage(specialization)) {
            return new Spell();
        }
        return new PowerStrike();
    }

    /**
     * Indique si la compétence vise un allié (le soin) plutôt qu'un ennemi.
     *
     * @param specialization la voie du combattant
     * @return vrai pour le soin
     */
    public static boolean targetsAllies(Specialization specialization) {
        return specialization instanceof Healer;
    }

    /**
     * Le nom de la compétence, affiché dans les commandes du combat.
     *
     * @param specialization la voie du combattant
     * @return « Soin », « Sort » ou « Coup renforcé »
     */
    public static String nameOf(Specialization specialization) {
        if (specialization instanceof Healer) {
            return "Soin";
        }
        return isMage(specialization) ? "Sort" : "Coup renforcé";
    }

    /**
     * La ressource que dépense la compétence (pour l'afficher en jauge) : le Mana pour le sort, la Forêt
     * (elfe) ou le Sacré pour le soin, et pour le coup renforcé le plus grand don entre Aura, Sacré et Forêt,
     * comme le choisit {@link PowerStrike}.
     *
     * @param specialization la voie du combattant
     * @param race           sa race
     * @param stats          ses stats
     * @return la ressource dépensée
     */
    public static StatType resourceOf(Specialization specialization, Race race, Stats stats) {
        if (isMage(specialization)) {
            return StatType.MANA;
        }
        if (specialization instanceof Healer) {
            return race instanceof Elf ? StatType.FOREST : StatType.HOLY;
        }
        int aura = stats.get(StatType.AURA), holy = stats.get(StatType.HOLY), forest = stats.get(StatType.FOREST);
        int best = Math.max(aura, Math.max(holy, forest));
        if (best == aura) {
            return StatType.AURA;
        }
        return best == holy ? StatType.HOLY : StatType.FOREST;
    }

    private static boolean isMage(Specialization specialization) {
        return specialization instanceof Dps dps && dps.getVariant() == DpsVariant.MAGE;
    }
}
