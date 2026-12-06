package fr.deadmansarena.model.combat;

import fr.deadmansarena.model.being.Player;
import fr.deadmansarena.model.world.Birth;
import fr.deadmansarena.model.world.BirthGenerator;
import fr.deadmansarena.model.world.NameGenerator;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Objects;
import java.util.Random;

/**
 * Le passage du joueur dans l'arène : un combat à 3 contre 3 (le joueur et deux autres prisonniers contre
 * trois gladiateurs), puis, si l'équipe gagne, le Champion du Syndicat contre les survivants.
 * Les autres combattants naissent avec les mêmes règles que le joueur.
 */
public class ArenaRun {
    /** Où en est le joueur dans l'arène. */
    public enum Stage {
        /** Le combat à 3 contre 3. */
        TEAM_FIGHT,
        /** Le combat contre le Champion. */
        BOSS,
        /** Le Champion est vaincu. */
        VICTORY,
        /** L'équipe du joueur est tombée. */
        DEFEAT
    }

    /** Le nombre de combattants dans chaque équipe du premier combat. */
    public static final int TEAM_SIZE = 3;

    private final BirthGenerator births;
    private final NameGenerator names;
    private final Fighter playerFighter;
    private final List<Fighter> team = new ArrayList<>();
    private final Set<String> usedNames = new HashSet<>();
    private Stage stage = Stage.TEAM_FIGHT;
    private Battle battle;

    /**
     * Prépare l'arène : l'équipe du joueur et le premier combat.
     *
     * @param player le joueur, qui a déjà choisi sa voie
     * @param random le hasard des naissances des autres combattants
     */
    public ArenaRun(Player player, Random random) {
        Objects.requireNonNull(player, "player must not be null");
        births = new BirthGenerator(random);
        names = new NameGenerator(random);
        playerFighter = new Fighter(player, false);
        usedNames.add(player.getName());
        team.add(playerFighter);
        List<Fighter> gladiators = new ArrayList<>();
        for (int i = 1; i < TEAM_SIZE; i++) {
            team.add(new Fighter(bornFighter(random), true));
        }
        for (int i = 0; i < TEAM_SIZE; i++) {
            gladiators.add(new Fighter(bornFighter(random), true));
        }
        battle = new Battle(team, gladiators);
    }

    /** Un combattant né au hasard, avec un prénom que personne d'autre n'a dans l'arène. */
    private ArenaOpponent bornFighter(Random random) {
        Birth birth = births.rollBirth();
        String name = names.randomFirstName(birth);
        for (int tries = 0; usedNames.contains(name) && tries < 20; tries++) {
            name = names.randomFirstName(birth);
        }
        if (usedNames.contains(name)) {
            name = name + " " + (usedNames.size() + 1);
        }
        usedNames.add(name);
        return new ArenaOpponent(name, birth.gender(), birth.race(), random);
    }

    /**
     * Passe à l'étape suivante une fois le combat en cours terminé : le Champion après une victoire en
     * équipe (pendant la pause, toute l'équipe se relève avec tous ses PV, même ceux qui étaient tombés),
     * la victoire après le Champion, la défaite sinon.
     *
     * @return la nouvelle étape
     * @throws IllegalStateException si le combat en cours n'est pas fini, ou si l'arène est déjà finie
     */
    public Stage advance() {
        if (stage == Stage.VICTORY || stage == Stage.DEFEAT) {
            throw new IllegalStateException("the arena is already over");
        }
        if (!battle.isOver()) {
            throw new IllegalStateException("the current battle is not over");
        }
        if (battle.getOutcome() != Battle.Outcome.ALLIES_WIN) {
            stage = Stage.DEFEAT;
        } else if (stage == Stage.TEAM_FIGHT) {
            // La pause avant le boss : tout le monde se relève et récupère ses PV
            for (Fighter fighter : team) {
                fighter.getBeing().restoreHp();
            }
            battle = new Battle(team, List.of(new Fighter(new Champion(), true)));
            stage = Stage.BOSS;
        } else {
            stage = Stage.VICTORY;
        }
        return stage;
    }

    /** @return le combat en cours (ou le dernier joué) */
    public Battle getBattle() {
        return battle;
    }

    /** @return l'étape en cours */
    public Stage getStage() {
        return stage;
    }

    /** @return le combattant du joueur */
    public Fighter getPlayerFighter() {
        return playerFighter;
    }

    /** @return toute l'équipe du joueur, lui en premier, morts compris */
    public List<Fighter> getTeam() {
        return List.copyOf(team);
    }
}
