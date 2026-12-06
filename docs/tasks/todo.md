# Tâches : Dead Man's Arena, intro (Java orienté objet, tour par tour)

**[A]** Combat & Arène · **[B]** Monde & Interface · **[A+B]** ensemble
Points : S = 1 (quelques heures) · M = 2 (1 à 2 jours). **A = 21 pts · B = 21 pts**
Branches : `feat/<id>-<sujet>` en minuscules, par exemple `feat/a2-turn-order`.

---

## Phase 0 : Fondations, ensemble (une demi-journée, hors points)

- [ ] **0.1 Dépôt** : générer le projet gdx-liftoff (Java 17, Desktop LWJGL3 seulement, package `fr.deadmansarena`), pousser sur `main`, chacun clone et lance `./gradlew lwjgl3:run`
- [ ] **0.2 Conventions** : nommage anglais (voir plan.md), même IDE et même formatage, PR obligatoire et relue par l'autre, pas de commit direct sur `main`
- [ ] **0.3 Valider les formules** et les points « À valider » de plan.md
- [ ] **0.4 Diagramme UML** du `model/` en PlantUML ou Mermaid, dans `docs/uml/`
- [ ] **0.5 Squelettes des contrats** : `Being`, `Stats`, `Stat`, `Race`, `Specialization`, `Action`, `Combat`, `CombatListener` (signatures seulement)
- [ ] **0.6 Faux objets** : A écrit un `Being` de test en dur ; B écrit un faux `Combat` qui renvoie des actions fixes
- [ ] **0.7 Charte express** : résolution, taille des sprites, style, palette, prompt IA de base
- [ ] **0.8 Rythme** : point de 15 min deux fois par semaine
  - Critère : `main` compile, les squelettes sont poussés, aucun import libGDX dans `model/`

### ✅ Checkpoint 0 : chacun part de son côté

---

## Phase 1 : Les règles du monde et du combat (Java pur, testé en JUnit)

| # | Dev A : Combat | Pts | # | Dev B : Monde | Pts |
|---|---|---|---|---|---|
| A1 | **Build et tests** : JUnit 5 branché dans Gradle, un test exemple, `./gradlew test` OK | 1 | B1 | **Charte graphique complète** + `ASSETS.md` | 1 |
| A2 | **`Combat` + `TurnOrder`** : 2 équipes de N êtres, tri par Agility, **IA d'abord en cas d'égalité**, victoire/défaite | 2 | B2 | **Hiérarchie `Stat`** : `TrainableStat`, `LatentStat` + `Stats` ; naissance de 0 à 10, plafond à 100 | 2 |
| A3 | **`Attack`, `Defend`** : formules de dégâts, de réduction et d'esquive de `WorldRules`, au moins 1 de dégâts | 2 | B3 | **Hiérarchie `Race`** : 5 races + `HumanOrigin` ; chaque race donne ses chances (`Elf` : Holy = 0, Aura = 0, Forest > 0) ; Aura tirée seulement si Mana = 0 | 2 |
| A4 | **`Fighter` + `AiStrategy`** : `AggressiveAi` (vise le plus faible), `DefensiveAi` (se protège à faible PV) | 2 | B4 | **`WorldRules` + `BirthGenerator` + `NameGenerator`** : probabilités, fabrique de `Being`, `Random` injectable ; nom de famille tiré selon la race et l'origine (`docs/noms.md`) | 2 |

**Critères Phase 1**
- A : un combat 2 contre 2 se simule en test ; à Agilité égale, l'IA joue en premier ; `Defend` divise les dégâts par 2 ; changer d'`AiStrategy` change le comportement.
- B : sur 10 000 naissances, aucune stat ne dépasse 10, `CHURCH` a toujours Holy > 0, `Elf` a toujours Forest > 0 et Holy = 0, les autres races ont toujours Forest = 0, aucun être n'a à la fois Mana > 0 et Aura > 0, un `Elf` n'a jamais d'Aura, les fréquences restent à ±2 % de `WorldRules` ; même seed ⇒ même être ; `LatentStat` à 0 n'est pas utilisable.

### ✅ Checkpoint 1 : `./gradlew test` passe, on simule un combat entre êtres générés

---

## Phase 2 : Spécialisations et écrans

| # | Dev A | Pts | # | Dev B | Pts |
|---|---|---|---|---|---|
| A5 | **Skills exécutés** : `Heal` (Holy, ou Forest pour un `Elf` ; jamais Mana), `Spell` (Mana), `EmpoweredStrike` et `EmpoweredGuard` (coup renforcé et renfort du corps, alimentés par le don du combattant : Aura, Holy ou Forest, avec un effet visuel propre à chacun) ; réserves de ressources : **pas de régénération pendant un combat, remise au maximum entre deux combats** | 2 | B5 | **Hiérarchie `Specialization`** : `Warrior`, `Dps` (+ `DpsVariant`), `Healer` ; `check(Being)` renvoie `OK` / `WEAK` / `BLOCKED` + raison ; skills de chaque spé | 2 |
| A6 | **`ArenaScreen`** : placement des équipes, animations d'attaque et de dégâts, chiffres flottants (placeholders) | 2 | B6 | **`BirthScreen` + `StoryScreen`** : révélation de la race, de l'origine et des stats ; capture par le Syndicat (textes en anglais) | 2 |
| A7 | **Navigation + `MainMenuScreen`** (Menu → Naissance → Histoire → Cellule → Spé → Arène → Fin), écran game over | 1 | B7 | **`SpecChoiceScreen`** : 3 cartes, option bloquée grisée avec sa raison, avertissement si `WEAK` | 1 |
| | | | B8 | **UI du combat** : menu d'actions et de skills, choix de la cible, HUD (PV, ressources, ordre des tours), branché sur `CombatListener` | 2 |

**Critères Phase 2**
- Un `Human` `COMMONER` sans Holy ne peut pas choisir `Healer` ; un `Elf` le peut toujours ; un Mage à 0 Mana est `BLOCKED`, à 1 il est autorisé, à 3 ou moins il est `WEAK`.
- Une ressource dépensée ne revient pas pendant le combat, mais elle est pleine au combat suivant.
- Une partie complète se joue de bout en bout sans relancer le jeu.

### Exploration : la cellule (en parallèle de la phase 2)

| # | Dev A | Pts | # | Dev B | Pts |
|---|---|---|---|---|---|
| E1 | **`CellScreen`** : chargement de la carte Tiled (`cell.tmx`), caméra qui suit le joueur, couches « collision » et « interaction » lues depuis la carte | 2 | E3 | **Interactions** : interface `Interactable` + `Bed`, `Bucket`, `Guard`, `CellDoor` ; message « [E] Interagir » à proximité ; boîte de dialogue Scene2D | 2 |
| E2 | **Déplacement** : ZQSD (et flèches), collisions avec murs et meubles, animation de marche en 4 directions | 2 | E4 | **Assets d'exploration** : tileset de la cellule et objets, sprites 4 directions des personnages jouables et du garde (PixelLab « Characters ») | 2 |

**Critères Exploration**
- On se déplace en ZQSD sans traverser les murs ni le lit ; le sprite regarde dans la bonne direction.
- Près d'un objet, « [E] » s'affiche ; parler au garde ouvre la porte, qui mène à `SpecChoiceScreen`.
- Ajouter un nouvel objet utilisable = une nouvelle classe qui implémente `Interactable`, sans toucher au reste.

### ✅ Checkpoint 2 : l'intro se joue de bout en bout, cellule comprise (placeholders acceptés)

---

## Phase 3 : Arène, tutoriel, assets et finition

| # | Dev A | Pts | # | Dev B | Pts |
|---|---|---|---|---|---|
| A8 | **Vagues** : 3 combats + champion, ennemis créés par `BirthGenerator`, écran « to be continued » | 1 | B9 | **Assets personnages** : sprite et portrait des 5 races, icônes des skills | 2 |
| A9 | **Tutoriel** : dans la cellule (se déplacer, interagir) puis dans l'arène (1er tour, 1er skill, 1re défense…), déclenché par les événements | 1 | B10 | **Assets UI** : cadres, boutons, barres, police gothique, fonds de l'histoire, skin Scene2D (Skin Composer) | 1 |
| A10 | **Assets arène** : décor, effets de coups, sorts et soins | 2 | | | |
| A11 | **Son** : musique d'arène, impacts, foule, sorts | 1 | | | |

### ✅ Checkpoint final (ensemble, hors points)
- [ ] UML final + Javadoc : chacun documente ses propres packages
- [ ] Équilibrage dans `WorldRules` : chaque race × spé jouée au moins une fois
- [ ] Toutes les sources d'assets notées dans `ASSETS.md`
- [ ] **`CutsceneScreen`** (cinématiques par le code, pas de vidéo) : images de `assets/cutscenes/`, zoom ou glissement lent, fondus entre les plans, texte de narration en bas, musique et sons de `docs/cinematiques/references/sons/`. Script : `docs/cinematiques/SCRIPTS.md`
  - **Décidé le 2026-11-11 :** voix off **ElevenLabs** sur chaque plan (liste et réglages : `docs/cinematiques/VOIX_OFF.md`, fichiers dans `assets/voice/`) ; **plans animés par morceaux** (niveau 2) surtout pour la capture : une zone de 256×256 du plan est animée avec PixelLab et posée au même endroit par-dessus l'image. Essai fait : `assets/cutscenes/anim/c2_p5_torch_0..8.png`, posé en (800, 400) en pixels de l'image (depuis le haut).
  - Niveau 3 (vraies scènes jouées avec les sprites) : seulement après le rendu.
- [ ] **Marche des sprites de combat** : juger dans le jeu, avec le déplacement. Si l'effet « moonwalk » reste visible (soigneur, mage), redemander une marche sur 8 images, avec une jambe un peu plus foncée que l'autre
- [x] **Tri des assets** (fait le 2026-11-04) : supprimer les inutilisés — `assets/ui/button_glow.png`, `button_highlight.png`, `button_selected.png`, `main_menu_mockup.png`, les planches remplacées, et faire le ménage dans `docs/archives-assets/` et `docs/assets-production/`
- [ ] Aucun crash, tous les tests passent

---

## Total des points
| | Ph.1 | Ph.2 | Exploration | Ph.3 | **Total** |
|---|---|---|---|---|---|
| A | 7 | 5 | 4 | 5 | **21** |
| B | 7 | 7 | 4 | 3 | **21** |

---

## Qui possède quoi
| Zone (sous `fr/deadmansarena/`) | Propriétaire |
|------|--------------|
| `model/stat`, `model/race`, `model/specialization`, `model/world` | B |
| `model/being` | B (A ajoute `Fighter`) |
| `model/combat`, `model/action` | A |
| `game/screen/ArenaScreen`, `MainMenuScreen`, navigation, `game/tutorial`, `game/audio` | A |
| `game/screen/BirthScreen`, `StoryScreen`, `SpecChoiceScreen`, `game/ui` | B |
| `game/screen/CellScreen`, `game/exploration` (déplacement, collisions, carte) | A |
| `game/exploration/interaction` (`Interactable` et ses classes), boîte de dialogue | B |
| `assets/maps` (`cell.tmx`), `assets/tiles`, `assets/characters_topdown` | B |
| `assets/arena`, `assets/fx`, `assets/sfx`, `assets/music` | A |
| `assets/characters`, `assets/ui`, `assets/fonts` | B |
