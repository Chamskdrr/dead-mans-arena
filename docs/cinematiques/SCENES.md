# Cinématiques jouées en jeu (niveau 3)

Décidé le 2026-11-11 : les cinématiques de la capture, de l'entrée dans l'arène et de la fin sont **jouées par le moteur**, comme dans The Escapists ou les RPG classiques : **caméra fixe**, un décor en vue de dessus, des personnages qui marchent, s'arrêtent, se tournent, avec la **voix off** et des sons.

**La légende (cinématique 1) est à revoir** : elle devra peut-être donner plus de contexte sur le monde. Tant qu'elle n'est pas réécrite, on ne génère plus ses voix off (4 sont déjà faites : `c1_01` à `c1_04`, peut-être à refaire).

**Héros :** toujours le **voyageur encapuchonné** (`assets/characters_topdown/hooded_traveler.png`). On ne voit ni sa race ni son sexe : la même scène marche pour tous les joueurs.

**Repères :** les décors font 640 × 360 et sont affichés en 1280 × 720 (×2). Les positions ci-dessous sont **en pixels de l'écran 1280 × 720, mesurées depuis le haut** (comme sur l'image). Dans libGDX, `y_libgdx = 720 - y`. Positions approximatives : à ajuster en jeu.

**Vitesses :** marche normale ≈ 90 px/s, marche rapide (gardes qui surgissent) ≈ 160 px/s. Animation de marche : 9 images, ≈ 12 images/s.

---

## Cinématique 2 — « La capture » (≈ 32 s)
*Juste après l'écran de naissance. Décor : `assets/cutscenes/scenes/c2_road.png` (route au crépuscule, buissons épineux).*

| # | Temps | Ce qui se passe à l'écran | Voix off / son |
|---|---|---|---|
| 1 | 0 – 1 s | Fondu depuis le noir. Route vide, vent. | Son : vent léger |
| 2 | 1 – 7 s | Le **voyageur** entre par la gauche (0, 400) et marche vers la droite, puis suit la route jusqu'au carrefour : (360, 400) → (480, 330) → (800, 380). | `c2_01` *Tu n'étais qu'un voyageur de plus sur les routes des Terres d'Iblis.* |
| 3 | 7 – 10 s | Il continue jusqu'à (860, 390). Le **buisson du haut** (790, 290) **tremble** (petit secouement de 2 px). | `c2_02` *On dit que le diable a quitté ces terres. Ses chasseurs, eux, sont restés.* — son : froissement de feuilles |
| 4 | 10 – 11,5 s | Le voyageur **s'arrête** et se tourne **vers le haut** (vers le buisson). | Silence |
| 5 | 11,5 – 14 s | **3 gardes surgissent** en marche rapide : du buisson du haut (790, 290) → (860, 330) ; du buisson du bas (790, 510) → (860, 450) ; du buisson de gauche (490, 410) → (760, 390), qui coupe la retraite. | Son : lames tirées du fourreau |
| 6 | 14 – 16 s | Le voyageur se tourne **à gauche**, puis **à droite** : il est encerclé. Les gardes font un dernier pas vers lui. | — |
| 7 | 16 – 17 s | **Coup** : l'écran **tremble** (0,3 s), flash blanc d'une image, puis **noir**. | Son : `assets/sfx/sword_armor_impact.mp3` |
| 8 | 17 – 21 s | Noir. | `c2_03` *Le Syndicat ne tue pas ce qui peut rapporter.* |
| 9 | 21 – 26 s | **Image fixe** `assets/cutscenes/c2_p4.png` (le sceau de cire sur le contrat), zoom lent. | `c2_04` *Ainsi débute ton histoire. Comme tant d'autres avant toi… dans les arènes d'Iblis.* |
| 10 | 26 – 31 s | Retour sur la route, **de nuit** (même décor teinté en bleu sombre). Les 3 gardes **escortent** le voyageur (un devant, deux derrière) du carrefour (860, 390) vers la sortie de droite (1280, 400), sans se presser. | `c2_05` *Direction : l'arène.* |
| 11 | 31 – 32 s | Fondu au noir. | Son : porte de fer qui claque |

**Pourquoi ce découpage :** la voix off raconte, les personnages **montrent**. La violence (le coup) se passe dans le noir et le son, comme souvent dans les jeux : c'est plus fort et ça évite une animation de chute qu'on n'a pas.

**Ce qu'on a déjà :** le décor, le voyageur, le garde (utilisé 3 fois), l'image du sceau, le son d'impact.
**Ce qui manque :** les sons de vent, de feuilles, de lames tirées et de porte de fer (`docs/cinematiques/references/sons/SONS.md`), et les 5 voix off `c2_01` à `c2_05`.

---

## Cinématique 3 — « L'entrée dans l'arène » (≈ 25 s) — à détailler
*Après la cellule, quand le garde ouvre la porte.*
- **Décor à créer :** le couloir sous l'arène, vu de dessus, avec la herse au bout (une seule image).
- Le garde marche devant, le voyageur suit, de bas en haut du couloir. Voix off `c3_01`, `c3_02`.
- La herse se lève (2 ou 3 images d'animation, ou simplement un déplacement vers le haut par le code), lumière blanche au bout.
- Fondu sur l'arène (`assets/backgrounds/arena_background.png`, vue de côté) avec le bruit de la foule. Voix off `c3_03`, `c3_04`, puis « *Combats.* » et le premier combat commence.

## Cinématique 4 — « Fin de l'intro » (≈ 30 s) — à détailler
*Après la victoire contre le Champion.*
- Se joue **dans l'arène, en vue de côté**, avec les sprites de combat : le Champion à genoux (dernière image de sa planche de mort), le joueur debout.
- La foule se tait (on coupe le son de la foule d'un coup), voix off `c4_01`, `c4_02`.
- Image fixe de la loge et de la main gantée (`c4_p3`, `c4_p4`), voix off `c4_03`, `c4_04`.
- Deux gardes viennent chercher le joueur et l'emmènent hors de l'écran, voix off `c4_05`, puis « *À suivre.* » sur l'emblème du Syndicat.

---

## Côté code (pour plus tard)
Une seule classe d'écran, `CutsceneScreen`, qui joue une **liste d'étapes** les unes après les autres :
- un **acteur** = une planche de sprites (4 directions × 9 images), une position, une direction ;
- des **étapes** simples : `walkTo(acteur, x, y, vitesse)`, `face(acteur, direction)`, `wait(secondes)`, `voice(fichier)`, `sound(fichier)`, `shake(secondes)`, `fadeToBlack(secondes)`, `showImage(fichier, secondes)`, `tint(couleur)`.
- certaines étapes se jouent **en même temps** (les 3 gardes qui surgissent ensemble).

Chaque cinématique devient alors une simple liste d'étapes, facile à régler et à relire.
