package fr.deadmansarena.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Align;
import fr.deadmansarena.DeadMansArena;
import fr.deadmansarena.cutscene.CutsceneScripts;
import fr.deadmansarena.model.being.Being;
import fr.deadmansarena.model.being.Player;
import fr.deadmansarena.model.combat.Action;
import fr.deadmansarena.model.combat.ActionResult;
import fr.deadmansarena.model.combat.SpreadAi;
import fr.deadmansarena.model.combat.SupportAi;
import fr.deadmansarena.model.combat.TeamAi;
import fr.deadmansarena.model.combat.ArenaRun;
import fr.deadmansarena.model.combat.Attack;
import fr.deadmansarena.model.combat.Battle;
import fr.deadmansarena.model.combat.BattleController;
import fr.deadmansarena.model.combat.Champion;
import fr.deadmansarena.model.combat.Defend;
import fr.deadmansarena.model.combat.Fighter;
import fr.deadmansarena.model.combat.Skills;
import fr.deadmansarena.model.specialization.Dps;
import fr.deadmansarena.model.specialization.DpsVariant;
import fr.deadmansarena.model.specialization.Healer;
import fr.deadmansarena.model.specialization.Specialization;
import fr.deadmansarena.model.specialization.Warrior;
import fr.deadmansarena.model.stat.StatType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * L'arène, vue de côté : l'équipe du joueur (lui et deux prisonniers) à gauche, les gladiateurs à droite,
 * au tour par tour. Après une victoire, une pause où tout le monde se relève, puis le Champion du Syndicat.
 * La fin lance la cinématique de victoire ou de défaite. Les règles sont dans {@link ArenaRun} ; cet écran ne
 * fait qu'afficher, animer et lire le clavier et la souris.
 *
 * <p>L'interface (panneaux, plaque du tour, barre d'actions) est découpée dans la maquette par
 * {@code docs/assets-production/combat_ui.py}. Ses positions sont données en pixels de la maquette
 * (1672 × 941, y depuis le haut), comme le fond de l'arène qui a la même taille.</p>
 *
 * <p>Commandes : 1 attaquer, 2 parer, 3 compétence, 4 fuir (ou clic sur les boutons) ; flèches pour choisir
 * la cible, Entrée pour valider, Échap pour revenir.</p>
 */
public class ArenaScreen extends ScreenAdapter {
    private static final float SCREEN_W = 1280, SCREEN_H = 720;
    /** Échelle maquette → écran. */
    private static final float S = SCREEN_W / 1672f;
    private static final float ACTION_PAUSE = 0.8f;
    private static final float AI_DELAY = 0.5f;
    private static final float END_DELAY = 2.2f;
    private static final float BANNER_TIME = 2.6f;

    /** Les lignes des planches de combat (docs/ASSETS.md). */
    private enum Anim {
        IDLE(0), ATTACK(2), GUARD(3), HIT(4), SKILL(5), DEATH(6);
        final int row;

        Anim(int row) {
            this.row = row;
        }
    }

    private enum Command { ATTACK, SKILL }

    /** Les boutons de la barre d'actions, en pixels de la maquette (x, y du haut, largeur, hauteur). */
    private static final float[][] BUTTONS = {{85, 830, 345, 85}, {477, 830, 335, 85}, {855, 830, 360, 85},
            {1265, 830, 327, 85}};
    /** Les places sur le sable (centre des pieds, en pixels écran), du premier rang au dernier, à gauche. */
    private static final float[][] SLOTS = {{330, 118}, {185, 136}, {420, 154}};

    private final DeadMansArena game;
    private final ArenaRun run;
    private final Random random = new Random();
    private final Texture background = new Texture("backgrounds/arena_background.png");
    private final Texture panelPlayer = new Texture("ui/combat/panel_player.png");
    private final Texture panelEnemy = new Texture("ui/combat/panel_enemy.png");
    private final Texture turnPlate = new Texture("ui/combat/turn_plate.png");
    private final Texture actionBar = new Texture("ui/combat/action_bar.png");
    private final Texture barRed = new Texture("ui/combat/bar_red.png");
    private final Texture barBlue = new Texture("ui/combat/bar_blue.png");
    private final Texture pixel;
    private final BitmapFont font = new BitmapFont();
    private final Map<String, Texture> sheets = new HashMap<>();
    private final Map<Fighter, FighterView> views = new IdentityHashMap<>();
    private final List<FloatingText> floatingTexts = new ArrayList<>();
    private final List<String> log = new ArrayList<>();
    private final Music music = Gdx.audio.newMusic(Gdx.files.internal("music/c3_war_drum.mp3"));
    private final Sound hitSound = Gdx.audio.newSound(Gdx.files.internal("sfx/sword_armor_impact.mp3"));
    private final Sound clashSound = Gdx.audio.newSound(Gdx.files.internal("sfx/sword_fight.mp3"));

    private BattleController controller;
    private float pause;
    private float aiTimer;
    private float endTimer = -1;
    private float bannerTimer;
    private String banner;
    private boolean resting;
    private Command command;
    private List<Fighter> targets = List.of();
    private int targetIndex;
    private Fighter focus;
    private boolean finished;

    /**
     * Ouvre l'arène pour le joueur.
     *
     * @param game   le jeu
     * @param player le joueur, qui a choisi sa voie à l'armurerie
     */
    public ArenaScreen(DeadMansArena game, Player player) {
        this.game = game;
        this.run = new ArenaRun(player, random);
        Pixmap white = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        white.setColor(Color.WHITE);
        white.fill();
        pixel = new Texture(white);
        white.dispose();

        List<Fighter> team = run.getTeam();
        for (int i = 0; i < team.size(); i++) {
            Fighter fighter = team.get(i);
            String role = fighter == run.getPlayerFighter() ? roleOf(player.getSpecialization()) : randomRole();
            views.put(fighter, new FighterView(fighter, sheetPath(fighter.getBeing(), role), false,
                    SLOTS[i][0], SLOTS[i][1]));
        }
        startBattle("Combat 1 : trois contre trois");

        music.setLooping(true);
        music.setVolume(0.25f);
        music.play();
    }

    // --- Mise en place ---

    private void startBattle(String title) {
        // Les compagnons soignent et se protègent ; les adversaires répartissent leurs coups
        controller = new BattleController(run.getBattle(), new TeamAi(new SupportAi(), new SpreadAi(random)));
        List<Fighter> enemies = run.getBattle().getEnemies();
        for (int i = 0; i < enemies.size(); i++) {
            Fighter enemy = enemies.get(i);
            if (enemy.getBeing() instanceof Champion) {
                views.put(enemy, new FighterView(enemy, "characters/champion/champion_syndicat.png", true,
                        SCREEN_W - 320, 125));
            } else {
                views.put(enemy, new FighterView(enemy, sheetPath(enemy.getBeing(), randomRole()), true,
                        SCREEN_W - SLOTS[i][0], SLOTS[i][1]));
            }
        }
        focus = enemies.get(0);
        banner = title;
        bannerTimer = BANNER_TIME;
        pause = BANNER_TIME * 0.6f;
        command = null;
    }

    private static String roleOf(Specialization specialization) {
        if (specialization instanceof Warrior) return "warrior";
        if (specialization instanceof Healer) return "healer";
        if (specialization instanceof Dps dps) return dps.getVariant() == DpsVariant.MAGE ? "mage" : "dps";
        return "warrior";
    }

    private String randomRole() {
        String[] roles = {"warrior", "healer", "mage", "dps"};
        return roles[random.nextInt(roles.length)];
    }

    private static String sheetPath(Being being, String role) {
        return "characters/" + being.getRace().getAssetName() + "/" + role + "_"
                + being.getGender().name().toLowerCase() + ".png";
    }

    private Texture sheet(String path) {
        return sheets.computeIfAbsent(path, Texture::new);
    }

    // --- Boucle ---

    @Override
    public void render(float delta) {
        update(delta);
        if (finished) {
            return;
        }
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        game.batch.begin();
        game.batch.draw(background, 0, 0, SCREEN_W, SCREEN_H);
        drawFighters();
        drawFloatingTexts();
        drawHud();
        game.batch.end();
    }

    private void update(float delta) {
        bannerTimer -= delta;
        for (FighterView view : views.values()) {
            view.update(delta);
        }
        if (resting) {
            if (confirmPressed() || clickedButton() >= 0) {
                resting = false;
                startBattle("Le Champion du Syndicat entre dans l'arène");
            }
            return;
        }
        Battle battle = run.getBattle();
        if (endTimer >= 0) {
            endTimer -= delta;
            if (endTimer < 0) {
                onBattleOver();
            }
            return;
        }
        if (battle.isOver()) {
            endTimer = END_DELAY;
            command = null;
            return;
        }
        if (pause > 0) {
            pause -= delta;
            return;
        }
        if (controller.isAiTurn()) {
            aiTimer += delta;
            if (aiTimer >= AI_DELAY) {
                aiTimer = 0;
                ActionResult result = controller.aiAct();
                Anim anim = switch (result.type()) {
                    case DEFEND -> Anim.GUARD;
                    case HEAL -> Anim.SKILL;
                    default -> Anim.ATTACK;
                };
                show(result, anim, "attaque");
            }
        } else if (controller.isPlayerTurn()) {
            handleInput();
        }
    }

    private void onBattleOver() {
        ArenaRun.Stage stage = run.advance();
        switch (stage) {
            case BOSS -> {
                // La pause : les gladiateurs vaincus quittent l'arène, l'équipe se relève
                views.keySet().removeIf(fighter -> !run.getBattle().getAllies().contains(fighter));
                log.clear();
                addLog("Victoire ! Les combattants tombés se relèvent.");
                resting = true;
                focus = null;
            }
            case VICTORY -> leave(new CutsceneScreen(game, CutsceneScripts.introEnd(),
                    CutsceneScripts.INTRO_END_MUSIC, () -> new MainMenuScreen(game)));
            default -> leave(new CutsceneScreen(game, CutsceneScripts.defeat(),
                    CutsceneScripts.DEFEAT_MUSIC, () -> new MainMenuScreen(game)));
        }
    }

    private void leave(Screen next) {
        finished = true;
        game.setScreen(next);
        dispose();
    }

    // --- Commandes du joueur ---

    private static boolean confirmPressed() {
        return Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE);
    }

    private static boolean pressed(int key, int numpadKey) {
        return Gdx.input.isKeyJustPressed(key) || Gdx.input.isKeyJustPressed(numpadKey);
    }

    /** @return l'index du bouton cliqué (0 à 3), ou -1 */
    private static int clickedButton() {
        if (!Gdx.input.justTouched()) {
            return -1;
        }
        // Position de la souris en pixels de la maquette (y depuis le haut, comme getY)
        float mx = Gdx.input.getX() * SCREEN_W / Gdx.graphics.getWidth() / S;
        float my = Gdx.input.getY() * SCREEN_H / Gdx.graphics.getHeight() / S;
        for (int i = 0; i < BUTTONS.length; i++) {
            float[] b = BUTTONS[i];
            if (mx >= b[0] && mx <= b[0] + b[2] && my >= b[1] && my <= b[1] + b[3]) {
                return i;
            }
        }
        return -1;
    }

    private void handleInput() {
        Fighter me = run.getBattle().getCurrentFighter();
        int clicked = clickedButton();
        if (command == null) {
            if (pressed(Input.Keys.NUM_1, Input.Keys.NUMPAD_1) || clicked == 0) {
                chooseTargets(Command.ATTACK, run.getBattle().getLivingOpponentsOf(me));
            } else if (pressed(Input.Keys.NUM_2, Input.Keys.NUMPAD_2) || clicked == 1) {
                show(controller.playerAct(new Defend(), me), Anim.GUARD, null);
            } else if (pressed(Input.Keys.NUM_3, Input.Keys.NUMPAD_3) || clicked == 2) {
                Specialization spec = playerSpecialization();
                chooseTargets(Command.SKILL, Skills.targetsAllies(spec) ? livingAllies()
                        : run.getBattle().getLivingOpponentsOf(me));
            } else if (pressed(Input.Keys.NUM_4, Input.Keys.NUMPAD_4) || clicked == 3) {
                addLog("On ne fuit pas l'arène du Syndicat.");
            }
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            command = null;
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            targetIndex = (targetIndex + 1) % targets.size();
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) || Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            targetIndex = (targetIndex + targets.size() - 1) % targets.size();
        } else if (confirmPressed() || clicked == (command == Command.ATTACK ? 0 : 2)) {
            Fighter target = targets.get(targetIndex);
            if (command == Command.ATTACK) {
                show(controller.playerAct(new Attack(random), target), Anim.ATTACK, "attaque");
            } else {
                Specialization spec = playerSpecialization();
                Action skill = Skills.actionFor(spec);
                show(controller.playerAct(skill, target), Anim.SKILL, Skills.nameOf(spec).toLowerCase());
            }
            command = null;
        }
    }

    private void chooseTargets(Command chosen, List<Fighter> candidates) {
        if (candidates.isEmpty()) {
            return;
        }
        command = chosen;
        targets = candidates;
        targetIndex = 0;
    }

    private Player player() {
        return (Player) run.getPlayerFighter().getBeing();
    }

    private Specialization playerSpecialization() {
        return player().getSpecialization();
    }

    private List<Fighter> livingAllies() {
        List<Fighter> allies = new ArrayList<>();
        for (Fighter ally : run.getBattle().getAllies()) {
            if (ally.isAlive()) {
                allies.add(ally);
            }
        }
        return allies;
    }

    // --- Résultat d'une action : animations, chiffres, journal ---

    private void show(ActionResult result, Anim casterAnim, String verb) {
        pause = ACTION_PAUSE;
        FighterView caster = views.get(result.caster());
        FighterView target = views.get(result.target());
        if (caster != null) {
            caster.play(casterAnim);
        }
        if (run.getBattle().getEnemies().contains(result.target())) {
            focus = result.target();
        } else if (run.getBattle().getEnemies().contains(result.caster())) {
            focus = result.caster();
        }
        String who = result.caster().getName();
        String whom = result.target().getName();
        switch (result.type()) {
            case DAMAGE -> {
                if (result.amount() > 0) {
                    hitSound.play(0.4f);
                    if (target != null) {
                        target.play(Anim.HIT);
                        floatingTexts.add(new FloatingText("-" + result.amount(), target.x, target.headY(),
                                new Color(1f, 0.3f, 0.3f, 1f)));
                    }
                    addLog(who + " : " + verb + " sur " + whom + " (-" + result.amount() + ")"
                            + (result.target().isAlive() ? "" : ". " + whom + " tombe !"));
                } else {
                    addLog(who + " : " + verb + " sans effet (pas assez de ressource)");
                }
            }
            case DODGE -> {
                clashSound.play(0.3f);
                if (target != null) {
                    floatingTexts.add(new FloatingText("Esquive", target.x, target.headY(), Color.WHITE));
                }
                addLog(whom + " esquive l'attaque de " + who);
            }
            case DEFEND -> addLog(who + " pare et se met en garde");
            case HEAL -> {
                if (target != null && result.amount() > 0) {
                    floatingTexts.add(new FloatingText("+" + result.amount(), target.x, target.headY(),
                            new Color(0.4f, 1f, 0.5f, 1f)));
                }
                addLog(result.amount() > 0 ? who + " soigne " + whom + " (+" + result.amount() + ")"
                        : who + " : soin sans effet");
            }
        }
    }

    private void addLog(String line) {
        log.add(line);
        if (log.size() > 2) {
            log.remove(0);
        }
    }

    // --- Dessin des combattants ---

    private Fighter aimed() {
        return command != null ? targets.get(targetIndex) : null;
    }

    private void drawFighters() {
        List<FighterView> ordered = new ArrayList<>(views.values());
        ordered.sort((a, b) -> Float.compare(b.y, a.y)); // du fond vers le devant
        Battle battle = run.getBattle();
        Fighter current = resting || battle.isOver() ? null : battle.getCurrentFighter();
        for (FighterView view : ordered) {
            if (view.fighter == current) {
                rect(view.x - 45, view.y - 6, 90, 5, new Color(0.85f, 0.7f, 0.35f, 1f));
            }
            if (view.fighter == aimed()) {
                rect(view.x - 55, view.y - 12, 110, 7, new Color(0.9f, 0.2f, 0.2f, 1f));
            }
            view.draw();
        }
        for (FighterView view : ordered) {
            if (view.fighter.isAlive()) {
                drawOverheadHealth(view);
            }
        }
    }

    private void drawOverheadHealth(FighterView view) {
        Being being = view.fighter.getBeing();
        float top = view.headY();
        float ratio = (float) being.getHp() / being.getMaxHp();
        rect(view.x - 40, top, 80, 6, new Color(0.15f, 0.08f, 0.08f, 0.9f));
        rect(view.x - 40, top, 80 * ratio, 6, ratio > 0.3f ? new Color(0.75f, 0.2f, 0.2f, 1f)
                : new Color(0.95f, 0.55f, 0.15f, 1f));
        font.getData().setScale(0.95f);
        font.setColor(view.fighter == aimed() ? new Color(1f, 0.45f, 0.45f, 1f)
                : view.fighter == run.getPlayerFighter() ? new Color(0.95f, 0.8f, 0.45f, 1f) : Color.WHITE);
        font.draw(game.batch, view.fighter.getName(), view.x - 100, top + 20, 200, Align.center, false);
        font.setColor(Color.WHITE);
    }

    private void drawFloatingTexts() {
        font.getData().setScale(1.6f);
        Iterator<FloatingText> it = floatingTexts.iterator();
        while (it.hasNext()) {
            FloatingText text = it.next();
            text.time += Gdx.graphics.getDeltaTime();
            if (text.time >= FloatingText.DURATION) {
                it.remove();
                continue;
            }
            font.setColor(text.color.r, text.color.g, text.color.b, 1f - text.time / FloatingText.DURATION);
            font.draw(game.batch, text.text, text.x - 60, text.y + 30 + 40 * text.time, 120, Align.center, false);
        }
        font.setColor(Color.WHITE);
        font.getData().setScale(1f);
    }

    // --- Interface (positions en pixels de la maquette) ---

    /** Dessine une image de la maquette à sa place : (mx, my) = son coin haut gauche dans la maquette. */
    private void mock(Texture texture, float mx, float my) {
        game.batch.draw(texture, mx * S, SCREEN_H - (my + texture.getHeight()) * S,
                texture.getWidth() * S, texture.getHeight() * S);
    }

    /** Un rectangle donné en pixels de la maquette (y du haut). */
    private void mockRect(Texture texture, float mx, float my, float mw, float mh, Color color) {
        game.batch.setColor(color);
        game.batch.draw(texture, mx * S, SCREEN_H - (my + mh) * S, mw * S, mh * S);
        game.batch.setColor(Color.WHITE);
    }

    /** Un texte dont (mx, my) est le haut, en pixels de la maquette. */
    private void mockText(String text, float mx, float my, float mw, int align, float scale) {
        font.getData().setScale(scale);
        font.draw(game.batch, text, mx * S, SCREEN_H - my * S, mw * S, align, false);
    }

    private void drawHud() {
        Battle battle = run.getBattle();
        Fighter me = run.getPlayerFighter();

        // Panneau du joueur
        mock(panelPlayer, 0, 0);
        drawPortrait(views.get(me), 33, 20, 95, 100);
        font.setColor(new Color(0.94f, 0.88f, 0.76f, 1f));
        mockText(me.getName(), 168, 22, 290, Align.left, 1.5f);
        Being myBeing = me.getBeing();
        drawBar(barRed, 160, 61, 324, 24, (float) myBeing.getHp() / myBeing.getMaxHp(),
                myBeing.getHp() + " / " + myBeing.getMaxHp());
        StatType resource = Skills.resourceOf(playerSpecialization(), myBeing.getRace(), myBeing.getStats());
        int max = me.getMaxResource(resource);
        drawBar(barBlue, 160, 101, 324, 23, max == 0 ? 0 : (float) me.getResource(resource) / max,
                resource.getDisplayName() + "  " + me.getResource(resource) + " / " + max);

        // Panneau de l'ennemi en vue (la cible visée, sinon le dernier qui a agi ou été touché)
        Fighter enemy = aimed() != null && battle.getEnemies().contains(aimed()) ? aimed() : focus;
        if (enemy == null || (!enemy.isAlive() && endTimer < 0)) {
            enemy = battle.getEnemies().stream().filter(Fighter::isAlive).findFirst().orElse(enemy);
        }
        mock(panelEnemy, 1160, 0);
        if (enemy != null && views.containsKey(enemy) && !resting) {
            drawPortrait(views.get(enemy), 1545, 20, 95, 100);
            font.setColor(new Color(0.94f, 0.88f, 0.76f, 1f));
            mockText(enemy.getName(), 1200, 26, 315, Align.right, 1.5f);
            Being being = enemy.getBeing();
            drawBar(barRed, 1196, 70, 324, 24, (float) being.getHp() / being.getMaxHp(),
                    being.getHp() + " / " + being.getMaxHp());
        }

        // Plaque du tour
        mock(turnPlate, 670, 0);
        font.setColor(new Color(0.94f, 0.88f, 0.76f, 1f));
        String plate = resting ? "REPOS" : run.getStage() == ArenaRun.Stage.BOSS ? "BOSS · TOUR " + battle.getRound()
                : "TOUR " + battle.getRound();
        mockText(plate, 745, 30, 188, Align.center, 1.6f);

        // Journal, sous la plaque
        if (!log.isEmpty()) {
            mockRect(pixel, 540, 140, 592, 22 + 26 * log.size(), new Color(0.05f, 0.03f, 0.04f, 0.7f));
            mockRect(pixel, 540, 140, 592, 2, new Color(0.55f, 0.15f, 0.18f, 0.9f));
            mockRect(pixel, 540, 160 + 26 * log.size(), 592, 2, new Color(0.55f, 0.15f, 0.18f, 0.9f));
            for (int i = 0; i < log.size(); i++) {
                font.setColor(i == log.size() - 1 ? new Color(0.94f, 0.88f, 0.76f, 1f) : Color.LIGHT_GRAY);
                mockText(log.get(i), 540, 150 + 26 * i, 592, Align.center, 1.15f);
            }
        }

        // Barre d'actions : la commande choisie en surbrillance, grisée quand ce n'est pas au joueur
        mock(actionBar, 0, 790);
        boolean myTurn = !resting && controller.isPlayerTurn() && pause <= 0 && endTimer < 0;
        if (command != null) {
            float[] b = BUTTONS[command == Command.ATTACK ? 0 : 2];
            mockRect(pixel, b[0], b[1], b[2], b[3], new Color(0.95f, 0.75f, 0.35f, 0.22f));
        }
        if (!myTurn) {
            mockRect(pixel, 0, 800, 1672, 141, new Color(0, 0, 0, 0.5f));
        }

        // Indication sous le journal
        font.setColor(new Color(0.95f, 0.8f, 0.45f, 1f));
        String hint = null;
        if (resting) {
            hint = "Toute l'équipe a récupéré ses PV. Entrée pour affronter le Champion.";
        } else if (myTurn && command == null) {
            hint = "À toi de jouer · 3 = " + Skills.nameOf(playerSpecialization());
        } else if (myTurn) {
            hint = "Cible : " + aimed().getName() + " · flèches pour changer, Entrée pour valider, Échap pour revenir";
        } else if (!me.isAlive() && !battle.isOver()) {
            hint = "Tu es à terre : tes alliés se battent encore";
        }
        if (hint != null) {
            mockText(hint, 300, 178 + 26 * log.size(), 1072, Align.center, 1.25f);
        }
        font.setColor(Color.WHITE);

        // Bandeau d'annonce
        if (bannerTimer > 0 && banner != null) {
            float alpha = Math.min(1f, bannerTimer / 0.5f);
            rect(0, SCREEN_H / 2 - 40, SCREEN_W, 80, new Color(0, 0, 0, 0.65f * alpha));
            font.getData().setScale(2.2f);
            font.setColor(0.95f, 0.85f, 0.6f, alpha);
            font.draw(game.batch, banner, 0, SCREEN_H / 2 + 14, SCREEN_W, Align.center, false);
            font.setColor(Color.WHITE);
        }
        font.getData().setScale(1f);
    }

    /** Une jauge : le remplissage de la maquette étiré selon le ratio, puis le texte au centre. */
    private void drawBar(Texture fill, float mx, float my, float mw, float mh, float ratio, String text) {
        ratio = Math.max(0, Math.min(1, ratio));
        if (ratio > 0) {
            game.batch.draw(fill, mx * S, SCREEN_H - (my + mh) * S, mw * ratio * S, mh * S);
        }
        font.setColor(new Color(0.96f, 0.92f, 0.85f, 1f));
        mockText(text, mx, my + 4, mw, Align.center, 1.1f);
    }

    /** Le haut du corps du combattant (sa pose de repos), dans le cadre du portrait. */
    private void drawPortrait(FighterView view, float mx, float my, float mw, float mh) {
        if (view == null) {
            return;
        }
        TextureRegion portrait = view.portrait;
        float scale = Math.min(mw / portrait.getRegionWidth(), mh / portrait.getRegionHeight());
        float w = portrait.getRegionWidth() * scale, h = portrait.getRegionHeight() * scale;
        if (!view.fighter.isAlive()) {
            game.batch.setColor(0.4f, 0.4f, 0.4f, 1f);
        }
        game.batch.draw(portrait, (mx + (mw - w) / 2) * S, SCREEN_H - (my + (mh + h) / 2) * S, w * S, h * S);
        game.batch.setColor(Color.WHITE);
    }

    private void rect(float x, float y, float w, float h, Color color) {
        game.batch.setColor(color);
        game.batch.draw(pixel, x, y, w, h);
        game.batch.setColor(Color.WHITE);
    }

    @Override
    public void dispose() {
        music.stop();
        music.dispose();
        hitSound.dispose();
        clashSound.dispose();
        for (Texture texture : new Texture[]{background, panelPlayer, panelEnemy, turnPlate, actionBar, barRed,
                barBlue, pixel}) {
            texture.dispose();
        }
        font.dispose();
        for (Texture texture : sheets.values()) {
            texture.dispose();
        }
    }

    // --- Un combattant à l'écran ---

    private final class FighterView {
        final Fighter fighter;
        final float x, y;
        final float width, height, feetOffset, headOffset;
        final TextureRegion portrait;
        @SuppressWarnings("unchecked")
        final Animation<TextureRegion>[] anims = new Animation[Anim.values().length];
        Anim oneShot;
        Anim current = Anim.IDLE;
        float time;

        FighterView(Fighter fighter, String sheetPath, boolean facingLeft, float x, float y) {
            this.fighter = fighter;
            this.x = x;
            this.y = y;
            boolean boss = fighter.getBeing() instanceof Champion;
            int frameW = boss ? 464 : 427, frameH = boss ? 376 : 317, feetFromTop = boss ? 363 : 265;
            float scale = boss ? 0.85f : 0.72f;
            width = frameW * scale;
            height = frameH * scale;
            feetOffset = (frameH - feetFromTop) * scale;
            headOffset = boss ? 300 : 170;
            TextureRegion[][] frames = TextureRegion.split(sheet(sheetPath), frameW, frameH);
            // Le portrait : le haut du corps de la pose de repos, découpé avant de retourner les images
            portrait = boss ? new TextureRegion(frames[0][0], 122, 40, 220, 190)
                    : new TextureRegion(frames[0][0], 128, 95, 170, 150);
            portrait.flip(facingLeft, false);
            for (TextureRegion[] row : frames) {
                for (TextureRegion frame : row) {
                    frame.flip(facingLeft, false);
                }
            }
            for (Anim anim : Anim.values()) {
                Animation<TextureRegion> animation = new Animation<>(anim == Anim.IDLE ? 0.18f : 0.12f,
                        frames[anim.row]);
                animation.setPlayMode(anim == Anim.IDLE ? Animation.PlayMode.LOOP : Animation.PlayMode.NORMAL);
                anims[anim.ordinal()] = animation;
            }
            time = random.nextFloat(); // pour que les respirations ne soient pas synchronisées
        }

        void play(Anim anim) {
            if (!fighter.isAlive() && anim != Anim.HIT) {
                return;
            }
            oneShot = anim == Anim.GUARD ? null : anim;
            current = anim;
            time = 0;
        }

        void update(float delta) {
            time += delta;
            if (oneShot != null && anims[oneShot.ordinal()].isAnimationFinished(time)) {
                oneShot = null;
            }
            if (oneShot == null) {
                Anim base = !fighter.isAlive() ? Anim.DEATH : fighter.isDefending() ? Anim.GUARD : Anim.IDLE;
                if (base != current) {
                    current = base;
                    time = 0;
                }
            }
        }

        void draw() {
            TextureRegion frame = anims[current.ordinal()].getKeyFrame(time);
            game.batch.draw(frame, x - width / 2, y - feetOffset, width, height);
        }

        float headY() {
            return y + headOffset;
        }
    }

    private static final class FloatingText {
        static final float DURATION = 1.1f;
        final String text;
        final float x, y;
        final Color color;
        float time;

        FloatingText(String text, float x, float y, Color color) {
            this.text = text;
            this.x = x;
            this.y = y;
            this.color = color;
        }
    }
}
