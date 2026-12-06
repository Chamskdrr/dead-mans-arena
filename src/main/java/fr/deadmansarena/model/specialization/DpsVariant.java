package fr.deadmansarena.model.specialization;

/**
 * Les deux façons de jouer DPS : frapper avec son corps ou lancer des sorts.
 */
public enum DpsVariant {
    /** DPS physique : frappe avec la Force et l'Agilité ; mêmes règles que le Guerrier. */
    PHYSICAL,
    /** Mage : lance des sorts et a besoin de Mana (bloqué à 0, faible jusqu'à 3). */
    MAGE
}
