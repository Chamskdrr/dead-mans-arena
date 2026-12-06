package fr.deadmansarena.model.combat;

import fr.deadmansarena.model.race.Elf;
import fr.deadmansarena.model.race.Human;
import fr.deadmansarena.model.race.HumanOrigin;
import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.specialization.Dps;
import fr.deadmansarena.model.specialization.DpsVariant;
import fr.deadmansarena.model.specialization.Healer;
import fr.deadmansarena.model.specialization.Warrior;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SkillsTest {

    @Test
    void aHealerHealsAnAlly() {
        assertInstanceOf(Heal.class, Skills.actionFor(new Healer()));
        assertTrue(Skills.targetsAllies(new Healer()));
        assertEquals("Soin", Skills.nameOf(new Healer()));
    }

    @Test
    void aMageCastsASpellOnAnEnemy() {
        Dps mage = new Dps(DpsVariant.MAGE);
        assertInstanceOf(Spell.class, Skills.actionFor(mage));
        assertFalse(Skills.targetsAllies(mage));
        assertEquals("Sort", Skills.nameOf(mage));
    }

    @Test
    void aWarriorUsesAPowerStrike() {
        assertInstanceOf(PowerStrike.class, Skills.actionFor(new Warrior()));
        assertFalse(Skills.targetsAllies(new Warrior()));
        assertEquals("Coup renforcé", Skills.nameOf(new Warrior()));
    }

    private static fr.deadmansarena.model.stat.Stats gifts(int mana, int aura, int holy, int forest) {
        fr.deadmansarena.model.stat.Stats stats = new fr.deadmansarena.model.stat.Stats();
        stats.set(StatType.MANA, mana);
        stats.set(StatType.AURA, aura);
        stats.set(StatType.HOLY, holy);
        stats.set(StatType.FOREST, forest);
        return stats;
    }

    @Test
    void theSkillResourceFollowsWhatTheSkillSpends() {
        assertEquals(StatType.MANA, Skills.resourceOf(new Dps(DpsVariant.MAGE), new Human(HumanOrigin.COMMONER), gifts(5, 0, 0, 0)));
        assertEquals(StatType.HOLY, Skills.resourceOf(new Healer(), new Human(HumanOrigin.COMMONER), gifts(0, 0, 3, 0)));
        assertEquals(StatType.FOREST, Skills.resourceOf(new Healer(), new Elf(), gifts(0, 0, 0, 4)));
        assertEquals(StatType.AURA, Skills.resourceOf(new Warrior(), new Human(HumanOrigin.COMMONER), gifts(0, 6, 2, 1)));
        assertEquals(StatType.FOREST, Skills.resourceOf(new Warrior(), new Elf(), gifts(0, 1, 0, 5)));
    }

    @Test
    void anyOtherDamageDealerAlsoUsesAPowerStrike() {
        for (DpsVariant variant : DpsVariant.values()) {
            if (variant != DpsVariant.MAGE) {
                assertInstanceOf(PowerStrike.class, Skills.actionFor(new Dps(variant)));
            }
        }
    }
}
