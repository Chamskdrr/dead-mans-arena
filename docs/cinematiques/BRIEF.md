# Brief cinématiques — Dead Man's Arena

À donner à ChatGPT avec les fichiers du dossier `references/`. Il doit d'abord me poser ses questions s'il lui manque quelque chose, puis proposer le découpage des cinématiques.

## Le jeu en bref
RPG 2D dark fantasy en pixel art (Java, libGDX). Le joueur **naît au hasard** (race, origine, stats), est **capturé par le Syndicat**, se réveille dans une **cellule**, choisit sa voie, puis livre **3 combats au tour par tour dans l'arène** et affronte le **Champion du Syndicat**. L'intro se termine sur « À suivre ».
Tout l'univers est dans `references/resume-du-jeu.md` (pitch, règles, Bible d'univers, factions, géographie, règles de DA).

## Contraintes techniques (importantes)
- **Pas de vraie vidéo dans le jeu.** libGDX affiche des images, pas des MP4. Une cinématique = une **suite d'images fixes** (« plans ») affichées en plein écran, avec :
  - un **fondu** entre deux plans ;
  - un **léger mouvement de caméra** (zoom lent ou glissement) fait par le jeu ;
  - un **texte de narration** affiché par le jeu en bas de l'écran.
- **Format de chaque image :** 16:9, **1672 × 941 px** (comme le menu, l'arène et la cellule), affichée en 1280 × 720. **Aucun texte dans l'image** : le jeu l'ajoute.
- **Durée :** 20 à 45 secondes par cinématique, **4 à 7 plans**, 4 à 7 secondes par plan. Exception : le prologue (cinématique 1), plus long à cause du tour du continent.

## Règle clé : le héros doit rester neutre
La race du joueur est tirée au hasard (humain, barbare du Nord, barbare du Sud, elfe, nain) **avant** les cinématiques 2 à 4. Une seule version doit marcher pour tous :
- montrer le héros **de dos, encapuchonné, dans l'ombre, en silhouette**, ou seulement ses **mains enchaînées** ;
- ne jamais montrer clairement son visage, sa taille ni sa race.

## Les cinématiques prévues
| # | Moment | Contenu proposé |
|---|---|---|
| 1 | Avant la naissance (après « Nouvelle partie ») | **Prologue du monde**, en deux parties (voir le détail plus bas) : la légende des dragons, puis un **tour rapide du continent**. Dernière phrase : « Ici, on ne choisit pas qui l'on est. On naît. » |
| 2 | Après l'écran de naissance | **La capture** : le héros sur une route des Terres d'Iblis, embuscade des chasseurs du Syndicat, chaînes, chariot-cage vers l'arène. |
| 3 | Après la cellule, avant le premier combat | **L'entrée dans l'arène** : le garde ouvre la porte, couloir sombre, lumière au bout, foule qui hurle, bannières pourpres du Syndicat. |
| 4 | Après la victoire contre le Champion | **Fin de l'intro** : le Champion **à genoux, vaincu mais vivant**, la foule se tait ; dans une loge, un maître du Syndicat observe le héros et fait un signe. Texte : « Le Syndicat a remarqué ton talent… » puis **« À suivre »**. |

La cinématique 1 est facultative si le temps manque (on peut commencer directement par la naissance).

### Détail de la cinématique 1 : le prologue (environ 60 à 75 secondes)
**Partie A — La légende (3 ou 4 plans, à générer)**, en style **fresque, tapisserie ou vitrail usé** :
1. Les dragons dominent les peuples.
2. Le dragon Chronos offre le Mana à toutes les races (lumière **violette**).
3. Le héros de Draker libère les races du joug des dragons (sans visage ni nom).
4. Les dragons ont disparu ; personne ne sait pourquoi (fresque fissurée, ruines).

**Partie B — Le tour du continent (une seule image : la carte jointe)**
La caméra du jeu se déplace sur `univers/carte-du-continent.webp` et s'arrête quelques secondes sur chaque région, avec son **nom** et **une seule phrase** de narration. Ordre proposé, du nord au sud, pour finir sur l'arène :

| Arrêt | Région | Idée de la phrase (à écrire par ChatGPT) |
|---|---|---|
| 1 | Clans de Skarn (nord) | Des clans fiers, liés par leurs serments et leurs ancêtres. |
| 2 | Empire de Veyrath (nord-ouest) | Un empire où le sang royal décide de tout. |
| 3 | Royaume de Draker (ouest) | Les héritiers du libérateur, fidèles à leurs serments. |
| 4 | Royaume de Vaelith (centre-est) | Le royaume du savoir et de la magie. |
| 5 | Terres de la Veille (centre) | L'Église et ses refuges, entre foi et pouvoir. |
| 6 | Cour de Sylvarenn (nord-est) | Les elfes, gardiens farouches de leur forêt. |
| 7 | Anciennes terres naines (centre-ouest) | Des nains sans royaume, dont les foyers se cachent. |
| 8 | Île de Varkassa (sud) | Les capitaines, maîtres des mers du sud. |
| 9 | Terres d'Iblis et arène du Syndicat | Une terre sans couronne, où le Syndicat règne sur les arènes. |

- **Ne pas montrer les deux refuges nains cachés** : la carte jointe est la version « créateur ». Le jeu évitera ces zones, ou on fournira une version de la carte sans eux.
- Chaque phrase reste **neutre** : elle présente le peuple sans dire qui est bon ou mauvais (voir « Organisation politique » dans le résumé).
- Après le dernier arrêt, fondu au noir, puis la phrase finale : « Ici, on ne choisit pas qui l'on est. On naît. »
- Pour cette partie, ChatGPT fournit seulement le **texte de chaque arrêt** (et éventuellement une version de la carte sans les refuges nains), pas de nouvelles images.

## Direction artistique
- **Deux styles, un pour chaque époque :**
  - **le passé (la légende du prologue) = fresque peinte**, tapisserie ou vitrail usé : texture de pierre ou de tissu, couleurs passées, fissures. Le changement de style dit au joueur « ceci est une légende » ;
  - **le présent (tout le reste) = pixel art détaillé dark fantasy**, couleurs **désaturées**, ombres profondes, contour sombre, même rendu que les décors joints (`decors/`) et les personnages (`personnages/style_reference_humain.png`).
- **Couleurs du Syndicat :** noir charbon #141117, pourpre #521C36, fer #59515E, blanc os #C8B9AA, rouge sang #782B34. Emblème : cercle hérissé de pointes traversé par une lame verticale (`univers/syndicat-logo.png`).
- **Dragons :** ils n'existent plus aujourd'hui. Dans le prologue, ne les montrer **que dans le passé**, de préférence comme une **fresque, une tapisserie ou un vitrail** usé, pour marquer qu'il s'agit d'une légende.
- **Quatre pouvoirs, sans jamais les mélanger :** Mana = **violet**, Pouvoir sacré = **doré**, Pouvoir de la forêt = **vert**, **Aura** = flammes ou vapeur qui sortent du corps, dans la couleur propre à chaque être (rouge braise, orange, bleu acier, blanc argenté ou noir fumée ; jamais violet, doré ni vert). L'onde rouge sang du Champion est son Aura.
- Monde **médiéval** : pas d'armes à feu, pas d'éléments modernes.

## Ne pas inventer (points encore ouverts)
Ne donner aucun nom ni réponse définitive pour :
- le nom du héros de Draker, des souverains, des capitales (le continent, lui, s'appelle **Pandragon**) ;
- les motivations de Chronos et la cause de la disparition des dragons ;
- le panthéon et les doctrines de l'Église ;
- le nom du maître du Syndicat de la cinématique 4 (on peut le montrer sans le nommer).

## Ce qu'on attend de ChatGPT
Pour chaque cinématique, un tableau :

| Plan | Durée | Image (prompt de génération détaillé, 1672 × 941, sans texte) | Mouvement de caméra | Texte de narration (1 ou 2 phrases courtes) |
|---|---|---|---|---|

Puis générer les images plan par plan, en gardant **le même style d'une image à l'autre** (joindre à chaque fois les références).
Langue des textes de narration : **français**.

## Pièces jointes (`references/`)
| Fichier | À quoi il sert |
|---|---|
| `resume-du-jeu.md` | Tout l'univers et les règles |
| `univers/carte-du-continent.webp` | Géographie : Terres d'Iblis, arène du Syndicat, royaumes |
| `univers/faction-syndicat.webp`, `syndicat-logo.png` | Le Syndicat : gardes, bannières, emblème, couleurs |
| `univers/faction-*.webp` (Veyrath, Église, Sylvarenn, Skarn, Varkassa, Durn) | Les peuples et royaumes, pour le prologue |
| `decors/arene.png`, `decors/cellule.png`, `decors/menu_principal.png` | Les lieux déjà dessinés, à respecter (cinématiques 3 et 4) |
| `decors/exemple_scene_arene.png`, `exemple_scene_cellule.png` | Échelle et rendu des personnages dans les décors |
| `personnages/style_reference_humain.png` | Le style des sprites de combat |
| `personnages/*_combat.png` | Les autres races en combat |
| `personnages/prisonnier_*.png` | Les prisonniers (vêtements d'esclaves) |
| `personnages/garde_syndicat_vue_dessus.png` | Le garde de la cellule |
| `personnages/champion_syndicat.png` | Le Champion (finit à genoux, il survit) |
