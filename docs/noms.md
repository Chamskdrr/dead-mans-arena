# Les noms — Dead Man's Arena

## Le principe
- Le joueur **choisit son prénom** sur l'écran de naissance.
- Son **nom de famille est tiré** par le jeu, selon sa **race** et, pour un humain, son **origine**. On ne choisit pas sa famille, comme on ne choisit pas ses dons.
- Le nom est une **information de jeu** : il dit d'où vient l'être. « Aldric de Veyrasthe » est un noble déchu de Veyrath ; « Aldric le Rat » est né dans la rue.
- Les **ennemis de l'arène** reçoivent un prénom et un nom tirés de la même façon.

Les listes ci-dessous sont **proposées** : on peut en ajouter, en retirer ou en renommer. Elles sont copiées telles quelles dans `NameGenerator` (tâche B4, avec `BirthGenerator`).

## Formes du nom

| Race / origine | Forme | Exemple |
|---|---|---|
| Humain — civil classique | Prénom + métier ou lieu | Aldric Meunier, Aldric du Gué |
| Humain — bas-fonds | Prénom + **surnom**, pas de nom de famille | Aldric le Rat |
| Humain — mercenaire | Prénom + « des » + compagnie | Aldric des Lames-Grises |
| Humain — noblesse déchue | Prénom + « de » + **maison** d'un des trois royaumes | Aldric de Veyrasthe |
| Humain — Église | « Frère » ou « Sœur » + prénom + « de la Veille » | Frère Aldric de la Veille |
| Elfe | Prénom + lignée de la cour | Aldric Sylvaren-Thal |
| Barbare du Nord | Prénom + « fils de » / « fille de » + nom du parent | Aldric fils de Hrolf |
| Barbare du Sud | Prénom + « du » + navire ou équipage | Aldric du Corbeau-Noir |
| Nain | Prénom + « de la lignée de » + ancêtre | Aldric de la lignée de Borrek |

Pour la noblesse déchue, le jeu tire d'abord le **royaume** (Veyrath, Draker ou Vaelith, un tiers chacun), puis une maison de ce royaume. Le royaume est gardé dans l'être : il change ses stats de naissance (voir `docs/tasks/plan.md`, « Royaume d'un noble déchu ») et pourra servir aux dialogues.

## Listes

### Humain — civil classique (métiers et lieux)
Meunier · Forgeron · Tisserand · Charron · Tanneur · Berger · Potier · du Gué · du Moulin · des Ormes · de la Croisée · du Pont-Vieux

### Humain — bas-fonds (surnoms)
le Rat · la Fouine · Sans-Nom · le Borgne · Main-Leste · le Corbeau · la Cendre · Deux-Doigts · le Muet · la Gouttière

### Humain — mercenaire (compagnies)
des Lames-Grises · du Loup-Noir · des Cent-Lances · de la Dernière Bannière · des Fers-Rouges · du Serment Brisé · des Chiens de Guerre

### Humain — noblesse déchue (maisons, par royaume)
| Royaume | Style | Maisons |
|---|---|---|
| **Empire de Veyrath** | Impérial et sombre, sang ancien ; racine **Veyr-** | de Veyrasthe · de Veyriane · de Veyrhaël · de Veyrellis |
| **Royaume de Draker** | Mémoire des dragons et des serments ; racine **Drak-** | de Drakhiel · de Draksoria · de Drakaël · de Drakmyrrhe |
| **Royaume de Vaelith** | Savant, astres et cristal ; racine **Vael-** | de Vaelisandre · de Vaelorien · de Vaelithar · de Vaelunë |

Toutes les maisons d'un royaume gardent sa racine : en entendant le nom, on sait **qu'il est noble et d'où il vient**.

### Les lignées pures (le nom même du royaume)
Au-dessus des maisons, une poignée de familles portent **le nom du royaume lui-même**. C'est le rang le plus haut, et le plus rare : un noble déchu a **5 %** de chances d'en être (soit environ 1 humain sur 200).

| Nom | Ce qu'il signifie |
|---|---|
| **de Veyrath** | **Sang royal pur** : descendant direct de la dynastie impériale |
| **de Draker** | **Descendant du héros** qui a libéré les races du joug des dragons |
| **de Vaelith** | **Descendant de la magie** : lignée des premiers à avoir reçu et maîtrisé le don de Chronos |

**Ce que la lignée change à la naissance** (en plus des règles du noble de son royaume : elle pousse son point fort au maximum) :

| Lignée | Avantage |
|---|---|
| **de Veyrath** | **Endurance à 10** : une lignée qui survit depuis des siècles aux complots et aux guerres |
| **de Draker** | **Force à 10 et Aura à 10** ; donc **jamais de Mana**. Le héros libérateur maîtrisait l'Aura, et son sang la transmet |
| **de Vaelith** | **Mana à 10** ; donc **jamais d'Aura**. Descendant des premiers à maîtriser le don de Chronos |

**Volontairement surpuissantes** (« broken ») : ces stats sont au **maximum de naissance (10)**, pas tirées au hasard. La rareté (1 humain sur 200) compense : tomber sur une lignée pure doit être un vrai événement pour le joueur. Les autres stats sont tirées normalement.

Pourquoi un tel nom se retrouve-t-il enchaîné dans une arène du Syndicat ? C'est un **point d'accroche** volontaire : succession falsifiée, enfant caché, lignée trahie… à décider dans la suite de l'histoire. Le nom du héros de Draker reste inconnu : « de Draker » dit seulement qu'on descend de lui.

### Humain — Église
Frère / Sœur + prénom + **de la Veille**. Variante pour les plus haut placés de l'ordre : « de la Flamme Gardée ».

### Elfe (lignées de Sylvarenn)
Sylvaren-Thal · Aelwyn · Ithrandel · Vaerendil · Lothaniel · Mirethas · Celanor

### Barbare du Nord (noms de parents)
Hrolf · Brannoc · Ulvar · Sigrun · Torvald · Eydis · Kaelmar · Halvor
« fils de » pour un homme, « fille de » pour une femme.

### Barbare du Sud (navires et équipages)
du Corbeau-Noir · de la Lame-d'Écume · du Requin-Gris · de la Veuve-Rouge · du Grappin · de l'Ocre-Marée · de la Dent-de-Sel

### Nain (ancêtres)
de la lignée de : Borrek · Durgan · Thrain-Fer · Kolvar · Brandur · Ostmar · Gruhild

## Prénoms des ennemis (le joueur choisit le sien)
| Race | Prénoms |
|---|---|
| Humain | Aldric · Mathis · Eloane · Bertrand · Isaure · Gauvain · Maëlle · Renaud |
| Elfe | Elarion · Sylvaë · Thalanis · Neriel · Aerin · Lysandre |
| Barbare du Nord | Bjorn · Ragna · Ulfgar · Hilda · Grimnar · Solveig |
| Barbare du Sud | Kaelo · Mareva · Tavi · Yssa · Rahim · Naoru |
| Nain | Dorin · Helga · Balgrim · Thora · Krom · Brunhild |

## Règles à tester
- Un humain de la **noblesse déchue** a toujours un nom en « de » issu de la liste de son royaume, et ce nom contient la racine du royaume (Veyr-, Drak- ou Vael-).
- Environ 5 % des nobles déchus portent une **lignée pure** : « de Veyrath », « de Draker » ou « de Vaelith ». Aucune autre origine ne peut porter ces noms.
- Un « de Veyrath » a toujours Endurance = 10 ; un « de Draker » a toujours Force = 10, Aura = 10 et Mana = 0 ; un « de Vaelith » a toujours Mana = 10 et Aura = 0.
- Un humain des **bas-fonds** n'a jamais de nom de famille, seulement un surnom.
- Un humain d'**Église** commence toujours par « Frère » ou « Sœur » et finit par « de la Veille » (ou sa variante).
- Un **barbare du Nord** porte « fils de » s'il est un homme, « fille de » si c'est une femme.
- Avec la même graine (`Random`), le même nom.
