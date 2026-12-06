# Dead Man's Arena

*RPG 2D dark fantasy en pixel art — Java orienté objet, libGDX*

## Le pitch
Dans un monde médiéval sombre, tu ne choisis pas qui tu es : **tu nais**. Ta race, tes origines et tes dons sont tirés au hasard, comme pour n'importe quel être de ce monde.
Capturé par **le Syndicat**, l'organisation criminelle la plus puissante du continent, tu es réduit en esclavage. Ta seule chance de survivre : **combattre dans l'arène**.

## Comment se joue l'intro
1. **La naissance** — le jeu tire ta race, ton origine et tes statistiques. Tu choisis ton **prénom**, mais ton **nom de famille** est donné par ta naissance : il trahit ta race et ton origine (un noble déchu porte le nom d'une maison de son royaume, un enfant des bas-fonds n'a qu'un surnom). Règles et listes : [`noms.md`](noms.md).
2. **La capture** — une courte scène raconte comment le Syndicat t'a enchaîné.
3. **La cellule** — tu te réveilles dans une petite cellule et tu te déplaces librement (ZQSD, E pour interagir) : le lit, le seau, le garde à travers les barreaux. C'est le tutoriel des déplacements.
4. **Le choix de la voie** — à l'entrée de l'arène, tu choisis ta spécialisation : Guerrier, DPS (physique ou Mage) ou Healer… si tes dons te le permettent.
5. **L'arène** — 3 combats au tour par tour, puis le **champion de l'arène**. C'est le tutoriel du combat.
6. **À suivre** — le Syndicat a remarqué ton talent…

## Les races
| Race | Points forts | Particularité |
|------|--------------|---------------|
| **Humain** | Équilibré | 5 origines tirées au hasard : Église, noblesse déchue, civil, mercenaire, bas-fonds |
| **Barbare du Sud** (pirates) | Vitalité, agilité | Sauvages des mers, tatoués et redoutables |
| **Barbare du Nord** (tribus) | Vitalité, force | Colosses peints de bleu, vêtus de fourrures |
| **Elfe** | Agilité, **pouvoir de la forêt** | Peuple noble, moins résistant, seul à pouvoir soigner par la nature ; ne développe jamais d'Aura |
| **Nain** | Endurance, force | Peuple particulièrement exposé à l'esclavage après la conquête de ses terres ; des communautés libres et des cités cachées subsistent |

Chaque race existe en version homme et femme.

**Le noble déchu dépend de son royaume.** Un noble de l'Empire de **Veyrath** est endurant mais peu agile ; un noble chevalier de **Draker** est fort, peu agile et souvent doué pour l'Aura ; un noble savant de **Vaelith** a souvent un Mana puissant, mais peu de force. Sa lignée pure, très rare, pousse ce talent au maximum.

## Les règles du monde
Ces règles valent pour **tous les êtres**, joueur comme ennemis : les adversaires de l'arène sont d'autres esclaves, nés avec les mêmes lois.

- **Force, Vitalité, Agilité, Endurance** : entraînables, même en partant de 0.
- **Mana, Aura, Pouvoir sacré et Pouvoir de la forêt** : des dons de naissance. **À 0 à la naissance, ils sont perdus à jamais.**
- **Mana et Aura sont deux forces opposées** : le Mana vient de **l'extérieur** (le don de Chronos), l'Aura vient **de l'être lui-même**. Un être qui naît avec du Mana n'a **jamais** d'Aura, et les elfes n'en ont jamais non plus.
- **L'Aura renforce le corps** : lames d'aura, peau endurcie, coups plus puissants. Comme le Mana, elle se développe en s'entraînant, mais **beaucoup plus lentement** que les stats physiques.
- **Pouvoir de la forêt** : propre aux elfes, jamais nul chez eux ; toujours à 0 chez les autres races.
- **Un elfe n'a jamais de Pouvoir sacré** : sa seule source de soin est la forêt.
- **Le soin est rare** : seuls le Pouvoir sacré (non-elfes) et le Pouvoir de la forêt (elfes) soignent. Le Mana ne soigne jamais.
- **Le Sacré et la Forêt ne servent pas qu'au soin** : ils renforcent aussi le corps du Tank et les coups du DPS, comme l'Aura. Chacun à sa manière : le Sacré par une **bénédiction venue des dieux** (bouclier de lumière, frappe consacrée), la Forêt par **la force de la nature** (peau d'écorce, épines et lianes), l'Aura par **la force de l'être** (peau endurcie, lame d'aura).
  - Un humain d'Église naît toujours avec du Pouvoir sacré ; ailleurs, c'est rare (environ 8 % des non-elfes peuvent soigner).
- **À la naissance**, chaque stat est tirée entre 0 et 10 ; elle pourra monter jusqu'à 100.

## Les spécialisations
| Voie | Rôle | Condition |
|------|------|-----------|
| **Guerrier** | Tank : bouclier et arme à une main ; compétences de renforcement selon son don (Aura, Sacré ou Forêt) | Toujours possible (sans aucun de ces dons : attaques de base seulement) |
| **DPS physique** | Dégâts : l'arme de sa race ; coups renforcés selon son don (Aura, Sacré ou Forêt) | Toujours possible (sans aucun de ces dons : attaques de base seulement) |
| **DPS Mage** | Dégâts magiques : bâton | Au moins 1 de Mana |
| **Healer** | Soin : relique sacrée, ou branche vivante pour l'elfe | Pouvoir sacré > 0 ou Pouvoir de la forêt > 0 (donc toujours possible pour un elfe) |

## Le combat
- **Tour par tour** : l'Agilité décide de l'ordre (à égalité, l'ennemi joue en premier).
- Attaquer, se défendre, utiliser une compétence.
- Les ressources (Mana, Aura, Sacré, Forêt) **ne reviennent pas pendant un combat**, seulement entre deux combats.
- Le Guerrier et le DPS physique utilisent **le don qu'ils ont** pour leurs compétences :

  | Don | Guerrier (renforcement) | DPS physique (dégâts) |
  |---|---|---|
  | Aura | Peau endurcie | Lame d'aura |
  | Sacré | Bouclier de lumière | Frappe consacrée |
  | Forêt (elfe) | Peau d'écorce | Épines et lianes |

  Sans aucun de ces dons, ils restent jouables avec leurs attaques de base. Le Mana, lui, ne sert qu'au Mage.

## Direction artistique
- Pixel art **dark fantasy** : couleurs ternes et désaturées, ombres profondes, contour sombre.
- Combat **vu de côté**, exploration **vue de dessus**.
- **Sprites de personnages :** une planche par personnage, 4 colonnes × 7 lignes (repos, marche, attaque, parade, coup reçu, compétence, mort), personnage tourné vers la droite, fond transparent. Toutes les planches recalées ont des cases de 427 × 317 px, sol à 265 px du haut de la case (rangées dans `assets/characters/<race>/`).
- Ambiance : arène en ruine, sable taché de sang, bannières noir et pourpre du Syndicat.
- Les planches de faction et la carte sont rangées dans [`docs/da/`](da/) (voir l'index plus bas).

## L'équipe et la technique
- **2 développeurs**, travail réparti à parts égales (combat et arène / monde et interface).
- **Java orienté objet** : races, stats, spécialisations et actions en hiérarchies de classes (héritage, polymorphisme, interfaces), patrons Fabrique, Stratégie, Observateur et État.
- **libGDX** pour le rendu, Tiled pour la carte de la cellule.
- Assets générés par IA : menu, boutons, planches de sprites, planches de faction et carte (voir [`ASSETS.md`](ASSETS.md)).

## Et après ?
Le duo, l'entraînement des stats (dont le Mana et l'Aura, plus lents à développer), le monde ouvert hors de l'arène et la suite de l'histoire avec le Syndicat.

**Points d'accroche déjà posés dans l'intro**, pour la suite :
- **Le maître du Syndicat** qui a « remarqué ton talent » (cinématique 4) : sans nom, il reviendra.
- **Le Champion**, vaincu mais vivant : un ennemi, ou un allié, à retrouver.
- **La Forêt interdite**, montrée dans le tour du continent (cinématique 1) : un lieu mystérieux à explorer une fois sorti de l'arène.
- **Les refuges nains cachés**, absents de la carte du joueur : à découvrir en jeu.
- **Les lignées pures** : un humain sur 200 environ naît « de Veyrath » (sang royal, Endurance à 10), « de Draker » (descendant du héros, Force et Aura à 10) ou « de Vaelith » (descendant de la magie, Mana à 10). Volontairement surpuissants, et très rares. Pourquoi est-il esclave du Syndicat ? La réponse viendra dans la suite (voir [`noms.md`](noms.md)).
- **Les lignées des autres peuples** (idée pour la suite, pas dans le tutoriel) : chaque peuple pourrait avoir son propre sang légendaire, adapté à son histoire — la cour de Sylvarenn pour les elfes (Forêt à 10), un roi nain d'avant la conquête (Endurance), un grand jarl du Nord (Force), un capitaine légendaire du Sud (Agilité). Aussi rares que les lignées humaines.

---

## Bible d'univers — royaumes, histoire et géographie

Cette partie rassemble le contexte développé pour le jeu. Les factions servent d'abord de contexte : origines des prisonniers, dialogues, équipements, bannières et visiteurs de l'arène. Les rejoindre ou influencer leur destin relève d'une évolution future, pas d'une fonctionnalité déjà prévue dans l'introduction.

Le monde comprend des puissances protectrices, oppressives et moralement ambiguës. Chaque société possède ses idéaux, ses intérêts et ses contradictions. Une culture dominante ne détermine pas le comportement de tous ses membres.

### Les dragons, Chronos et les pouvoirs

- Les dragons dominaient autrefois les peuples du monde.
- **Chronos, un dragon, a offert le Mana à toutes les races**, et non uniquement aux humains. Ses motivations restent à définir. Son nom n'établit pas un pouvoir sur le temps.
- Le don ne se manifeste pas chez chaque individu : une personne peut naître avec 0 Mana. Les règles de naissance et de progression restent inchangées.
- **Le héros fondateur de Draker a libéré les races du joug des dragons.** Les maisons chevaleresques du royaume entretiennent le souvenir de cet exploit. On sait seulement qu'il **maîtrisait l'Aura** : sa lignée pure, « de Draker », la transmet encore. Son nom et le reste de son histoire restent inconnus.
- **Les dragons n'existent plus à l'époque actuelle du jeu. Les peuples ignorent la cause de leur disparition.** Ne pas affirmer que le héros les a exterminés : le lien entre la libération et la disparition reste à définir.
- Les dieux existent réellement. Leur identité, leur panthéon et leurs rapports restent à développer.
- **Mana, Aura, Pouvoir sacré et Pouvoir de la forêt sont quatre pouvoirs distincts.** Le Mana est l'héritage de Chronos ; il ne soigne jamais. L'Aura est une force intérieure, née de l'être lui-même : elle s'oppose au Mana venu de l'extérieur, et ne coexiste jamais avec lui. Le Pouvoir sacré permet le soin et la bénédiction des combattants ; il ne se manifeste jamais chez les elfes, dont le Pouvoir de la forêt est la seule source de soin et de renfort. Les elfes, liés à la forêt, ne développent pas d'Aura.
- **La couleur de l'Aura est propre à chaque être**, fixée à la naissance (voir les règles de DA).
- **L'Aura est née du don de Chronos.** Le Mana ne s'est pas éveillé chez tout le monde. Ceux qui en ont été privés ont cherché une autre force pour ne pas rester à la merci des mages : à force d'entraînement, ils ont découvert l'Aura, la puissance qui vient de l'être lui-même. Le don de Chronos a donc, sans le vouloir, poussé les autres à se dépasser. Les elfes, qui avaient déjà la Forêt, n'ont jamais suivi cette voie.
- Les personnes possédant des dons peuvent être recrutées pour leur talent, mais pas de force. Posséder du Pouvoir sacré n'oblige pas à rejoindre l'Église.

Les peuples célèbrent ainsi leur libération des dragons tout en utilisant le don de l'un d'entre eux. La chronologie précise du don de Chronos reste ouverte.

### Organisation politique générale

Les humains sont répartis entre **trois royaumes : Veyrath, Draker et Vaelith**, auxquels s'ajoute **l'Église de la Veille**, puissance indépendante disposant de terres propres. Les elfes ont leur cour isolée, les peuples du Nord des clans, et ceux du Sud des capitaines indépendants sous une autorité commune. Les nains n'ont plus de royaume territorial reconnu.

#### L'Empire de Veyrath

![Planche de faction de Veyrath](da/faction-veyrath.webp)

- **Fondement :** souveraineté impériale et légitimité du sang royal. Une dynastie domine une noblesse attachée aux lignées, aux titres et à l'obéissance.
- **Façade :** stabilité, grandeur, continuité et ordre.
- **Part d'ombre :** disparitions, successions falsifiées, accords secrets avec le Syndicat. Certaines familles ont bâti leur richesse sur la conquête des terres naines.
- **Société :** forte hiérarchie de naissance ; prestige des anciennes maisons et de la cour.
- **DA :** noir charbon, bordeaux, or ancien, pierre froide et ivoire vieilli. Couronne traversée par une lame verticale ; architecture monumentale et symétrique, armures noircies, velours et manteaux lourds.
- **Palette :** Charbon `#1B1619` · Bordeaux `#6B1826` · Or antique `#B89A62` · Pierre froide `#6A6E76` · Ivoire vieilli `#D9CCB3`.
- **Tenue :** chevalier en armure de plates noircie à liserés d'or, heaume fermé, longue cape bordeaux brodée d'or, épée longue au côté.
- **Architecture (planche) :** palais-forteresse symétrique, grand escalier vers une porte à herse, rangées de bannières bordeaux, statues de gardiens et braseros.
- **Objets caractéristiques :** chevalière dynastique, sceau impérial et généalogie scellée.

#### Le Royaume de Draker

![Planche de faction de Draker](da/faction-draker.webp)

- **Fondement :** héritage du héros qui a libéré les races du joug des dragons. Les maisons chevaleresques revendiquent leur descendance du héros ou de ses compagnons.
- **Idéal :** courage, protection, fidélité aux serments et mémoire de la libération.
- **Part d'ombre :** la naissance peut compter plus que le mérite ; certaines maisons dissimulent leurs crimes pour préserver leur réputation. D'autres respectent sincèrement leurs serments.
- **DA :** bleu ardoise, ivoire, argent terni, acier sombre et cuir vieilli. Épée brisant une chaîne, encadrée d'ailes héraldiques évoquant l'époque des dragons. Forteresses, monuments au libérateur, boucliers et bannières usées.
- **Palette :** Bleu ardoise `#374B6A` · Ivoire ancien `#D5C8AE` · Argent terni `#9A9EA6` · Acier sombre `#3B3F46` · Cuir vieilli `#6B4A36`.
- **Tenue :** chevalier en armure de plates, tabard bleu ardoise à l'emblème, cape ivoire usée, écu bleu frappé de l'épée et des chaînes brisées.
- **Architecture (planche) :** forteresse à hautes murailles sur un éperon rocheux, bannières bleues, statue du libérateur brandissant une chaîne brisée.
- **Objets caractéristiques :** épée ancestrale, bouclier de serment, chaînes brisées représentées dans les monuments.
- **Précision :** Draker remplace le nom provisoire Astréval. L'ancienne proposition d'un passage défendu contre une invasion surnaturelle est abandonnée. Ne pas présenter le héros comme l'exterminateur avéré des dragons.

#### Le Royaume de Vaelith

![Planche de faction de Vaelith](da/faction-vaelith.webp)

- **Fondement :** magie et savoir ; une couronne entourée d'un conseil de grandes écoles.
- **Recrutement :** les personnes douées sont invitées à étudier, quelle que soit leur origine sociale. Le Mana appartient potentiellement à toutes les races, pas à Vaelith seul.
- **Part d'ombre :** l'accès au savoir crée une aristocratie de fait ; les personnes sans Mana peuvent être exclues du pouvoir. Certains chercheurs franchissent des limites interdites.
- **DA :** violet encre, bronze oxydé, gris pierre, parchemin et petites touches de cyan pâle. Trois tours ou pointes autour d'un cristal, avec une courbe draconique rappelant Chronos. Observatoires, bibliothèques fortifiées et cours de pierre austères.
- **Palette :** Violet encre `#2B1F3E` · Bronze oxydé `#7A6446` · Gris pierre `#7E7E86` · Parchemin fané `#D6C7AD` · Cyan pâle `#93B5B6`.
- **Tenue :** mage en robe et cape violettes brodées, épaulières de bronze, ceinturons et sacoches de cuir, grand bâton surmonté d'un cristal cyan.
- **Architecture (planche) :** cité-école de pierre grise à flèches gothiques, coupole d'observatoire, sphère armillaire dans une cour, bannières violettes.
- **Objets caractéristiques :** grimoire annoté, instrument de bronze et cristal, bâton de mage.
- **Rapport à Draker :** tension culturelle possible entre célébration de la libération et valorisation de l'héritage draconique, sans inimitié automatique.

#### L'Église de la Veille

![Planche de faction de l'Église de la Veille](da/faction-eglise-de-la-veille.webp)

- **Statut :** puissance religieuse indépendante possédant une petite terre sacrée et présente dans les trois royaumes humains.
- **Doctrine générale :** les dieux sont réels ; le Pouvoir sacré implique une responsabilité. Le panthéon et les doctrines détaillées restent à définir.
- **Recrutement :** volontaire. L'Église ne contrôle pas tous les soigneurs et ne peut revendiquer chaque personne dotée de Pouvoir sacré.
- **Contradiction :** soignants dévoués et refuges coexistent avec des prélats préoccupés d'influence. L'interprétation de la volonté divine et les compromis politiques divisent le clergé.
- **DA :** blanc cendré, or pâle, fer sombre, calcaire et ambre discret. Flamme abritée dans un cercle ouvert. Abbayes fortifiées, hospices, vêtements sobres et reliquaires.
- **Palette :** Cendre `#E3DDD0` · Or pâle `#C8B173` · Fer sombre `#3B3B40` · Calcaire `#B9A889` · Ambre doux `#8B5E34`.
- **Emblème :** variantes « cendre » et « ambre ».
- **Tenue :** soigneuse en robe et capuche ivoire liserées d'or, cotte de mailles discrète, lanterne et sacoche de soins à la ceinture, bâton de marche.
- **Architecture (planche) :** abbaye fortifiée de pierre claire, cloître à arcades transformé en hospice avec lits et bougies.
- **Objets caractéristiques :** coffret à relique et sacoche de soins.

#### La Cour de Sylvarenn — Elfes

![Planche de faction de Sylvarenn](da/faction-sylvarenn.webp)

- **Organisation :** cour souveraine isolée dans une forêt ancestrale. Noblesse ancienne, étiquette exigeante et autorité stricte.
- **Priorité :** protection radicale du vivant et du territoire. L'entrée sur leurs terres exige une autorisation.
- **Contradiction :** leur défense de la forêt peut entraîner l'expulsion brutale de réfugiés ou la condamnation d'un village frontalier. Certains elfes souhaitent davantage d'ouverture.
- **DA :** vert profond, argent patiné, ivoire, écorce et mousse. Couronne de branches autour d'une feuille. Architecture de pierre intégrée aux arbres vivants, portes gardées, lignes fines et sévères.
- **Palette :** Vert sylvaren `#1E3326` · Argent patiné `#8F958C` · Ivoire `#D9D0BD` · Écorce `#4B3A2E` · Mousse `#667550`.
- **Emblème :** variantes « argent » et « chêne ».
- **Tenue :** elfe en armure fine sculptée de motifs végétaux, long tabard ivoire, cape verte brodée de feuilles, lance élancée.
- **Architecture (planche) :** portail de fer forgé gardé par des statues, enchâssé entre les racines d'arbres immenses, palais de pierre blanche en arrière-plan.
- **Objets caractéristiques :** broche-feuille, arme ou bâton de bois vivant. La magie de la forêt reste distincte du Mana.

#### Les Clans de Skarn — Nord

![Planche de faction de Skarn](da/faction-skarn.webp)

- **Organisation :** clans autonomes choisissant un haut chef en assemblée. Son autorité dépend de ses actes, du respect des traditions et du soutien des chefs.
- **Culture :** ancêtres, croyances, traditions, serments et mémoire des lignées.
- **Contradiction :** vendettas et engagements anciens fragilisent l'unité. Le haut chef n'est pas un empereur héréditaire absolu.
- **DA :** bleu délavé, charbon, os, fer froid et bois vieilli. Pierre dressée gravée d'un nœud ancestral, symbole commun d'assemblée. Fourrures, fer brut, laine, bois sculpté et peintures bleues.
- **Palette :** Bleu délavé `#3E5874` · Charbon `#1F1F24` · Os `#D8CEB9` · Fer froid `#747A84` · Bois vieilli `#6B4E39`.
- **Emblème :** variantes « pierre » et « peinture ».
- **Tenue :** guerrier en fourrures épaisses et maille, peinture bleue sur le visage, bouclier rond de bois à l'emblème, hache.
- **Architecture (planche) :** grande halle de bois sculpté au toit pentu, cercle de pierres dressées gravées, montagnes enneigées.
- **Objets caractéristiques :** bracelets de serment et pierres commémoratives.

#### Les Capitaines de Varkassa — Sud

![Planche de faction de Varkassa](da/faction-varkassa.webp)

- **Organisation :** capitaines indépendants sur une grande île au sud du continent. Le plus fort devient le **Premier Capitaine** et gère les voies maritimes, les ports et les tributs.
- **Autorité :** elle dure tant qu'il est capable de la faire respecter. Défis, alliances et trahisons redistribuent le pouvoir.
- **Culture :** navigation, indépendance, commerce, piraterie et puissance des équipages.
- **DA :** ocre, vert marin sombre, fer rouillé, noir de goudron et toile fanée. Crochet naval entourant une pièce fendue. Voiles rapiécées, cuir, maille, tatouages et fortifications portuaires.
- **Palette :** Noir de goudron `#0E0F0F` · Vert d'estran `#2E4A43` · Ocre d'île `#B8893E` · Fer rouillé `#7A3A2D` · Toile fanée `#D6C7AF`.
- **Emblème :** variantes grise et ocre.
- **Tenue :** capitaine en cuir clouté et maille, écharpe ocre à la taille, cape verte en lambeaux, bras tatoués, anneaux d'or, sabre courbe.
- **Architecture (planche) :** port fortifié aux tours de pierre ocre, porte de mer à herse, navires à quai, ville étagée sur la colline.
- **Objets caractéristiques :** pièce fendue, grappin et cordages. Rester médiéval : pas de pistolets ni de tricorne moderne.

#### Les Foyers de Durn — Nains

![Planche de faction de Durn](da/faction-durn.webp)

- **Histoire :** les nains ont perdu leurs terres à cause des conquêtes humaines. Les responsabilités précises des dynasties et la chronologie restent à développer.
- **Situation actuelle :** diaspora, communautés libres et cités cachées ; pas de royaume territorial reconnu. Les nains ne sont pas tous esclaves.
- **Organisation :** chaque foyer conserve ses lignées, ses savoir-faire et la mémoire des terres perdues.
- **Tensions :** reconquête contre survie discrète ; accueil des réfugiés contre risque de révéler l'emplacement des cités.
- **DA :** cuivre terni, anthracite, rouge braise, granite et cuir usé. Montagne fendue abritant une petite flamme. Refuges souterrains, anciennes voûtes, forges modestes, équipements réparés et symboles discrets.
- **Palette :** Anthracite `#1E1E21` · Cuivre terni `#8B5C43` · Rouge braise `#7A3426` · Granite `#6E7278` · Cuir usé `#5C4736`.
- **Emblème :** variantes « pierre » et « écume » (intitulés de la planche).
- **Tenue :** nain en armure de plaques rivetées et fourrure, barbe tressée ornée d'anneaux, bouclier à l'emblème de la montagne, marteau de guerre.
- **Architecture (planche) :** forge souterraine sous de hautes voûtes de pierre sculptée, enclume et foyer, escaliers vers des galeries.
- **Objets caractéristiques :** pendentif ancestral et outil transmis puis réparé.

### Le Syndicat et les Terres d'Iblis

![Planche de faction du Syndicat](da/faction-syndicat.webp)

**Le Syndicat** est l'organisation criminelle la plus puissante du continent. Il capture, achète et exploite des personnes, possède des arènes et transforme les combattants en investissements. Certains dirigeants le combattent ; d'autres l'utilisent, négocient avec lui ou profitent de ses services.

Les **Terres d'Iblis** sont une vaste région où toutes les races circulent : marchands, fugitifs, exilés, aventuriers et criminels. Elles comprennent villes autonomes, places marchandes, forteresses de mercenaires et refuges. Aucune autorité ne les gouverne entièrement : aucune couronne n'en a jamais voulu.

**Origine du nom.** Avant la libération, la région appartenait à **Iblis**, le plus cruel des dragons : il faisait combattre les peuples à mort pour se divertir, et les premières arènes ont été bâties pour lui. Quand le héros a libéré les races, les dragons ont disparu, mais la terre a gardé son nom… et ses arènes. Le Syndicat ne fait que **continuer ce qu'Iblis avait commencé**. Aujourd'hui, presque plus personne ne se souvient qu'Iblis était un dragon : pour les autres royaumes, c'est seulement « le diable », et on appelle ainsi la région pour faire peur, comme l'endroit où l'on finit vendu ou mort. Ses habitants détestent ce nom, mais tout le monde l'utilise.

L'arène de l'introduction se trouve dans cette région. Le Syndicat y contrôle certaines villes, routes et arènes, mais **ne possède pas toutes les Terres d'Iblis**. Il achète les autorités locales, impose des paiements de protection et élimine les opposants. D'autres communautés et pouvoirs indépendants subsistent.

**Identité visuelle du Syndicat :** cercle hérissé traversé de pointes et d'une lame verticale, inspiré des bannières de l'arène. Noir charbon `#141117`, pourpre `#521C36`, fer `#59515E`, os `#C8B9AA`, sang `#782B34`. Tissus déchirés, métal noirci, cire rouge et marques de domination. Déclinaisons : bannière, insigne de garde, médaillon, sceau sur contrat et logo monochrome. Une planche de DA et un logo ivoire isolé ont été créés.
- **Emblème :** variantes « fer » et « sang » ; logo isolé : [`da/syndicat-logo.png`](da/syndicat-logo.png).
- **Tenue (planche) :** garde casqué en armure noircie, cape pourpre en lambeaux marquée de l'emblème — référence pour les gardes de la cellule et de l'arène.

### L'esclavage selon les territoires

| Territoire | Loi ou pratique dominante |
|---|---|
| Empire de Veyrath | Esclavage légal pour certaines condamnations et prises de guerre ; d'anciens décrets de conquête maintiennent des familles naines en servitude. |
| Draker | Esclavage interdit ; certains chevaliers combattent les trafiquants, tandis que des seigneurs tolèrent une servitude déguisée en dette. |
| Vaelith | Esclavage interdit ; des contrats abusifs et une dépendance économique persistent autour des mines et des écoles. |
| Terres de la Veille | Vente des personnes interdite et possibilité de demander refuge ; l'action à l'étranger divise le clergé. |
| Sylvarenn | Pas d'esclavage reconnu, mais détention prolongée et travaux imposés possibles aux intrus au titre de la réparation des dommages à la forêt. |
| Skarn | Captifs principalement échangés contre rançon ; beaucoup de clans jugent leur vente à l'étranger déshonorante, mais certains la pratiquent. |
| Varkassa | Règles variables selon les capitaines : certains pratiquent le trafic humain, d'autres l'interdisent dans leurs ports et sur leurs navires. |
| Terres d'Iblis | Lois locales variables ; les places contrôlées par le Syndicat pratiquent l'achat et la vente de personnes. |

Les nains sont particulièrement exposés à cause de la conquête, de leur dispersion, de l'absence d'un État protecteur et de la demande pour leurs compétences. Des nains libres, influents ou puissants existent néanmoins.

### Relations entre les puissances

- **Veyrath / Draker :** rivalité entre autorité du sang et légitimité des serments.
- **Veyrath / Vaelith :** échanges indispensables, mais méfiance envers le pouvoir fondé sur les dons plutôt que sur la naissance.
- **Église / couronnes :** présence commune et négociations, avec des conflits sur les lois, les refuges et l'influence politique.
- **Elfes / royaumes humains :** tensions frontalières liées aux défrichements et aux mines.
- **Nains / humains :** mémoire des conquêtes ; responsabilités différentes selon les dynasties, sans empêcher les alliances individuelles.
- **Varkassa / Syndicat :** certains capitaines transportent ses captifs, d'autres attaquent ses navires.
- **Skarn / Draker :** respect guerrier et accords ponctuels, fragilisés par les raids de certains clans.

Les frontières et appartenances politiques n'interdisent pas les échanges entre races. La composition exacte des populations de chaque royaume reste à préciser.

### Géographie du continent

![Carte du continent](da/carte-du-continent.webp)

Une première carte illustrée a été créée ([`da/carte-du-continent.webp`](da/carte-du-continent.webp)). Elle constitue la base géographique de travail. Le continent s'appelle **Pandragon** (« tous les dragons ») : il porte encore dans son nom la mémoire des anciens maîtres. Aucune échelle de distance n'est fixée.

| Région | Position et caractère |
|---|---|
| Clans de Skarn | Nord : hauts plateaux froids, montagnes enneigées, halles et pierres ancestrales. |
| Empire de Veyrath | Nord-ouest : vaste territoire humain, capitale monumentale et vallées occupées. |
| Royaume de Draker | Ouest et centre-ouest : vallées cultivées, places fortes et accès à la côte occidentale. |
| Royaume de Vaelith | Centre-est : cités savantes et observatoires, au sud des reliefs septentrionaux. |
| Cour de Sylvarenn | Nord-est : grande forêt ancienne protégée par les montagnes et les cours d'eau. |
| Terres de la Veille | Petite enclave centrale entre Draker et Vaelith, autour d'une abbaye fortifiée. |
| Terres d'Iblis | Vaste centre-sud, carrefour des routes terrestres jusqu'aux ports du littoral méridional. |
| Arène du Syndicat | Au cœur des Terres d'Iblis, dans leur partie méridionale ; point de départ du jeu. |
| Île de Varkassa | Grande île distincte au sud, avec plusieurs ports reliés au continent par des routes maritimes. |
| Anciennes terres naines | Ceinture montagneuse du centre-ouest, près des territoires humains ; anciennes portes et ruines. |
| Refuges nains cachés | Deux repères de travail dans des massifs éloignés, l'un vers le nord-ouest intérieur et l'autre à l'est ; pas de frontière nationale naine. |
| Forêt interdite | Est des Terres d'Iblis, près de la côte : une forêt sombre que les routes contournent. Personne ne la traverse, et personne ne dit pourquoi. |

Les routes humaines convergent vers les Terres d'Iblis ; les ports du sud communiquent avec Varkassa. Les montagnes et les forêts renforcent l'isolement de certains peuples.

**Légende de la carte :** capitale (château), route terrestre (trait plein), route maritime (pointillés), refuge nain caché (losange).

**Carte de créateur et carte du joueur :** les refuges nains sont indiqués sur la carte de référence pour concevoir l'univers. Leur emplacement doit pouvoir être masqué dans une carte destinée au joueur. Les petits blasons de la carte sont des repères simplifiés ; les planches de faction restent la référence pour les emblèmes détaillés.

### Règles de direction artistique communes

- Monde médiéval sombre, couleurs désaturées, ombres profondes et matériaux usés.
- Maintenir une identité reconnaissable par faction, même lorsqu'elles partagent certains matériaux ou couleurs.
- Les huit planches créées présentent chacune un emblème, une bannière, une palette, une architecture, une tenue et des accessoires : Veyrath, Draker, Vaelith, Église de la Veille, Sylvarenn, Skarn, Varkassa et Durn.
- Le Syndicat dispose de sa propre planche et d'un logo isolé. Les Terres d'Iblis sont une région plurielle, pas une faction dotée d'un uniforme unique.
- Les planches sont des références de conception, pas des sprites déjà prêts à intégrer. Adapter les personnages au format des planches de sprites (voir « Direction artistique ») ; simplifier les emblèmes sans détails d'usure pour les petites icônes.
- Ne pas représenter de dragons vivants dans le monde actuel. Les motifs héraldiques, ruines et traces historiques restent possibles.
- Ne pas confondre les quatre sources de pouvoir dans les effets visuels ou les explications de jeu :
  - **Mana = violet**, sous forme de runes et d'éclats lumineux venus de l'extérieur ;
  - **Sacré = doré**, lumière douce et halos ;
  - **Forêt = vert**, feuilles et sève ;
  - **Aura = flammes ou vapeur qui émanent du corps**, dans **la couleur propre à l'être** : rouge braise, orange, bleu acier, blanc argenté ou noir fumée. Jamais violet, doré ni vert, pour ne pas la confondre avec les trois autres. L'onde de choc rouge sang du Champion du Syndicat est son Aura.

### Index des références visuelles (`docs/da/`)

| Fichier | Contenu |
|---|---|
| `carte-du-continent.webp` | Carte du continent (version créateur, refuges nains visibles) |
| `faction-veyrath.webp` | Empire de Veyrath |
| `faction-draker.webp` | Royaume de Draker |
| `faction-vaelith.webp` | Royaume de Vaelith |
| `faction-eglise-de-la-veille.webp` | Église de la Veille |
| `faction-sylvarenn.webp` | Cour de Sylvarenn |
| `faction-skarn.webp` | Clans de Skarn |
| `faction-varkassa.webp` | Capitaines de Varkassa |
| `faction-durn.webp` | Foyers de Durn |
| `faction-syndicat.webp` | Le Syndicat |
| `syndicat-logo.png` | Logo du Syndicat, ivoire, fond transparent |

### Points encore ouverts

- Échelle, distances et durées de voyage.
- Nom du héros de Draker, identité de ses compagnons et détails de la libération.
- Motivations de Chronos, date et circonstances du don du Mana.
- Véritable cause de la disparition des dragons, inconnue des peuples actuels.
- Panthéon, croyances précises et doctrines de l'Église.
- Noms des souverains, capitales, clans, capitaines et cités naines. (Les **maisons nobles**, compagnies, navires et lignées utilisés pour les noms de famille sont fixés dans [`noms.md`](noms.md).)
- Chronologie de la conquête des terres naines et responsabilités exactes des puissances humaines.
- Évolutions jouables futures des relations avec les factions.
- La Forêt interdite : qui l'interdit, ce qu'elle cache, et son lien éventuel avec les dragons, les elfes ou la Forêt (pouvoir).

Ne pas transformer ces questions ouvertes en faits établis lors de la rédaction des dialogues ou des prochaines créations.
