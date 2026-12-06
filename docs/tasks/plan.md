# Plan : Dead Man's Arena (intro, RPG 2D, Java orienté objet + libGDX)

Dépôt : https://github.com/EpitechMscProPromo2029/T-JAV-501-NCY-5-1-2d_game-4 (vide au 2026-11-02)

## Périmètre (MVP = l'intro seulement)
1. Menu principal.
2. Naissance du joueur : race et sous-type **tirés au hasard selon les règles du monde**.
3. Courte scène d'histoire : capture par **le Syndicat** (*the Syndicate*), réduit en esclavage.
4. **La cellule, en exploration libre (ZQSD)** : le joueur se déplace dans sa petite cellule (lit, seau, barreaux), interagit avec les objets et le garde (touche E). C'est le tutoriel des déplacements. Le garde ouvre la porte : direction l'arène.
5. **L'armurerie, juste avant l'arène (vue de dessus, même système que la cellule)** : le joueur choisit sa spécialisation en prenant une arme (touche E) : bouclier = Guerrier, épée = DPS, bâton = Mage, relique = Soigneur. Une arme BLOCKED refuse d'être prise et dit pourquoi ; une arme WEAK prévient avant de confirmer.
6. Combats **au tour par tour** : 3 combats puis un champion. C'est le tutoriel du combat.
7. Fin de l'intro (écran « to be continued »).

Enchaînement des écrans : `MainMenuScreen` → `CharacterCreationScreen` (naissance, prénom, sexe) → `StoryScreen` → `CellScreen` → `ArmoryScreen` (spécialisation) → `ArenaScreen` → `EndScreen`.

Hors périmètre : mode duo (plus tard), entraînement des stats, monde ouvert, sauvegarde, inventaire.

## Conventions de nommage : tout en anglais
| Élément | Règle | Exemple |
|---------|-------|---------|
| Packages, dossiers, fichiers d'assets, branches | anglais, **minuscules** | `fr.deadmansarena.model.race`, `assets/characters/elf_idle.png`, `feat/b2-stats` |
| Classes, interfaces, enums | anglais, `PascalCase` (convention Java) | `LatentStat`, `BirthGenerator` |
| Méthodes, variables | anglais, `camelCase` | `takeDamage()`, `maxHp` |
| Constantes, valeurs d'enum | anglais, `UPPER_SNAKE_CASE` | `MAX_STAT`, `SOUTH_BARBARIAN` |
| Textes affichés en jeu | anglais | « You were born a dwarf… » |

> « Tout en minuscules » s'applique aux packages, fichiers et branches. Pour les classes et méthodes, garder la casse Java standard : c'est ce qu'un correcteur attend en Java orienté objet.

### Messages de commit : Conventional Commits 1.0.0
Référence : https://www.conventionalcommits.org/en/v1.0.0/ (adoptée le 2026-11-16, pour les deux développeurs).

```
<type>(<portée>): <description courte>

<corps facultatif : pourquoi, et ce qui n'est pas évident>
```

- **type** (obligatoire, en minuscules) :

| Type | Quand | Exemple |
|---|---|---|
| `feat` | nouvelle fonctionnalité ou nouveau contenu de jeu | `feat(screen): ajoute la pop-up du prénom` |
| `fix` | correction d'un bug | `fix(combat): corrige le package de Fighter` |
| `test` | ajout ou correction de tests seulement | `test(model): couvre chooseSpecialization` |
| `docs` | documentation seulement (plan, scripts, Javadoc seule) | `docs(cutscene): réécrit la réplique du sceau` |
| `refactor` | réorganisation du code sans changer ce qu'il fait | `refactor(model): Being utilise WorldRules.maxHp` |
| `style` | mise en forme seulement (espaces, indentation) | `style(screen): reformate CharacterCreationScreen` |
| `chore` | maintenance : build, renommages de fichiers, ménage | `chore(assets): renomme les sprites en <spe>_<sexe>.png` |

- **portée** (recommandée) : la partie du jeu touchée : `model`, `screen`, `combat`, `cutscene`, `exploration`, `assets`, `build`.
- **description** : en français, à l'impératif, en minuscule, sans point final, 72 caractères au plus. Elle complète « ce commit… » (« ajoute », « corrige », « renomme »).
- **Un commit = un seul type.** Si un changement en mélange plusieurs, le couper en plusieurs commits.
- **Changement qui casse l'existant** (par exemple une méthode publique dont la signature change et que l'autre développeur utilise) : `!` avant les deux-points, et une ligne `BREAKING CHANGE: …` dans le pied. Exemple : `feat(model)!: Player naît sans spécialisation`.

## Principe clé : ce sont les règles du **monde**, pas du joueur
Races, stats, stats latentes, soin et probabilités s'appliquent à **tous les êtres** : joueur, ennemis, futurs PNJ.
- Les adversaires de l'arène sont d'autres esclaves du Syndicat, **générés avec le même `BirthGenerator`**.
- Un joueur est un `Being` comme les autres ; seule sa façon de choisir ses actions diffère (UI au lieu d'IA).

## Règles du monde

### Échelle des stats
- **À la naissance** : chaque stat est tirée entre **0 et 10**.
- **Ensuite** : une stat peut monter jusqu'à **100** (par l'entraînement, plus tard).
- Constantes : `WorldRules.BIRTH_STAT_MAX = 10`, `WorldRules.STAT_MAX = 100`.

### Stats
| Stat (`StatType`) | Type | Règle |
|------|------|-------|
| `STRENGTH` | Entraînable* | Dégâts physiques |
| `VITALITY` | Entraînable* | PV max |
| `AGILITY` | Entraînable* | Initiative (ordre des tours), esquive |
| `ENDURANCE` | Entraînable* | = Résistance : réduit les dégâts subis |
| `MANA` | Latente | 0 à la naissance → verrouillée à vie. Ne soigne jamais : magie offensive. Vient de l'extérieur (don de Chronos) |
| `AURA` | Latente | 0 à la naissance → verrouillée à vie. **Toujours 0 si Mana > 0, et toujours 0 chez l'elfe.** Vient de l'être : renforce le corps (lames d'aura, renforcement). Ressource des compétences du Guerrier et du DPS physique. Entraînement plus lent que les stats physiques (hors intro). Chaque être a une **couleur d'Aura** tirée à la naissance (cosmétique) |
| `HOLY` (pouvoir sacré) | Latente | 0 à la naissance → verrouillée à vie. Soin des non-elfes, **et** renfort du Guerrier (bouclier de lumière) et du DPS physique (frappe consacrée) ; **toujours 0 chez l'elfe** |
| `FOREST` (pouvoir de la forêt) | Latente | **Jamais 0 chez l'elfe, toujours 0 (donc verrouillée) chez les autres races.** Soin des elfes, **et** renfort du Guerrier (peau d'écorce) et du DPS physique (épines et lianes) |

\* Peut démarrer à 0. Pas d'entraînement dans l'intro.

### Races
| Race | Classe | Bonus | Malus | Soin possible via |
|------|--------|-------|-------|-------------------|
| Humain | `Human` | Équilibré | — | Holy |
| Barbare du Sud (pirate) | `SouthBarbarian` | Vitality, Agility | — | Holy |
| Barbare du Nord (tribu) | `NorthBarbarian` | Vitality, Strength | — | Holy |
| Elfe | `Elf` | Agility, Forest | Vitality | Forest (jamais Holy ; jamais d'Aura) |
| Nain | `Dwarf` | Endurance, Strength | — | Holy |

### Sous-types humains (`HumanOrigin`, tirés au hasard)
| Sous-type | Enum | Part des humains | Holy > 0 | Avantage | Inconvénient |
|-----------|------|------------------|----------|----------|--------------|
| Civil classique | `COMMONER` | 35 % | 15 % | — (voulu : l'humain sans chance) | — |
| Bas-fonds | `GUTTER` | 25 % | 5 % | Agility en bonus | Vitality en malus |
| Mercenaire | `MERCENARY` | 20 % | 15 % | Stats physiques normales tirées de 2 à 10 | — |
| Noblesse déchue | `FALLEN_NOBLE` | 10 % | 15 % | Selon son **royaume** (`Kingdom`, tableau ci-dessous). **5 % sont une lignée pure** | Selon son royaume |
| Église | `CHURCH` | 10 % | **100 %** (3 à 8) | Holy garanti (voulu : privilège rare, sans contrepartie) | — |

#### Royaume d'un noble déchu (`Kingdom`, tiré au hasard : 1/3 chacun)
Chaque royaume a un point fort et un point faible. Sa lignée pure pousse son point fort au maximum de naissance (10).

| Royaume | Enum | Identité | Bonus | Malus | Mana > 0 | Aura > 0 (sans Mana) | Lignée pure (5 %) |
|---------|------|----------|-------|-------|----------|----------------------|-------------------|
| Empire de Veyrath | `VEYRATH` | Survivants des complots et des guerres | Endurance | Agility (vie de cour, armures lourdes) | 30 % (1 à 10) | 30 % | « de Veyrath » : Endurance = 10 |
| Royaume de Draker | `DRAKER` | Chevaliers, sang du libérateur | Strength | Agility | 15 % (1 à 10) | **60 %** | « de Draker » : Strength = 10 et Aura = 10, donc jamais de Mana |
| Royaume de Vaelith | `VAELITH` | Savants et mages | — | Strength | **60 % (4 à 10)** | 30 % | « de Vaelith » : Mana = 10, donc jamais d'Aura |

### Tirage des stats physiques à la naissance
- Normale : 0 à 10 · **Bonus** (race ou origine) : 4 à 10 · **Malus** : 0 à 6 · Mercenaire : 2 à 10 pour les stats normales.
- Moyenne du total physique : barbares, nain, mercenaire ≈ 24 ; elfe et autres humains ≈ 20 (compensé par la magie ou l'origine).

### Probabilités de naissance (valeurs de départ)
- Race : 20 % chacune.
- Holy > 0 : Barbares 8 % · Nain 5 % · Elfe 0 % (Forest à la place) · Humain selon le sous-type (environ 21 % au total) ; valeur de 1 à 3 ou 4 si présent.
- Mana > 0 : Elfe 60 % · Humain 30 % · Barbares 15 % · Nain 10 %.
- Aura > 0 (**tirée seulement si Mana = 0**, jamais pour l'elfe) : Barbares 45 % · Nain 40 % · Humain 30 % (Mercenaire 50 %) ; valeur de 1 à 10 si présente (*chiffres proposés, à valider en jeu*).
- Couleur d'Aura (`AuraColor`, tirée à la naissance) : rouge braise, orange, bleu acier, blanc argenté, noir fumée. Jamais violet, doré ni vert (couleurs du Mana, du Sacré et de la Forêt).

### Spécialisations (choix libre)
| Spé | Classe | Repose sur | Blocage |
|-----|--------|------------|---------|
| Guerrier / Tank | `Warrior` | Strength, Endurance (+ Aura, Holy ou Forest pour les compétences de renfort) | Jamais bloqué ; sans aucun de ces dons, seulement les attaques de base |
| DPS physique | `Dps` + `DpsVariant.PHYSICAL` | Strength, Agility (+ Aura, Holy ou Forest pour les coups renforcés) | Jamais bloqué ; sans aucun de ces dons, seulement les attaques de base |
| DPS Mage | `Dps` + `DpsVariant.MAGE` | Mana | **Possible dès 1 de Mana** ; avertissement si Mana ≤ 3 (*seuil proposé*) ; bloqué à 0 |
| Healer | `Healer` | Holy ou Forest | Bloqué si ni Holy ni Forest n'est utilisable (un elfe ne l'est donc jamais) |

### Règles de combat
- **Ordre des tours** : Agilité décroissante. **En cas d'égalité, l'IA joue en premier.**
- **Ressources** (Mana, Aura, Holy, Forest dépensés par les compétences) : **ne se régénèrent pas pendant un combat**, et reviennent **au maximum entre deux combats**. Les PV aussi (*à confirmer*).

### Exploration (hors combat)
- **Deux vues** : l'exploration est **vue de dessus en 3/4** (déplacement dans 4 directions) ; le combat reste **vu de côté**. On passe de l'une à l'autre en changeant d'écran.
- **Contrôles** : ZQSD pour se déplacer (les flèches aussi), E pour interagir, Échap pour le menu.
- **Carte** : la cellule est dessinée avec l'éditeur **Tiled** (`.tmx`) et chargée par libGDX (`TmxMapLoader`). Une couche d'objets « collision » marque les murs et les meubles, et une couche « interaction » marque les objets utilisables.
- **Interactions** : chaque objet utilisable implémente l'interface `Interactable` (`getPrompt()`, `interact(Player)`). Exemples : `Bed` (souvenir, texte), `Bucket`, `Guard` (dialogue), `CellDoor` (ouverte par le garde après le dialogue → arène).
- **Fiche du personnage** (touche Tab, en exploration) : une pop-up façon inventaire qui affiche proprement le nom, la race, le sexe, les PV, les stats (en français, avec des barres) et la spécialisation une fois choisie. Le même dessin sert à l'écran de création (une seule classe de dessin, réutilisée).
- **Pas de combat dans la cellule** : elle sert seulement à apprendre les déplacements et les interactions, et à poser l'ambiance.

### Formules proposées (à valider, réglées dans `WorldRules`)
Elles fonctionnent avec des stats de 0 à 10 aujourd'hui et restent raisonnables jusqu'à 100.
| Quoi | Formule | Exemple (stat 5) |
|------|---------|------------------|
| PV max | `40 + 6 × vitality` (environ 7 coups pour tuer un être moyen : combats plus longs et spectaculaires) | 70 |
| Dégâts physiques | `2 + 2 × strength` | 12 |
| Dégâts d'un sort | `2 + 3 × mana` | 17 |
| Soin | `3 + 2 × holy` (ou `forest`) | 13 |
| Coup renforcé du DPS (lame d'aura, frappe consacrée, épines) | `2 + 2 × strength + 2 × don` (don = aura, holy ou forest) | 22 |
| Renfort du Guerrier (peau endurcie, bouclier de lumière, peau d'écorce) | Dégâts subis réduits de `don × 3 %` pendant 2 tours | 15 % |

Le Guerrier et le DPS physique utilisent **le plus fort de leurs dons** parmi Aura, Holy et Forest (un être peut avoir de l'Aura et du Holy ; jamais de l'Aura et du Mana). Même formule pour les trois : seul l'effet visuel change.
| Réduction des dégâts | `endurance / (endurance + 20)` | 20 % |
| Chance d'esquive | `min(50 %, agility / (agility + 40))` | 11 % |
| Défendre | Dégâts subis ÷ 2 jusqu'au prochain tour | — |
| Réserve d'une ressource | `3 × stat` points (une compétence coûte de 3 à 6) | 15 |
| Dégâts minimum | Toujours au moins 1 | — |

## Architecture : 100 % Java, orientée objet
- Projet Gradle libGDX **à un seul module** (desktop uniquement) : code dans `src/main/java/fr/deadmansarena/`, lanceur `Launcher.java`.
- `fr.deadmansarena.model` : **Java pur, sans libGDX**, testable en JUnit. Toutes les règles du monde sont ici.
- `fr.deadmansarena.screen` (et autres packages libGDX) : libGDX (écrans, rendu, animations, UI Scene2D, son).
- `fr.deadmansarena.exploration` : déplacement, collisions, carte Tiled, `Interactable` et ses implémentations.
- Aucun JSON écrit à la main : races, spés et compétences sont des classes Java ; les réglages sont dans `WorldRules`.

### Modèle objet
```
model/
├── being/
│   ├── abstract Being              name, race, stats, specialization, hp ; abstract Action chooseAction(Combat)
│   ├── Player extends Being        action fournie par l'UI
│   └── Fighter extends Being       action choisie par une AiStrategy
├── stat/
│   ├── enum StatType               STRENGTH, VITALITY, AGILITY, ENDURANCE, MANA, AURA, HOLY, FOREST
│   ├── abstract Stat               value ; abstract boolean isUsable()
│   ├── TrainableStat               STRENGTH…ENDURANCE : toujours utilisable
│   ├── LatentStat                  MANA, AURA, HOLY, FOREST : inutilisable (verrouillée à vie) si 0
│   └── Stats                       Map<StatType, Stat> ; canHeal() = HOLY ou FOREST utilisable
├── race/
│   ├── abstract Race               abstract Stats rollStats(Random) : chaque race tire ses stats
│   ├── Human (+ enum HumanOrigin)
│   ├── SouthBarbarian, NorthBarbarian, Dwarf   Forest = 0
│   └── Elf                         Holy = 0, Forest > 0
├── specialization/
│   ├── abstract Specialization     Availability check(Being) ; List<Skill> skills()
│   ├── Warrior, Healer
│   ├── Dps (+ enum DpsVariant PHYSICAL, MAGE)
│   └── record Availability         status (OK, WEAK, BLOCKED) + reason
├── action/
│   ├── interface Action            void execute(Being caster, Being target, Combat combat)
│   ├── Attack, Defend
│   └── abstract Skill              cost, resource → Heal, Spell, PowerStrike…
├── combat/
│   ├── Combat                      teams, TurnOrder, state, end
│   ├── TurnOrder                   tri par Agility, l'IA d'abord en cas d'égalité
│   ├── interface CombatListener    onTurnStart, onDamage, onHeal, onDeath, onCombatEnd
│   └── interface AiStrategy        → AggressiveAi, DefensiveAi
└── world/
    ├── WorldRules                  toutes les probabilités, échelles et formules
    ├── BirthGenerator              fabrique de Being (Random injectable)
    └── NameGenerator               nom de famille selon la race et l'origine (prénom choisi par le joueur, tiré pour les ennemis) ; listes dans docs/noms.md
```

**Notions objet visibles** : classes abstraites, héritage, polymorphisme (`Race.rollStats()`, `Stat.isUsable()`, `chooseAction()`), interfaces, encapsulation, enums, records, et 4 patrons : **Fabrique** (`BirthGenerator`), **Stratégie** (`AiStrategy`), **Observateur** (`CombatListener`), **État** (écrans libGDX).

### Les deux contrats à écrire ensemble le jour 1
1. **`Being`, `Stats`, `Stat`, `Race`, `Specialization`** (B fournit, A utilise).
2. **`Combat`, `Action`, `CombatListener`** (A fournit, B utilise pour l'UI).

## Assets (internet ou IA, mélange autorisé)
- Charte graphique commune (résolution, taille des sprites, style, palette, prompt de base).
- `ASSETS.md` : source, auteur et licence de chaque asset.
- Fichiers d'assets en anglais et en minuscules : `elf_idle.png`, `arena_floor.png`, `sfx_hit_01.ogg`.

### Sprites de combat (PixelLab, 64×64, 16 variantes par race)
| Race | Compte PixelLab | Variante retenue (ligne, colonne) |
|------|-----------------|-----------------------------------|
| Nain | utilisateur | à choisir |
| Humain | utilisateur | à choisir |
| Barbare du Nord | utilisateur | à choisir |
| Barbare du Sud (v2, « sauvage ») | collègue | **L1 C3** |
| Elfe | collègue | **L1 C2** |

Les variantes non retenues servent d'ennemis. Prévu ensuite : une version femme de chaque race (elfe et barbare du Sud faites, le 2026-11-02), puis les animations d'attaque et de repos (outil « Animate »). Les coups reçus et la mort se font par le code (flash, tremblement, fondu).

### Sprites d'exploration (vue de dessus)
- Seulement pour les **personnages jouables** (5 races × 2 sexes) et le garde : 4 directions + marche animée, avec l'outil **« Characters »** de PixelLab, en 64×64 pour garder la même échelle.
- Décor de la cellule : un tileset de donjon vu de dessus (sol de pierre, murs, barreaux) et quelques objets (lit de paille, seau, chaîne, torche). À chercher en pack (`top down dungeon tileset`, `prison tileset`) ou à générer avec l'outil « Objects » de PixelLab.

### Règles pour mélanger plusieurs sources
1. **Une source par catégorie** autant que possible : tous les personnages d'un même pack ou d'un même prompt, l'UI d'une autre source, les décors d'une troisième. Un mélange entre catégories se remarque peu ; dans une même catégorie, il se voit tout de suite.
2. **Même taille de pixel et même perspective** (vue de côté ou de 3/4) : ne jamais mettre côte à côte un sprite en 32 px agrandi et un sprite en 64 px.
3. **Une seule palette** : recolorer les assets dans la palette de la charte (palette Lospec + Aseprite ou LibreSprite).
4. **Un filtre global en jeu** (shader de teinte et de vignette) : il harmonise les sources, et le style dark fantasy aide beaucoup.
5. **IA « à partir d'un modèle »** : donner un sprite du pack choisi comme image de référence, pour que les portraits générés gardent le même style.
6. **Licences** : préférer CC0 (Kenney, une partie d'OpenGameArt) ; CC-BY demande de citer l'auteur dans des crédits en jeu ; éviter les licences « pas de redistribution » si le dépôt est public ; vérifier les conditions de l'outil IA utilisé.

## Risques
| Risque | Impact | Parade |
|--------|--------|--------|
| Hiérarchie de classes trop lourde | Moyen | Une sous-classe seulement si le comportement diffère |
| Le contrat change en cours de route | Haut | Toute modification de `Being`, `Combat` ou `Action` passe par une PR relue par les deux |
| Styles d'assets incohérents | Moyen | Charte faite en premier |
| Contraintes du sujet Epitech non prises en compte | Moyen | Relire le sujet T-JAV-501 et ajouter ses exigences à ce plan |

## Exigences du sujet Epitech (2DGame-project v5.0.2)
| Exigence | Où / comment | État |
|----------|--------------|------|
| Jeu en Java respectant la POO, genre riche en entités (un RPG est cité en exemple) | Modèle `model/` (races, spés, actions, combat) | À coder |
| **Game Design Document** complet *avant* d'écrire le code | `docs/gdd.md` (à partir de `resume-du-jeu.md` + ce plan) | **À faire en premier** |
| Diagrammes **UML** montrant les **design patterns** (classes, et aussi séquence/états) | `docs/uml/` (PlantUML) : Fabrique, Stratégie, Observateur, État | À faire |
| **Tests unitaires** de la logique (combat, effets, victoire/défaite) | `src/test/` (JUnit 5) | Configuré, à écrire |
| Exécution **automatisée** des tests | `.github/workflows/ci.yml` (GitHub Actions) | ✅ en place |
| **Couverture** de tests | JaCoCo : `build/reports/jacoco/test/html/` | ✅ en place |
| **Javadoc** complète | `gradlew javadoc` → `build/docs/javadoc/` | ✅ configuré |
| Interface graphique | libGDX (choix d'outil libre) | ✅ |
| Démo jouable (POC) + soutenance | L'intro complète | À faire |

Rappel du sujet : **le gameplay prime sur les graphismes** (« a beautiful shell without substance isn't a game »). Les assets sont prêts : priorité maintenant au GDD, puis au modèle et à ses tests.

## Bonus si le temps le permet
Seulement si l'intro est jouable de bout en bout le **18 novembre** (rendu le 23). Sinon, on coupe sans regret.

### Taverne de fin (après la scène finale)
- **Idée** : une fin calme après l'arène, avec des clins d'œil pour les joueurs.
- **Version mini** : une seule pièce en vue de dessus (même système que la cellule : ZQSD + `Interactable`), 3 ou 4 personnages qui disent une ou deux répliques, et quelques objets à examiner. Pas de quête, pas de choix.
- **Références** : des clins d'œil dans les dialogues ou les noms d'objets, oui ; des personnages, images ou musiques copiés d'autres jeux, non (on fait nos propres versions).
- **Créneau** : 18 et 19 novembre.

## Décisions prises
- Nom : **Dead Man's Arena**. Code, assets et textes en anglais ; packages, fichiers et branches en minuscules.
- Stats de 0 à 10 à la naissance, plafond à 100 ensuite.
- Combat au tour par tour, confirmé pour l'instant (temps réel et ATB écartés).
- Égalité d'Agilité : l'IA joue en premier.
- Assets : plusieurs sources peuvent être mélangées, en suivant les règles de la section Assets.
- Ressources : pas de régénération pendant un combat, retour au maximum entre deux combats.
- Mage possible dès 1 de Mana, bloqué à 0.
- Noblesse déchue et Mercenaire : ni bonus ni malus. Mage = variante du DPS. 3 combats + un champion.
- Tout en Java orienté objet ; duo repoussé à plus tard.
- Hors combat : exploration libre en ZQSD, vue de dessus ; dans l'intro, seulement la cellule.
- Création du joueur : race et stats tirées au hasard (le défi du jeu) ; le joueur choisit son prénom et son sexe (Q/D ou ← →, sans effet sur les stats, seulement sur le nom et l'apparence). Le sexe reste tiré au hasard pour les ennemis. La spécialisation se choisit plus tard, à l'armurerie, en prenant une arme : le `Player` existe donc d'abord sans spécialisation.

## À valider
1. Les formules proposées ci-dessus.
2. Le seuil d'avertissement du Mage (proposé : Mana ≤ 3).
3. Les PV reviennent-ils aussi au maximum entre deux combats ?
4. Le package racine `fr.deadmansarena`.
