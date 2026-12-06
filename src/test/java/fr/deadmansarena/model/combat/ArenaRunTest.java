package fr.deadmansarena.model.combat;

import fr.deadmansarena.model.being.Gender;
import fr.deadmansarena.model.being.Player;
import fr.deadmansarena.model.combat.ArenaRun.Stage;
import fr.deadmansarena.model.race.Dwarf;
import fr.deadmansarena.model.specialization.Warrior;
import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.stat.Stats;
import fr.deadmansarena.model.world.Birth;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class ArenaRunTest {

    private static Player player() {
        Stats stats = new Stats();
        stats.set(StatType.STRENGTH, 5);
        stats.set(StatType.VITALITY, 5);
        stats.set(StatType.AGILITY, 5);
        Player player = new Player("Dorin", new Birth(new Dwarf(), Gender.MALE, stats));
        player.chooseSpecialization(new Warrior());
        return player;
    }

    private static void killAll(Iterable<Fighter> fighters) {
        for (Fighter fighter : fighters) {
            fighter.getBeing().takeDamage(9999);
        }
    }

    @Test
    void startsWithAThreeAgainstThreeFight() {
        ArenaRun run = new ArenaRun(player(), new Random(1));

        assertEquals(Stage.TEAM_FIGHT, run.getStage());
        assertEquals(3, run.getBattle().getAllies().size());
        assertEquals(3, run.getBattle().getEnemies().size());
    }

    @Test
    void thePlayerIsTheOnlyFighterNotPlayedByTheAi() {
        ArenaRun run = new ArenaRun(player(), new Random(1));

        assertFalse(run.getPlayerFighter().isAI());
        assertTrue(run.getBattle().getAllies().contains(run.getPlayerFighter()));
        long humans = run.getBattle().getTurnOrder().getFighters().stream().filter(f -> !f.isAI()).count();
        assertEquals(1, humans);
    }

    @Test
    void winningTheTeamFightLeadsToTheBossAgainstTheWholeTeam() {
        ArenaRun run = new ArenaRun(player(), new Random(1));
        killAll(run.getBattle().getEnemies());

        assertEquals(Stage.BOSS, run.advance());

        assertEquals(3, run.getBattle().getAllies().size());
        assertEquals(1, run.getBattle().getEnemies().size());
        assertInstanceOf(Champion.class, run.getBattle().getEnemies().get(0).getBeing());
    }

    @Test
    void theFallenGetBackUpDuringTheRestBeforeTheBoss() {
        ArenaRun run = new ArenaRun(player(), new Random(1));
        Fighter fallenAlly = run.getBattle().getAllies().get(2);
        fallenAlly.getBeing().takeDamage(9999);
        killAll(run.getBattle().getEnemies());

        run.advance();

        assertTrue(fallenAlly.isAlive());
        assertEquals(fallenAlly.getBeing().getMaxHp(), fallenAlly.getBeing().getHp());
        assertTrue(run.getBattle().getAllies().contains(fallenAlly));
    }

    @Test
    void survivorsGetTheirHpBackBeforeTheBoss() {
        ArenaRun run = new ArenaRun(player(), new Random(1));
        Fighter player = run.getPlayerFighter();
        player.getBeing().takeDamage(20);
        killAll(run.getBattle().getEnemies());

        run.advance();

        assertEquals(player.getBeing().getMaxHp(), player.getBeing().getHp());
    }

    @Test
    void beatingTheBossIsAVictory() {
        ArenaRun run = new ArenaRun(player(), new Random(1));
        killAll(run.getBattle().getEnemies());
        run.advance();
        killAll(run.getBattle().getEnemies());

        assertEquals(Stage.VICTORY, run.advance());
    }

    @Test
    void losingTheTeamFightIsADefeat() {
        ArenaRun run = new ArenaRun(player(), new Random(1));
        killAll(run.getBattle().getAllies());

        assertEquals(Stage.DEFEAT, run.advance());
    }

    @Test
    void losingAgainstTheBossIsADefeat() {
        ArenaRun run = new ArenaRun(player(), new Random(1));
        killAll(run.getBattle().getEnemies());
        run.advance();
        killAll(run.getBattle().getAllies());

        assertEquals(Stage.DEFEAT, run.advance());
    }

    @Test
    void everyFighterHasADifferentName() {
        for (int seed = 0; seed < 50; seed++) {
            ArenaRun run = new ArenaRun(player(), new Random(seed));
            long distinct = run.getBattle().getTurnOrder().getFighters().stream()
                    .map(Fighter::getName).distinct().count();
            assertEquals(6, distinct, "graine " + seed);
        }
    }

    @Test
    void cannotAdvanceWhileTheFightIsStillGoing() {
        ArenaRun run = new ArenaRun(player(), new Random(1));

        assertThrows(IllegalStateException.class, run::advance);
    }

    @Test
    void theChampionIsTougherThanAnyBornFighter() {
        Champion champion = new Champion();

        assertTrue(champion.getMaxHp() > player().getMaxHp() * 2);
        assertTrue(champion.getStats().get(StatType.STRENGTH) >= 10);
    }
}
