# Scripts des cinématiques — Dead Man's Arena

Version validée. Textes de narration **en français**. Voir `BRIEF.md` pour les contraintes (images 1672 × 941, aucun texte dans l'image, héros toujours neutre).

**Styles à ajouter au début de chaque prompt d'image :**
- **[FRESQUE]** = « Fresque peinte ancienne sur pierre (ou tapisserie / vitrail usé), couleurs passées, fissures et usure, style légende médiévale dark fantasy, format 16:9 1672 × 941, aucun texte. »
- **[PIXEL]** = « Pixel art détaillé dark fantasy, même style que les décors joints (arène, cellule, menu), couleurs désaturées, ombres profondes, contour sombre, format 16:9 1672 × 941, aucun texte. »

**Héros neutre :** toujours de dos, encapuchonné, en silhouette ou seulement ses mains. Jamais son visage, sa taille ni sa race.

---

## Cinématique 1 — Prologue « Pandragon » (≈ 75 s)
*Après « Nouvelle partie », avant l'écran de naissance.*

### Partie A — La légende [FRESQUE]
| # | Durée | Image | Caméra | Texte |
|---|---|---|---|---|
| 1 | 6 s | [FRESQUE] D'immenses dragons dans un ciel rouge sombre ; en bas, des peuples minuscules de toutes les races, prosternés et enchaînés. | Zoom lent vers les dragons | *Autrefois, les dragons régnaient sur tous les peuples.* |
| 2 | 6 s | [FRESQUE] Vitrail ancien : un dragon aux écailles sombres, ailes ouvertes, d'où tombe une **lumière violette** sur des silhouettes de toutes les races (grandes, petites, oreilles pointues). | Glissement de haut en bas | *L'un d'eux, Chronos, offrit à toutes les races un don : le Mana.* |
| 3 | 6 s | [FRESQUE] Tapisserie usée : un guerrier **sans visage**, de dos, brandit une épée qui brise une chaîne ; derrière lui, une armée de peuples mêlés. | Zoom lent sur l'épée | *Puis un héros se leva, et libéra les races du joug des dragons.* |
| 4 | 6 s | [FRESQUE] La fresque du plan 1, effondrée et couverte de mousse ; à la place des dragons, des trous dans la pierre ; ruines silencieuses. | Recul lent | *Aujourd'hui, les dragons ont disparu. Nul ne sait pourquoi.* |

### Partie B — Le continent [PIXEL] (caméra du jeu sur `references/univers/carte-du-continent.webp`, pas de nouvelle image)
| # | Durée | Arrêt sur la carte | Texte |
|---|---|---|---|
| 5 | 5 s | Vue d'ensemble de la carte | *Ce continent s'appelle Pandragon. Il a survécu à ses anciens maîtres… divisé.* |
| 6 | 4 s | Clans de Skarn | *Au nord, les clans de Skarn ne plient que devant leurs serments.* |
| 7 | 4 s | Empire de Veyrath | *L'Empire de Veyrath, où le sang royal décide de tout.* |
| 8 | 4 s | Royaume de Draker | *Draker, qui garde la mémoire du libérateur.* |
| 9 | 4 s | Royaume de Vaelith | *Vaelith, où le savoir et la magie font les puissants.* |
| 10 | 4 s | Terres de la Veille | *Les Terres de la Veille, où l'Église offre refuge… et réclame sa part.* |
| 11 | 4 s | Cour de Sylvarenn | *Les elfes de Sylvarenn, gardiens farouches de leur forêt.* |
| 12 | 4 s | Anciennes terres naines | *Les nains, eux, ont perdu leurs terres. Leurs foyers se cachent.* |
| 13 | 4 s | Île de Varkassa | *Au sud, les capitaines de Varkassa règnent sur les mers.* |
| 13 bis | 4 s | Forêt interdite | *À l'est, une forêt que nul ne traverse. Personne ne dit pourquoi.* |
| 14 | 5 s | Terres d'Iblis, zoom sur l'arène du Syndicat | *Et au centre, les Terres d'Iblis. Aucune couronne. Le Syndicat y règne sur les arènes.* |
| 15 | 5 s | Fondu au noir | ***Ici, on ne choisit pas qui l'on est.*** |

Les deux refuges nains cachés de la carte ne doivent pas être cadrés (version « créateur » de la carte).

**Image utilisée par le jeu :** `assets/cutscenes/c1_carte.png` (1536 × 1024). **Centre de chaque arrêt de caméra**, en pixels de la carte (x depuis la gauche, y depuis le haut) :

| Arrêt | Région | x | y |
|---|---|---|---|
| 5 | Vue d'ensemble | 768 | 512 |
| 6 | Clans de Skarn | 820 | 170 |
| 7 | Empire de Veyrath | 300 | 260 |
| 8 | Royaume de Draker | 340 | 490 |
| 9 | Royaume de Vaelith | 1010 | 430 |
| 10 | Terres de la Veille | 690 | 470 |
| 11 | Cour de Sylvarenn | 1300 | 260 |
| 12 | Anciennes terres naines | 520 | 370 |
| 13 | Île de Varkassa | 720 | 890 |
| 13 bis | Forêt interdite | 1110 | 690 |
| 14 | Terres d'Iblis puis arène | 770 → 770 | 620 → 700 |

Attention : dans libGDX, l'axe y part du **bas** ; il faudra convertir (`y_libgdx = 1024 - y`).

---

## Cinématique 2 — « La capture » (≈ 35 s) [PIXEL]
*Juste après l'écran de naissance.*

| # | Durée | Image | Caméra | Texte |
|---|---|---|---|---|
| 1 | 6 s | [PIXEL] Route de terre des Terres d'Iblis au crépuscule, collines sèches. Une silhouette encapuchonnée marche **de dos**, un sac à l'épaule. | Glissement latéral lent | *Tu n'étais qu'un voyageur de plus sur les routes des Terres d'Iblis.* |
| 2 | 5 s | [PIXEL] Au bord de la route, dans les fourrés sombres, des yeux et des lames ; une cape pourpre déchirée dépasse des buissons. | Zoom lent | *On dit que le diable a quitté ces terres. Ses chasseurs, eux, sont restés.* |
| 3 | 5 s | [PIXEL] Gros plan : des mains jetées à terre dans la poussière ; une botte noircie pose une lourde chaîne dessus. Ni visage ni race visibles. | Fixe, léger tremblement | *Le Syndicat ne tue pas ce qui peut rapporter.* |
| 4 | 6 s | [PIXEL] Une main en gantelet noirci appuie un sceau de cire rouge sang à l'emblème du Syndicat sur un contrat de parchemin. | Zoom sur le sceau | *Ainsi débute ton histoire. Comme tant d'autres avant toi… dans les arènes d'Iblis.* |
| 5 | 6 s | [PIXEL] Un chariot-cage roule de nuit, escorté de gardes à cape pourpre ; dans la cage, des prisonniers en silhouette. À l'horizon, l'arène illuminée de torches. | Recul lent | *Direction : l'arène.* |
| 6 | 4 s | Noir (son : une porte de fer qui claque) | — | *…* |

---

## Cinématique 3 — « L'entrée dans l'arène » (≈ 30 s) [PIXEL]
*Après la cellule (le garde a ouvert la porte), avant le premier combat.*

| # | Durée | Image | Caméra | Texte |
|---|---|---|---|---|
| 1 | 5 s | [PIXEL] Couloir de pierre sombre, vu de derrière le héros (silhouette de dos) ; le garde du Syndicat (cape pourpre, lance) marche devant ; torches aux murs. | Avance lente dans le couloir | *On ne te demande pas si tu es prêt.* |
| 2 | 5 s | [PIXEL] Une herse de fer qui se lève ; derrière, une lumière aveuglante et du sable. | Zoom vers la lumière | *On te demande seulement de survivre.* |
| 3 | 6 s | [PIXEL] L'arène vue depuis le sable (même lieu que `decors/arene.png`), gradins pleins, foule qui hurle, bannières du Syndicat. Silhouette du héros au premier plan, de dos. | Glissement panoramique | *La foule ne connaît pas ton nom. Elle veut ton sang.* |
| 4 | 6 s | [PIXEL] La loge d'honneur en haut des gradins : des silhouettes richement vêtues de pourpre, dans l'ombre, qui observent. | Zoom lent sur la loge | *Et ceux qui comptent les pièces… regardent.* |
| 5 | 4 s | Fondu au blanc (le sable) | — | *Combats.* |

---

## Cinématique 4 — « Fin de l'intro » (≈ 35 s) [PIXEL]
*Après la victoire contre le Champion.*

| # | Durée | Image | Caméra | Texte |
|---|---|---|---|---|
| 1 | 6 s | [PIXEL] Le Champion du Syndicat (voir `personnages/champion_syndicat.png`) **à genoux** dans le sable, appuyé sur son énorme épée plantée, casque baissé. Au premier plan, la silhouette du héros, de dos. | Zoom très lent | *Le Champion du Syndicat… à genoux.* |
| 2 | 5 s | [PIXEL] Les gradins soudain **silencieux** : la foule figée, tous les visages tournés vers le sable. | Fixe | *Pour la première fois, l'arène se tait.* |
| 3 | 6 s | [PIXEL] La loge : une silhouette au manteau pourpre et noir, mains gantées, se penche en avant ; on ne voit que son sourire et une bague à l'emblème du Syndicat. | Zoom lent sur la main | *Là-haut, quelqu'un a vu ce que tu vaux.* |
| 4 | 5 s | [PIXEL] Gros plan sur la main gantée qui fait un petit signe aux gardes. | Fixe | *Le Syndicat a remarqué ton talent…* |
| 5 | 5 s | [PIXEL] Le héros, de dos, ramené par deux gardes vers le couloir sombre ; la herse se referme. | Recul lent | *…et le Syndicat n'oublie jamais un bon investissement.* |
| 6 | 4 s | Noir, puis l'emblème du Syndicat en blanc os (`univers/syndicat-logo.png`) | — | ***À suivre.*** |

---

## Images à générer
- **Cinématique 1 :** 4 fresques (plans 1 à 4). La carte existe déjà.
- **Cinématique 2 :** 5 images (plans 1 à 5).
- **Cinématique 3 :** 4 images (plans 1 à 4).
- **Cinématique 4 :** 5 images (plans 1 à 5). L'emblème existe déjà.

**Total : 18 images.** Nommer les fichiers `c<cinématique>_p<plan>.png` (ex. `c2_p3.png`) pour les ranger ensuite dans `assets/cutscenes/`.
