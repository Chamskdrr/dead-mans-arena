package fr.deadmansarena.model.race;

import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.stat.Stats;

import java.util.EnumSet;
import java.util.Random;
import java.util.Set;

/**
 * Humain : la race la plus répandue de Pandragon.
 * Règles de la race : ses stats dépendent de son origine ({@link HumanOrigin}).
 * Le civil garde les règles de base ; les autres origines ont chacune leur particularité.
 * Un noble déchu dépend en plus de son royaume ({@link Kingdom}).
 */
public class Human extends Race {
    private final HumanOrigin origin;
    /**
     * Le royaume d'un noble déchu ; {@code null} pour les autres origines.
     */
    private final Kingdom kingdom;
    /**
     * {@code true} si ce noble porte le nom même de son royaume (de Veyrath, de Draker, de Vaelith).
     */
    private final boolean pureLineage;
    /**
     * Minimum des stats normales d'un mercenaire : entraîné depuis l'enfance.
     */
    public static final int MERCENARY_NORMAL_MIN = 2;
    /**
     * Minimum du Mana d'un noble de Vaelith, quand il l'a reçu : un sang de mages (utilisé par {@link Kingdom}).
     */
    public static final int NOBLE_MANA_MIN = 4;
    /**
     * Minimum du Sacré d'un enfant de l'Église : élevé dans la foi.
     */
    public static final int CHURCH_HOLY_MIN = 3;
    /**
     * Maximum du Sacré d'un enfant de l'Église (4 pour les autres).
     */
    public static final int CHURCH_HOLY_MAX = 8;
    /**
     * Chance qu'un noble déchu soit une lignée pure : 1 sur 20.
     */
    public static final double PURE_LINEAGE_CHANCE = 0.05;

    /**
     * Crée un humain qui n'est pas noble.
     *
     * @param origin son origine (civil, bas-fonds, mercenaire ou Église)
     * @throws IllegalArgumentException si l'origine est noble déchu : utiliser {@link #Human(Kingdom)}
     */
    public Human(HumanOrigin origin) {
        if (origin == HumanOrigin.FALLEN_NOBLE) {
            throw new IllegalArgumentException("un noble déchu a besoin d'un royaume");
        }
        this.origin = origin;
        this.kingdom = null;
        this.pureLineage = false;
    }

    /**
     * Crée un noble déchu ordinaire (pas une lignée pure), venu d'un des trois royaumes.
     *
     * @param kingdom son royaume (Veyrath, Draker ou Vaelith)
     */
    public Human(Kingdom kingdom) {
        this(kingdom, false);
    }

    /**
     * Crée un noble déchu, lignée pure ou non. C'est le générateur de naissance qui tire
     * la lignée pure, avec {@link #PURE_LINEAGE_CHANCE}.
     *
     * @param kingdom     son royaume (Veyrath, Draker ou Vaelith)
     * @param pureLineage {@code true} s'il porte le nom même de son royaume
     */
    public Human(Kingdom kingdom, boolean pureLineage) {
        this.origin = HumanOrigin.FALLEN_NOBLE;
        this.kingdom = kingdom;
        this.pureLineage = pureLineage;
    }

    /**
     * Le royaume d'un noble déchu, ou {@code null} si l'humain n'est pas noble.
     *
     * @return le royaume d'un noble déchu, ou {@code null} si l'humain n'est pas noble
     */
    public Kingdom getKingdom() {
        return kingdom;
    }

    /**
     * Indique si cet humain est une lignée pure (toujours {@code false} s'il n'est pas noble).
     *
     * @return {@code true} si cet humain est une lignée pure (toujours {@code false} s'il n'est pas noble)
     */
    public boolean isPureLineage() {
        return pureLineage;
    }

    /**
     * Chance de naître avec du Mana : celle du royaume pour un noble, celle de l'origine sinon.
     */
    @Override
    protected double manaChance() {
        if (kingdom != null) {
            return kingdom.manaChance();
        }
        return origin.manaChance();
    }

    /**
     * Chance de naître avec du Sacré : elle dépend de l'origine (100 % pour l'Église), même pour un noble.
     */
    @Override
    protected double holyChance() {
        return origin.holyChance();
    }

    /**
     * Chance de naître avec de l'Aura : celle du royaume pour un noble (60 % à Draker), celle de l'origine sinon.
     */
    @Override
    protected double auraChance() {
        if (kingdom != null) {
            return kingdom.auraChance();
        }
        return origin.auraChance();
    }

    /**
     * Bonus de l'humain : ceux de son royaume pour un noble (Endurance à Veyrath, Force à Draker),
     * l'Agilité pour un enfant des bas-fonds (il a appris à fuir). Aucun bonus sinon.
     */
    @Override
    protected Set<StatType> bonuses() {
        if (kingdom != null) {
            return kingdom.bonuses();
        }
        if (origin == HumanOrigin.GUTTER) {
            return EnumSet.of(StatType.AGILITY);
        }
        return super.bonuses();
    }

    /**
     * Malus de l'humain : ceux de son royaume pour un noble (Agilité à Veyrath et Draker, Force à Vaelith),
     * la Vitalité pour les bas-fonds (mal nourri). Aucun malus sinon.
     */
    @Override
    protected Set<StatType> maluses() {
        if (kingdom != null) {
            return kingdom.maluses();
        }
        if (origin == HumanOrigin.GUTTER) {
            return EnumSet.of(StatType.VITALITY);
        }
        return super.maluses();
    }

    /**
     * L'origine de cet humain.
     *
     * @return l'origine de cet humain
     */
    public HumanOrigin getOrigin() {
        return origin;
    }

    /**
     * Minimum des stats normales : 2 pour un mercenaire, 0 sinon.
     */
    @Override
    protected int normalMin() {
        if (origin == HumanOrigin.MERCENARY) {
            return MERCENARY_NORMAL_MIN;
        }
        return super.normalMin();
    }

    /**
     * Minimum du Mana quand il est présent : celui du royaume pour un noble (4 à Vaelith), 1 sinon.
     */
    @Override
    protected int manaMin() {
        if (kingdom != null) {
            return kingdom.manaMin();
        }
        return super.manaMin();
    }

    /**
     * Minimum du Sacré : 3 pour un enfant de l'Église, 1 sinon.
     */
    @Override
    protected int holyMin() {
        if (origin == HumanOrigin.CHURCH) {
            return CHURCH_HOLY_MIN;
        }
        return super.holyMin();
    }

    /**
     * Maximum du Sacré : 8 pour un enfant de l'Église, 4 sinon.
     */
    @Override
    protected int holyMax() {
        if (origin == HumanOrigin.CHURCH) {
            return CHURCH_HOLY_MAX;
        }
        return super.holyMax();
    }

    /**
     * Tire les stats comme pour tout noble de ce royaume, puis, pour une lignée pure,
     * pousse le talent du royaume au maximum de naissance (10) :
     * Endurance pour Veyrath ; Force et Aura pour Draker (donc jamais de Mana) ;
     * Mana pour Vaelith (donc jamais d'Aura).
     *
     * @param random le générateur de hasard
     * @return la fiche de stats du nouvel humain
     */
    @Override
    public Stats rollStats(Random random) {
        Stats stats = super.rollStats(random);
        if (pureLineage) {
            if (kingdom == Kingdom.VEYRATH) {
                stats.set(StatType.ENDURANCE, BIRTH_MAX);
            }
            if (kingdom == Kingdom.DRAKER) {
                stats.set(StatType.STRENGTH, BIRTH_MAX);
                stats.set(StatType.AURA, BIRTH_MAX);
                stats.set(StatType.MANA, 0);   // l'Aura et le Mana ne vont jamais ensemble
            }
            if (kingdom == Kingdom.VAELITH) {
                stats.set(StatType.MANA, BIRTH_MAX);
                stats.set(StatType.AURA, 0);   // l'Aura et le Mana ne vont jamais ensemble
            }
        }
        return stats;
    }

    @Override
    public String getDisplayName() {
        return "Humain";
    }

    @Override
    public String getAssetName() {
        return "human";
    }
}
