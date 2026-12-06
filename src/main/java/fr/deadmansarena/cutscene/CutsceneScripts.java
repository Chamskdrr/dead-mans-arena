package fr.deadmansarena.cutscene;

import java.util.List;

/**
 * Les cinématiques « plan par plan » du jeu, écrites comme des données (images, durées, mouvements
 * de caméra, textes, sons) d'après {@code docs/cinematiques/SCRIPTS.md}. Les jouer est le rôle de
 * {@code CutsceneScreen}.
 */
public final class CutsceneScripts {
    /** Musique de la capture (docs/cinematiques/references/sons/SONS.md). */
    public static final String CAPTURE_MUSIC = "music/c2_shadow_of_the_forsaken.mp3";
    /** Musique de l'entrée dans l'arène (tambours de guerre). */
    public static final String ARENA_ENTRANCE_MUSIC = "music/c3_war_drum.mp3";
    /** Musique de la fin de l'intro, après la victoire (orchestre sombre). */
    public static final String INTRO_END_MUSIC = "music/c4_dark_cinematic_epic.mp3";
    /** Musique de la défaite (cordes tragiques). */
    public static final String DEFEAT_MUSIC = "music/c5_dramatic_tragic.mp3";

    private CutsceneScripts() {
    }

    /**
     * Cinématique 2, « La capture » (32 s), jouée juste après l'écran de naissance.
     *
     * @return la suite des 6 plans
     */
    public static ShotSequence capture() {
        return new ShotSequence(List.of(
                // 1. La route au crépuscule : glissement latéral lent, de gauche à droite
                new Shot("cutscenes/c2_p1.png", 6, new Framing(1.15f, 0.42f, 0.5f), new Framing(1.15f, 0.58f, 0.5f), 0,
                        "Tu n'étais qu'un voyageur de plus sur les routes des Terres d'Iblis.",
                        "sfx/wind_desert.mp3", null),
                // 2. Le combat à 2 contre 1 sur la route : zoom lent vers le combat, léger tremblement (la violence)
                new Shot("cutscenes/c2_p2.png", 5, Framing.FULL, new Framing(1.2f, 0.45f, 0.5f), 2,
                        "On dit que le diable a quitté ces terres. Ses chasseurs, eux, sont restés.",
                        "sfx/sword_fight.mp3", null),
                // 3. Les mains enchaînées : plan fixe, léger tremblement (le choc de la capture)
                new Shot("cutscenes/c2_p3.png", 5, new Framing(1.05f, 0.5f, 0.5f), new Framing(1.05f, 0.5f, 0.5f), 3,
                        "Le Syndicat ne tue pas ce qui peut rapporter.",
                        "sfx/chain_dragged.mp3", null),
                // 4. Le sceau sur le contrat : zoom sur le sceau (au centre de l'image)
                new Shot("cutscenes/c2_p4.png", 6, Framing.FULL, new Framing(1.35f, 0.5f, 0.5f), 0,
                        "Ainsi débute ton histoire. Comme tant d'autres avant toi… dans les arènes d'Iblis.",
                        null, null),
                // 5. Le chariot-cage dans la nuit : recul lent (image fixe : l'animation de la cape a été retirée)
                new Shot("cutscenes/c2_p5.png", 6, new Framing(1.3f, 0.5f, 0.5f), Framing.FULL, 0,
                        "Direction : l'arène.",
                        "sfx/horse_cart.mp3", null),
                // 6. Noir : la porte de fer de la cellule claque
                Shot.black(4, "…", "sfx/iron_gate.mp3")));
    }

    /**
     * Cinématique 3, « L'entrée dans l'arène » (26 s), jouée après la cellule, avant le premier combat.
     *
     * @return la suite des 5 plans
     */
    public static ShotSequence arenaEntrance() {
        return new ShotSequence(List.of(
                // 1. Le couloir sombre derrière le garde : on avance lentement
                new Shot("cutscenes/c3_p1.png", 5, Framing.FULL, new Framing(1.25f, 0.5f, 0.5f), 0,
                        "On ne te demande pas si tu es prêt.", "sfx/catacombs.mp3", null),
                // 2. La herse se lève sur la lumière : zoom vers la lumière
                new Shot("cutscenes/c3_p2.png", 5, Framing.FULL, new Framing(1.4f, 0.5f, 0.5f), 0,
                        "On te demande seulement de survivre.", "sfx/iron_gate.mp3", null),
                // 3. L'arène et la foule : glissement panoramique de gauche à droite
                new Shot("cutscenes/c3_p3.png", 6, new Framing(1.2f, 0.35f, 0.5f), new Framing(1.2f, 0.65f, 0.5f), 0,
                        "La foule ne connaît pas ton nom. Elle veut ton sang.", "sfx/crowd_roar.mp3", null),
                // 4. La loge du Syndicat : zoom lent, un peu au-dessus du centre
                new Shot("cutscenes/c3_p4.png", 6, new Framing(1f, 0.5f, 0.45f), new Framing(1.3f, 0.5f, 0.4f), 0,
                        "Et ceux qui comptent les pièces… regardent.", null, null),
                // 5. Blanc aveuglant : le sable de l'arène
                new Shot("cutscenes/c3_p5.png", 4, Framing.FULL, Framing.FULL, 0, "Combats.", null, null)));
    }

    /**
     * Cinématique 4, « Fin de l'intro » (31 s), jouée après la victoire contre le Champion.
     *
     * @return la suite des 6 plans
     */
    public static ShotSequence introEnd() {
        return new ShotSequence(List.of(
                // 1. Le Champion à genoux : zoom très lent
                new Shot("cutscenes/c4_p1.png", 6, Framing.FULL, new Framing(1.1f, 0.5f, 0.5f), 0,
                        "Le Champion du Syndicat… à genoux.", null, null),
                // 2. La foule figée : plan fixe
                new Shot("cutscenes/c4_p2.png", 5, new Framing(1.05f, 0.5f, 0.5f), new Framing(1.05f, 0.5f, 0.5f), 0,
                        "Pour la première fois, l'arène se tait.", null, null),
                // 3. Le maître du Syndicat dans sa loge : zoom lent
                new Shot("cutscenes/c4_p3.png", 6, Framing.FULL, new Framing(1.3f, 0.5f, 0.5f), 0,
                        "Là-haut, quelqu'un a vu ce que tu vaux.", null, null),
                // 4. Sa main gantée fait signe aux gardes : plan fixe
                new Shot("cutscenes/c4_p4.png", 5, new Framing(1.05f, 0.5f, 0.5f), new Framing(1.05f, 0.5f, 0.5f), 0,
                        "Le Syndicat a remarqué ton talent…", null, null),
                // 5. Ramené vers le couloir, la herse se referme : recul lent
                new Shot("cutscenes/c4_p5.png", 5, new Framing(1.25f, 0.5f, 0.5f), Framing.FULL, 0,
                        "…et le Syndicat n'oublie jamais un bon investissement.", "sfx/iron_gate.mp3", null),
                // 6. L'emblème du Syndicat sur fond noir
                new Shot("cutscenes/c4_p6.png", 4, Framing.FULL, Framing.FULL, 0, "À suivre.", null, null)));
    }

    /**
     * Cinématique 5, « Laissé pour mort » (30 s), jouée quand le joueur perd son combat.
     *
     * @return la suite des 7 plans
     */
    public static ShotSequence defeat() {
        return new ShotSequence(List.of(
                // 1. Le joueur à terre, le vainqueur acclamé : zoom lent vers le corps
                new Shot("cutscenes/c5_p1.png", 4, Framing.FULL, new Framing(1.15f, 0.4f, 0.6f), 0,
                        "Le sable de l'arène a bu ton sang.", "sfx/crowd_roar.mp3", null),
                // 2. Traîné dans le couloir par deux gardes : on avance derrière eux
                new Shot("cutscenes/c5_p2.png", 4, Framing.FULL, new Framing(1.2f, 0.5f, 0.5f), 0,
                        "Personne ne pleure les perdants.", "sfx/chain_dragged.mp3", null),
                // 3. Jeté dans la fosse : léger tremblement (la chute)
                new Shot("cutscenes/c5_p3.png", 5, new Framing(1.1f, 0.5f, 0.5f), new Framing(1.1f, 0.5f, 0.55f), 2,
                        "Ils te jettent avec les autres.", "sfx/body_fall.mp3", null),
                // 4. Noir : le silence
                Shot.black(3, "Laissé pour mort.", null),
                // 5. Les yeux s'entrouvrent sur la lune : zoom très lent vers elle
                new Shot("cutscenes/c5_p5.png", 7, Framing.FULL, new Framing(1.15f, 0.62f, 0.45f), 0,
                        "… Pourtant, ton cœur bat encore.", "sfx/heartbeat.mp3", null),
                // 6. Noir : les yeux se referment, une respiration avant le corbeau
                Shot.black(2, null, null),
                // 7. Le corbeau à l'œil rouge au bord de la fosse : zoom lent vers lui
                new Shot("cutscenes/c5_p6.png", 6, Framing.FULL, new Framing(1.2f, 0.7f, 0.3f), 0,
                        "À suivre.", "sfx/crow_caw.mp3", null)));
    }
}
