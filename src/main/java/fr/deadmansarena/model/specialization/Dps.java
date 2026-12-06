package fr.deadmansarena.model.specialization;

import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.stat.Stats;

/**
 * Le DPS : il inflige les dégâts. Deux variantes (voir {@link DpsVariant}) :
 * <ul>
 *   <li>physique (« DPS ») : mêmes règles que le Guerrier, jamais bloqué, renforcé par l'Aura, le Holy ou la Forêt ;</li>
 *   <li>Mage : dépend de la Mana (0 = bloqué, 1 à {@value #MAGE_WEAK_MANA} = faible, plus = OK).</li>
 * </ul>
 */
public class Dps extends Specialization {
    /** Jusqu'à cette valeur de Mana (incluse), le Mage est faible : il a peu de sorts. */
    public static final int MAGE_WEAK_MANA = 3;
    private final DpsVariant variant;

    /**
     * Crée un DPS physique (nommé « DPS ») ou un Mage (nommé « Mage »).
     *
     * @param variant PHYSICAL ou MAGE
     */
    public Dps(DpsVariant variant) {
        super(variant == DpsVariant.MAGE ? "Mage" : "DPS");
        this.variant = variant;
    }

    /**
     * La variante choisie (physique ou Mage).
     *
     * @return la variante choisie (physique ou Mage)
     */
    public DpsVariant getVariant() {
        return variant;
    }

    /**
     * Applique la règle de la variante : celle du Mage ou celle du DPS physique.
     *
     * @param stats les stats de l'être
     * @return OK, WEAK ou BLOCKED, avec la raison
     */
    @Override
    public Availability check(Stats stats) {
        if (variant == DpsVariant.MAGE) {
            return checkMage(stats);
        }
        return checkPhysical(stats);
    }

    /**
     * DPS physique : OK avec l'Aura, le Holy ou la Forêt, WEAK sinon. Jamais BLOCKED.
     */
    private Availability checkPhysical(Stats stats) {
        if (stats.isUsable(StatType.AURA) || stats.isUsable(StatType.HOLY) || stats.isUsable(StatType.FOREST)) {
            return new Availability(Availability.Status.OK, "Ses dons renforcent ses coups");
        }
        return new Availability(Availability.Status.WEAK, "Sans Aura, Holy ni Forêt : seulement les attaques de base");
    }

    /**
     * Mage : Mana 0 = BLOCKED, Mana 1 à {@value #MAGE_WEAK_MANA} = WEAK, au-delà = OK.
     * Le cas 0 est testé en premier, sinon il tomberait dans le cas WEAK (0 ≤ 3).
     */
    private Availability checkMage(Stats stats) {
        if (stats.get(StatType.MANA) == 0) {
            return new Availability(Availability.Status.BLOCKED, "Sans Mana, impossible de lancer des sorts");
        }
        if (stats.get(StatType.MANA) <= MAGE_WEAK_MANA) {
            return new Availability(Availability.Status.WEAK, "Peu de Mana : sorts limités");
        }
        return new Availability(Availability.Status.OK, "Assez de Mana pour lancer des sorts");
    }
}
