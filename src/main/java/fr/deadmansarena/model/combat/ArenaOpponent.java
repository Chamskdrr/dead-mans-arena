package fr.deadmansarena.model.combat;

import fr.deadmansarena.model.being.Being;
import fr.deadmansarena.model.being.Gender;
import fr.deadmansarena.model.race.Race;

import java.util.Random;

public class ArenaOpponent extends Being {

    public ArenaOpponent(String name, Gender gender, Race race, Random random) {
        super(name, gender, race, race.rollStats(random));
    }
}