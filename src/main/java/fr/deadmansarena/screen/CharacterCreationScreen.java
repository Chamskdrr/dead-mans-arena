package fr.deadmansarena.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import fr.deadmansarena.DeadMansArena;
import fr.deadmansarena.cutscene.CutsceneScripts;
import fr.deadmansarena.model.being.Gender;
import fr.deadmansarena.model.being.Player;
import fr.deadmansarena.model.stat.StatType;
import fr.deadmansarena.model.world.Birth;
import fr.deadmansarena.model.world.CharacterCreation;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/**
 * L'écran de naissance : il montre au joueur l'être qu'il vient de devenir, puis le laisse choisir son prénom et son sexe.
 *
 * <p><b>Règle du monde :</b> la race et les stats sont tirées au hasard ; le joueur ne les choisit pas.
 * Il choisit seulement son prénom et son sexe (le sexe tiré n'est qu'une proposition). La spécialisation
 * se choisira plus tard, à l'armurerie.</p>
 *
 * <p><b>Déroulé :</b></p>
 * <ul>
 *   <li>une pop-up demande d'abord le prénom : tant qu'elle est ouverte, seules les lettres comptent ;</li>
 *   <li>Entrée ferme la pop-up (si le prénom n'est pas vide), puis Q/D ou ← → changent le sexe ;</li>
 *   <li>Entrée une seconde fois crée le joueur ; Échap revient au menu à tout moment.</li>
 * </ul>
 *
 * <p><b>Mise en page (1280 × 720, y = 0 en bas) :</b> le décor du lieu de naissance de la race en fond,
 * un panneau à gauche (portrait, prénom, race, sexe), un panneau à droite (stats en crans), le titre en haut
 * et les touches en bas.</p>
 *
 * <p>La logique (tirage, validation, nom complet) est dans {@link CharacterCreation} : cet écran ne fait
 * qu'afficher et lire le clavier.</p>
 */
public class CharacterCreationScreen extends ScreenAdapter {
    /**
     * Longueur maximale du prénom, pour qu'il tienne à l'écran.
     */
    private static final int MAX_NAME_LENGTH = 16;

    /**
     * Le jeu : il fournit le pinceau ({@code game.batch}) et permet de changer d'écran.
     */
    private final DeadMansArena game;
    /**
     * Le « cerveau » de l'écran : il tire la naissance dès sa création, puis fabrique le joueur.
     */
    private final CharacterCreation creation = new CharacterCreation(new Random());
    /**
     * La police par défaut de libGDX, pour tous les textes de l'écran.
     */
    private final BitmapFont font = new BitmapFont();
    /** La musique de la naissance, en boucle : « Song of the Ancients » (voir SONS.md). */
    private final Music music = Gdx.audio.newMusic(Gdx.files.internal("music/birth_song_of_the_ancients.mp3"));

    // --- Images de l'interface ---
    /**
     * Un cran plein d'une barre de stat (un point de stat).
     */
    private final Texture pipFull = new Texture("ui/pip_full.png");
    /**
     * Un cran vide d'une barre de stat (un point que l'être n'a pas).
     */
    private final Texture pipEmpty = new Texture("ui/pip_empty.png");
    /**
     * Le cadenas d'un don « scellé à vie » (un don à 0 est perdu pour toujours).
     */
    private final Texture lock = new Texture("ui/lock.png");
    /**
     * Le décor du lieu de naissance : il dépend de la race tirée (forge naine, forêt elfique…).
     */
    private final Texture background;
    /**
     * Le cadre des panneaux. Un {@link NinePatch} coupe l'image en 9 morceaux : les 4 coins (16 px)
     * ne bougent pas, les bords et le centre s'étirent. Une seule image sert donc pour tous les panneaux.
     */
    private final NinePatch panel = new NinePatch(new Texture("ui/panel_frame.png"), 16, 16, 16, 16);
    /**
     * Le portrait de la race, un par sexe (chargés tous les deux dès le début) :
     * le portrait affiché suit le sexe sélectionné, sans temps de chargement.
     */
    // EnumMap : une Map dont les clés sont les valeurs d'un enum ; plus légère et plus rapide qu'une HashMap,
    // et rangée dans l'ordre de l'enum. On lui donne la classe de l'enum (Gender.class) pour qu'elle connaisse ses clés
    private final Map<Gender, TextureRegion> silhouettes = new EnumMap<>(Gender.class);

    // --- Ce que le joueur choisit ---
    /**
     * Le sexe choisi : au départ celui tiré à la naissance, puis celui que le joueur sélectionne.
     */
    private Gender gender;
    /**
     * Le prénom en cours de saisie.
     */
    private String firstName = "";
    /**
     * {@code true} tant que la pop-up du prénom est ouverte : elle bloque les autres touches.
     */
    private boolean typingName = true;

    /**
     * Tire la naissance du futur joueur, puis charge les images qui dépendent de sa race.
     *
     * @param game le jeu, pour son pinceau et pour changer d'écran
     */
    public CharacterCreationScreen(DeadMansArena game) {
        this.game = game;
        // Le sexe tiré au sort sert de proposition de départ
        this.gender = creation.getBirth().gender();
        // Le décor change selon la race : « backgrounds/birth_dwarf.png » pour un nain, etc.
        this.background = new Texture("backgrounds/birth_" + creation.getBirth().race().getAssetName() + ".png");
        // Un portrait par sexe, par exemple « portraits/dwarf_male.png » et « portraits/dwarf_female.png »
        for (Gender g : Gender.values()) {
            Texture portrait = new Texture("portraits/" + creation.getBirth().race().getAssetName()
                    + "_" + g.name().toLowerCase() + ".png");
            // Le portrait (512 px) est affiché plus petit : le filtre Linear l'adoucit au lieu de le rendre dentelé
            portrait.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            // Sans nombres, le TextureRegion prend toute l'image
            silhouettes.put(g, new TextureRegion(portrait));
        }
    }

    /**
     * Appelé à chaque image (60 fois par seconde) : lit le clavier, puis dessine tout l'écran.
     * Ce qu'on dessine en dernier passe par-dessus le reste.
     *
     * @param delta le temps écoulé depuis l'image d'avant, en secondes
     */
    @Override
    public void render(float delta) {
        // 1. Échap : retour au menu (on libère cet écran, puis on arrête de dessiner)
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MainMenuScreen(game));
            dispose();
            return;
        }

        // 2. Entrée : ferme la pop-up, ou crée le joueur. « else if » : un seul appui ne fait pas les deux à la fois
        if (typingName && Gdx.input.isKeyJustPressed(Input.Keys.ENTER) && creation.canCreate(firstName)) {
            typingName = false;
        } else if (!typingName && Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            Player player = creation.create(firstName, gender);
            // La cinématique de la capture, puis la cellule (créée seulement à la fin de la cinématique)
            // « () -> new CellScreen(game, player) » est une lambda : une petite fonction sans paramètre, rangée dans
            // un Supplier. La cellule n'est PAS créée maintenant : la cinématique appellera cette fonction à sa fin
            game.setScreen(new CutsceneScreen(game, CutsceneScripts.capture(), CutsceneScripts.CAPTURE_MUSIC,
                    () -> new CellScreen(game, player)));
            // Cet écran n'est plus affiché : on libère ses images et sa musique, puis on ne dessine plus rien
            dispose();
            return;
        }

        // 3. Q/D ou ← → : change le sexe, seulement quand la pop-up est fermée (sinon taper « Dorian » changerait le sexe).
        //    Les parenthèses autour des 4 touches sont obligatoires : && passe avant ||.
        //    (libGDX nomme les touches comme sur un clavier QWERTY : Keys.A est la touche Q d'un clavier AZERTY)
        if (!typingName && (Gdx.input.isKeyJustPressed(Input.Keys.LEFT)
                || Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)
                || Gdx.input.isKeyJustPressed(Input.Keys.A)
                || Gdx.input.isKeyJustPressed(Input.Keys.D))) {
            gender = gender == Gender.MALE ? Gender.FEMALE : Gender.MALE;
        }

        // 4. Dessiner (y = 0 en bas de l'écran ; tout se dessine entre begin() et end())
        ScreenUtils.clear(0, 0, 0, 1);
        Birth birth = creation.getBirth();

        game.batch.begin();

        // 4a. Le fond et les deux panneaux (dessinés en premier : ils sont tout en dessous)
        game.batch.draw(background, 0, 0, 1280, 720);
        panel.draw(game.batch, 80, 170, 360, 470);    // panneau de gauche : l'identité
        panel.draw(game.batch, 500, 170, 700, 470);   // panneau de droite : les stats

        // 4b. Le portrait du sexe choisi, en haut du panneau de gauche
        game.batch.draw(silhouettes.get(gender), 140, 370, 240, 228);

        // 4c. Le titre et la barre des touches, centrés sur toute la largeur (0 → 1280)
        font.draw(game.batch, "Naissance", 0, 690, 1280, Align.center, false);
        font.draw(game.batch, "Q / D : sexe      Entrée : commencer l'aventure      Échap : menu", 0, 80, 1280, Align.center, false);

        // 4d. L'identité, centrée dans le panneau de gauche (x = 80, largeur 360)
        font.draw(game.batch, firstName, 80, 330, 360, Align.center, false);
        font.draw(game.batch, birth.race().getDisplayName(), 80, 300, 360, Align.center, false);
        font.draw(game.batch, "<  " + gender.getDisplayName() + "  >", 80, 270, 360, Align.center, false);

        // 4e. Le corps : les 4 premières stats de StatType (Force, Vitalité, Agilité, Endurance),
        //     chacune avec son nom, 10 crans (pleins jusqu'à sa valeur) et sa valeur en chiffre
        font.draw(game.batch, "Corps", 540, 610);
        for (int i = 0; i < 4; i++) {
            StatType type = StatType.values()[i];
            int value = birth.stats().get(type);
            float y = 570 - i * 40;                  // chaque ligne 40 px plus bas
            font.draw(game.batch, type.getDisplayName(), 540, y);
            for (int j = 0; j < 10; j++) {
                // le cran n° j est plein si j < valeur (Force 7 : crans 0 à 6 pleins, 7 à 9 vides) ;
                // y - 14 : le texte se dessine vers le bas depuis y, l'image vers le haut, on aligne les deux
                game.batch.draw(j < value ? pipFull : pipEmpty, 720 + j * 20, y - 14);
            }
            font.draw(game.batch, String.valueOf(value), 1140, y);
        }

        // 4f. Les dons : les 4 dernières stats (Mana, Aura, Holy, Forêt).
        //     Un don à 0 est perdu à vie : on affiche un cadenas et « Scellé à vie » au lieu des crans.
        font.draw(game.batch, "Dons", 540, 400);
        for (int i = 4; i < 8; i++) {
            StatType type = StatType.values()[i];
            int value = birth.stats().get(type);
            float y = 360 - (i - 4) * 40;            // i - 4 : la première ligne des dons repart de 360
            font.draw(game.batch, type.getDisplayName(), 540, y);
            if (value == 0) {
                game.batch.draw(lock, 720, y - 14);
                font.draw(game.batch, "Scellé à vie", 745, y);
            } else {
                for (int j = 0; j < 10; j++) {
                    game.batch.draw(j < value ? pipFull : pipEmpty, 720 + j * 20, y - 14);
                }
                font.draw(game.batch, String.valueOf(value), 1140, y);
            }
        }

        // 4g. La pop-up du prénom, dessinée en dernier pour passer par-dessus tout le reste
        if (typingName) {
            // Voile : on redessine le fond teinté en noir à 70 % sur tout l'écran, puis on remet la couleur normale
            // (sans setColor(1, 1, 1, 1), tout ce qui suit serait noir aussi)
            game.batch.setColor(0, 0, 0, 0.7f);
            game.batch.draw(background, 0, 0, 1280, 720);
            game.batch.setColor(1, 1, 1, 1);

            // Le cadre centré (640 - 500 / 2 = 390) et ses 3 lignes centrées dans sa largeur ; « _ » sert de curseur
            panel.draw(game.batch, 390, 270, 500, 180);
            font.draw(game.batch, "Comment t'appelles-tu ?", 390, 410, 500, Align.center, false);
            font.draw(game.batch, firstName + "_", 390, 370, 500, Align.center, false);
            font.draw(game.batch, "Entrée pour valider", 390, 315, 500, Align.center, false);
        }
        game.batch.end();
    }

    /**
     * Appelé quand l'écran s'affiche : lance la musique et branche un écouteur qui reçoit chaque caractère tapé (patron Observateur :
     * libGDX prévient l'écouteur à chaque touche). Il écrit le prénom (lettres seulement, accents compris,
     * {@value #MAX_NAME_LENGTH} au plus) et efface avec Retour arrière.
     */
    @Override
    public void show() {
        music.setLooping(true);
        music.setVolume(0.2f);
        music.play();

        // Classe anonyme : un InputAdapter créé sur place, dont on remplace seulement keyTyped
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyTyped(char character) {
                // Pop-up fermée : on ne s'occupe pas de la touche (les autres contrôles la lisent dans render)
                if (!typingName) {
                    return false;
                }
                if (character == '\b' && !firstName.isEmpty()) {
                    // '\b' = Retour arrière : on garde tout sauf la dernière lettre
                    firstName = firstName.substring(0, firstName.length() - 1);
                } else if (Character.isLetter(character) && firstName.length() < MAX_NAME_LENGTH) {
                    // Une lettre : on l'ajoute à la fin (chiffres, symboles et Entrée sont ignorés)
                    firstName = firstName + character;
                }
                return true; // « j'ai traité cette touche »
            }
        });
    }

    /**
     * Appelé quand on quitte l'écran : coupe la musique et débranche l'écouteur du clavier, pour qu'il n'écrive plus dans un écran fermé.
     */
    @Override
    public void hide() {
        music.stop();
        Gdx.input.setInputProcessor(null);
    }

    /**
     * Libère de la mémoire tout ce que l'écran a créé avec {@code new} : la police et toutes les images.
     * libGDX ne le fait pas tout seul quand on change d'écran.
     */
    @Override
    public void dispose() {
        music.dispose();
        font.dispose();
        background.dispose();
        panel.getTexture().dispose();
        pipFull.dispose();
        pipEmpty.dispose();
        lock.dispose();
        // Un TextureRegion n'est qu'un découpage : c'est sa texture qu'il faut libérer
        for (TextureRegion silhouette : silhouettes.values()) {
            silhouette.getTexture().dispose();
        }
    }
}
