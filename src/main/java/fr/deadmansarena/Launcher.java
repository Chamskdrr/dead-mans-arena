package fr.deadmansarena;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

/**
 * Point d'entrée du programme : ouvre la fenêtre du jeu sur PC.
 */
public class Launcher {
    /**
     * Règle la fenêtre (titre, taille 1280×720) puis lance le jeu.
     *
     * @param args non utilisés
     */
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Dead Man's Arena");
        config.setWindowedMode(1280, 720);
        new Lwjgl3Application(new DeadMansArena(), config);
    }
}
