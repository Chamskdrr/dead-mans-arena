package fr.deadmansarena.model.stat;

import java.util.EnumMap;
import java.util.Map;

/**
 * La fiche de stats d'un être : ses 8 stats, rangées par type.
 */
public class Stats {
    // EnumMap : une Map dont les clés sont les valeurs d'un enum (ici les 8 stats) ; plus légère et plus rapide
    // qu'une HashMap, et rangée dans l'ordre de l'enum
    private final Map<StatType, Stat> stats = new EnumMap<>(StatType.class);

    /** Crée une fiche avec toutes les stats à 0. */
    public Stats() {
        for (StatType type : StatType.values()) {
            set(type, 0);
        }
    }

    /**
     * La valeur d'une stat.
     *
     * @param type la stat demandée
     * @return sa valeur
     */
    public int get(StatType type) {
        return stats.get(type).getValue();
    }

    /**
     * Indique si l'être peut se servir d'une stat.
     *
     * @param type la stat demandée
     * @return {@code true} si l'être peut s'en servir (un don à 0 ne l'est pas)
     */
    public boolean isUsable(StatType type) {
        return stats.get(type).isUsable();
    }

    /**
     * Indique si l'être peut soigner : il a du Sacré ou de la Forêt.
     *
     * @return {@code true} si l'être peut soigner : il a du Sacré ou de la Forêt
     */
    public boolean canHeal() {
        return isUsable(StatType.HOLY) || isUsable(StatType.FOREST);
    }

    /**
     * Change une stat. Crée la bonne sorte de stat selon le type : latente pour un don, entraînable sinon.
     *
     * @param type  la stat à changer
     * @param value sa nouvelle valeur, entre 0 et 100
     */
    public void set(StatType type, int value) {
        if (type.isLatent()) {
            stats.put(type, new LatentStat(value));
        } else stats.put(type, new TrainableStat(value));
    }
}
