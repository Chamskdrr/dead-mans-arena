# Game Design Document : Dead Man's Arena

*RPG 2D dark fantasy en pixel art, au tour par tour. Java orienté objet, libGDX.*
Projet Epitech T-JAV-501, rendu le 23 novembre 2026. Équipe de 2 développeurs.

Ce document décrit le jeu tel qu'il est conçu et codé. Les détails vivent ailleurs :
l'univers dans [`resume-du-jeu.md`](resume-du-jeu.md), les règles chiffrées dans
[`tasks/plan.md`](tasks/plan.md), les cinématiques dans [`cinematiques/SCRIPTS.md`](cinematiques/SCRIPTS.md),
les noms dans [`noms.md`](noms.md), les assets dans [`ASSETS.md`](ASSETS.md) et le modèle dans [`uml/monde.md`](uml/monde.md).

---

## 1. Le jeu en bref

| | |
|---|---|
| **Genre** | RPG 2D : exploration vue de dessus, combat au tour par tour vu de côté |
| **Plateforme** | PC (Windows, macOS, Linux), fenêtre 1280 × 720 |
| **Joueurs** | 1 |
| **Périmètre livré** | L'**introduction** du jeu : de la naissance au champion de l'arène |

**Pitch.** Dans un monde médiéval sombre, tu ne choisis pas qui tu es : **tu nais**. Ta race, ton origine
et tes dons sont tirés au hasard, comme pour n'importe quel être de ce monde. Capturé par **le Syndicat**,
l'organisation criminelle la plus puissante du continent, tu es réduit en esclavage. Ta seule chance de
survivre : combattre dans l'arène.

### Piliers de conception
1. **Les règles du monde, pas du joueur.** Races, stats et dons suivent les mêmes lois pour tous :
   les adversaires de l'arène sont d'autres esclaves, nés avec le même générateur que le joueur.
2. **Le hasard de la naissance est le défi.** On ne construit pas son personnage : on compose avec lui.
   Un humain sans don ne pourra jamais soigner ; un elfe le pourra toujours.
3. **Le choix compte, même contraint.** La spécialisation est libre, mais le jeu explique ce que les dons
   permettent : une voie impossible est refusée avec sa raison, une voie faible demande confirmation.
4. **Une ambiance avant tout.** Lumière de torche, cachot assombri, musique et bruitages : l'intro doit
   faire sentir la chute du personnage.

---

## 2. Univers et histoire

Le continent **Pandragon** était autrefois dominé par les dragons. L'un d'eux, **Chronos**, a offert le
**Mana** aux races ; un héros de Draker, maître de l'**Aura**, les a libérées. Les dragons ont disparu sans
qu'on sache pourquoi. Aujourd'hui, trois royaumes humains, une Église, des elfes, des clans du Nord, des
capitaines du Sud et des nains sans terre se partagent le continent. Au centre-sud, les **Terres d'Iblis**,
nommées d'après le plus cruel des dragons, abritent les arènes que **le Syndicat** continue de faire vivre.

L'univers complet (royaumes, factions, palettes, carte, esclavage selon les territoires) est dans
[`resume-du-jeu.md`](resume-du-jeu.md). Les points volontairement laissés ouverts y sont listés : ils ne
doivent pas être présentés comme des faits.

### Déroulé de l'introduction

| # | Écran | Ce que vit le joueur | État |
|---|---|---|---|
| 1 | Démarrage | L'entrée de l'arène, le titre, un air de piano. Une touche pour commencer | Fait |
| 2 | Menu principal | Nouvelle partie, Continuer, Options, Crédits, Quitter | Fait (seuls Nouvelle partie et Quitter agissent) |
| 3 | Prologue | Un vieil homme éclaire à la torche des fresques en ruine : la légende des dragons, de Chronos et du libérateur | Fait |
| 4 | Naissance | Le tirage : race, origine, stats. Le joueur choisit son prénom et son sexe ; son nom de famille découle de sa naissance | Fait |
| 5 | Cinématique : la capture | Le Syndicat enchaîne le personnage et l'emmène en chariot-cage jusqu'aux Terres d'Iblis | Fait |
| 6 | La cellule | Réveil sous les chaînes. Déplacement libre, collisions, le garde derrière la porte. Tutoriel des déplacements | Fait |
| 7 | L'armurerie | Le joueur choisit sa spécialisation en prenant une arme sur un présentoir | Fait |
| 8 | Cinématique : l'entrée dans l'arène | Le couloir, la herse qui se lève, la foule, la loge du Syndicat | Fait |
| 9 | L'arène | 3 combats au tour par tour, puis le Champion. Tutoriel du combat | En cours (Dev A) |
| 10 | Cinématique : fin de l'intro | Le Champion à genoux, le maître du Syndicat qui remarque le joueur. « À suivre » | Prête, à brancher après le Champion |

Chaque cinématique se passe avec Échap, Entrée ou Espace.

---

## 3. Personnages : les règles de la naissance

### Les stats
Chaque stat est tirée entre **0 et 10** à la naissance et pourra plus tard monter jusqu'à **100**.

| Stat | Type | Rôle |
|---|---|---|
| Force | Entraînable | Dégâts physiques |
| Vitalité | Entraînable | PV max |
| Agilité | Entraînable | Ordre des tours, esquive |
| Endurance | Entraînable | Réduction des dégâts subis |
| Mana | Don | Magie offensive, jamais de soin. Venu de l'extérieur (Chronos) |
| Aura | Don | Renforce le corps. **Jamais** si Mana > 0, jamais chez l'elfe |
| Sacré (Holy) | Don | Soin et bénédiction. Jamais chez l'elfe |
| Forêt | Don | Soin et renfort, **propre aux elfes** et jamais nul chez eux |

**Un don à 0 à la naissance est perdu à jamais.** Les stats entraînables peuvent partir de 0.

### Les races
Une race sur cinq, tirée au hasard, en version homme ou femme.

| Race | Points forts | Particularité |
|---|---|---|
| Humain | Équilibré | 5 origines : Église, noblesse déchue, civil, mercenaire, bas-fonds |
| Barbare du Nord | Vitalité, Force | Clans de Skarn |
| Barbare du Sud | Vitalité, Agilité | Pirates de Varkassa |
| Elfe | Agilité, Forêt | Moins résistant, seul à soigner par la nature |
| Nain | Endurance, Force | Peuple dispersé, très exposé à l'esclavage |

Le noble déchu dépend de son royaume (Veyrath, Draker ou Vaelith), et 5 % d'entre eux naissent d'une
**lignée pure** qui pousse leur point fort à 10. Toutes les probabilités sont dans
[`tasks/plan.md`](tasks/plan.md) et réglées dans `WorldRules`.

---

## 4. Spécialisations : l'armurerie

Le joueur choisit sa voie en s'approchant d'un présentoir et en appuyant sur **E**.
Chaque arme donne une spécialisation, et le jeu vérifie ce que les dons permettent.

| Arme | Spécialisation | Condition |
|---|---|---|
| Bouclier | Guerrier (tank) | Toujours possible. Sans Aura, Sacré ni Forêt : attaques de base seulement (**faible**) |
| Épée | DPS physique | Toujours possible. Même avertissement sans don |
| Bâton | DPS Mage | **Bloqué** à 0 de Mana, **faible** de 1 à 3, normal au-delà |
| Relique | Soigneur | **Bloqué** sans Sacré ni Forêt (donc toujours possible pour un elfe) |

- **Bloquée :** l'arme est refusée, et le jeu affiche pourquoi.
- **Faible :** le jeu prévient ; un second appui sur E confirme.
- **Normale :** l'arme est prise tout de suite.

La herse vers l'arène ne s'ouvre qu'une fois armé.

---

## 5. Le combat

- **Tour par tour**, équipes de plusieurs combattants. L'**Agilité** décide de l'ordre ; à égalité,
  **l'IA joue en premier**.
- **Actions :** attaquer, se défendre (dégâts subis divisés par 2 jusqu'au tour suivant), utiliser une compétence.
- **Compétences :**

  | Compétence | Ressource | Coût | Effet |
  |---|---|---|---|
  | Sort | Mana | 6 | Dégâts magiques |
  | Soin | Sacré, ou Forêt pour l'elfe | 3 | Rend des PV |
  | Coup renforcé | Le meilleur don parmi Aura, Sacré et Forêt | 4 | Coup physique renforcé |

- **Ressources :** pas de régénération pendant un combat, retour au maximum entre deux combats.
  Réserve = 3 × la valeur du don.
- **Ennemis :** des esclaves générés comme le joueur. Deux IA interchangeables : **agressive**
  (vise le plus faible) et **défensive** (se protège quand ses PV baissent).
- **Progression de l'intro :** 3 combats, puis le **Champion du Syndicat**, plus grand et plus fort.

### Formules (`WorldRules`)

| Quoi | Formule | Pour une stat à 5 |
|---|---|---|
| PV max | 40 + 6 × Vitalité | 70 |
| Dégâts physiques | 2 + 2 × Force | 12 |
| Dégâts d'un sort | 2 + 3 × Mana | 17 |
| Soin | 3 + 2 × don | 13 |
| Réduction des dégâts | Endurance / (Endurance + 20) | 20 % |
| Esquive | min(50 %, Agilité / (Agilité + 40)) | 11 % |
| Dégâts minimum | toujours au moins 1 | — |

---

## 6. Exploration et contrôles

L'exploration se fait **vue de dessus en 3/4**, dans des salles fixes. Les collisions ne testent que la
« boîte des pieds » du personnage : sa tête peut passer devant un mur du fond, comme en vraie 3/4.

| Action | Touches |
|---|---|
| Se déplacer | Z Q S D, ou les flèches |
| Interagir | E |
| Menu pause | Échap |
| Passer une cinématique | Échap, Entrée ou Espace |
| Naviguer dans les menus | Z / S ou ↑ / ↓, Entrée pour valider |

Le menu pause fige le joueur et la salle. Il propose Reprendre, Menu principal et Quitter ;
Sauvegarder est affiché en gris, car la sauvegarde est hors périmètre de l'intro.

---

## 7. Interface et écrans

- **Naissance :** fond selon la race, portrait selon le sexe, révélation des stats, pop-up du prénom.
- **Salles :** les indications s'affichent en bas de l'écran (« Épée : E pour prendre ») avec la réponse
  du jeu juste en dessous.
- **Combat (à venir) :** menu d'actions et de compétences, choix de la cible, barres de PV et de
  ressources, ordre des tours.

---

## 8. Direction artistique et son

- **Pixel art dark fantasy :** couleurs ternes et désaturées, ombres profondes, contour sombre.
- **Deux vues :** exploration vue de dessus (personnages en planches de 9 × 4 cases, repos puis 8 images
  de marche dans 4 directions) ; combat vu de côté (planches de 4 × 7 : repos, marche, attaque, parade,
  coup reçu, compétence, mort).
- **Salles assombries** par une teinte bleutée ; le prologue utilise une vraie lumière de torche qui vacille.
- **Couleurs des pouvoirs**, à ne jamais confondre : Mana violet, Sacré doré, Forêt vert, Aura dans la
  couleur propre à chaque être (jamais violet, doré ni vert).
- **Son :** une musique par moment fort (piano au démarrage et dans la cellule, chœurs et tambours pour
  l'arène), des ambiances (gouttes d'eau du cachot, vent, foule) et des bruitages (chaînes, herse, épées).
  Sources et licences dans [`cinematiques/references/sons/SONS.md`](cinematiques/references/sons/SONS.md).

---

## 9. Technique

- **Java 17, libGDX 1.13**, Gradle.
- **Programmation orientée objet :** hiérarchies `Race`, `Stat`, `Specialization`, `Being` ; interfaces
  `Interactable`, `Action` et `AiStrategy`.
- **Patrons de conception :** Fabrique (`BirthGenerator`, `Weapon.specialization()`), Stratégie (les IA),
  Patron de méthode (`ExplorationScreen` : chaque salle complète `drawRoom`, `updateRoom`, `drawOverlay`).
- **Séparation :** les règles du monde et du combat (`model/`) sont testées sans ouvrir de fenêtre ;
  les écrans (`screen/`) ne font qu'afficher et lire le clavier.
- **Qualité :** tests unitaires JUnit 5 sur la logique, couverture JaCoCo, Javadoc complète,
  tests lancés automatiquement par GitHub Actions.

---

## 10. Hors périmètre de l'intro

Le mode duo, l'entraînement des stats, le monde ouvert, la sauvegarde et l'inventaire sont prévus pour la
suite. L'intro pose déjà des accroches : le maître du Syndicat qui a remarqué le joueur, le Champion
vaincu mais vivant, la Forêt interdite, les refuges nains cachés et les lignées pures.
