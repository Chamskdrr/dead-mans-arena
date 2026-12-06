# Voix off — à générer avec ElevenLabs

Une réplique = un fichier. Le jeu joue le fichier au début du plan, puis passe au plan suivant quand la voix est finie (ou après la durée du script si elle est plus courte).

## Réglages conseillés
- **Modèle :** Eleven Multilingual v2 (bon français, voix stable d'une phrase à l'autre).
- **Voix :** **« Narrateur Dead Man's Arena »**, déjà créée le 2026-11-11 avec Voice Design et enregistrée dans « Mes voix » (baryton chaud d'une cinquantaine d'années, pas trop grave, débit naturel de livre audio). La même voix pour tout le jeu.
- **Pauses :** les « … » donnent des silences longs. Les garder seulement là où une vraie suspension est voulue ; sinon, une virgule suffit.
- **Stabilité :** ~50 % (assez vivant, pas monotone). **Similarité :** ~75 %. **Style :** 0 à 20 % (au-delà, la voix surjoue).
- **Rythme :** les virgules et « … » créent des pauses ; ne pas les supprimer.
- **Export :** MP3, 44,1 kHz. Ranger les fichiers dans `assets/voice/` avec **exactement** les noms ci-dessous (le code les cherche par leur nom).
- Écouter chaque fichier : si un mot est mal prononcé (noms propres), réécrire le mot comme il se prononce dans la case de texte (ex. « Vaé-lith »), sans changer le fichier de nom.

## Cinématique 1 — Prologue « Pandragon »
| Fichier | Texte |
|---|---|
| `c1_01.mp3` | Autrefois, les dragons régnaient sur tous les peuples. |
| `c1_02.mp3` | L'un d'eux, Chronos, offrit à toutes les races un don : le Mana. |
| `c1_03.mp3` | Puis un héros se leva, et libéra les races du joug des dragons. |
| `c1_04.mp3` | Aujourd'hui, les dragons ont disparu. Nul ne sait pourquoi. |
| `c1_05.mp3` | Ce continent s'appelle Pandragon. Il a survécu à ses anciens maîtres… divisé. |
| `c1_06.mp3` | Au nord, les clans de Skarn ne plient que devant leurs serments. |
| `c1_07.mp3` | L'Empire de Veyrath, où le sang royal décide de tout. |
| `c1_08.mp3` | Draker, qui garde la mémoire du libérateur. |
| `c1_09.mp3` | Vaelith, où le savoir et la magie font les puissants. |
| `c1_10.mp3` | Les Terres de la Veille, où l'Église offre refuge… et réclame sa part. |
| `c1_11.mp3` | Les elfes de Sylvarenn, gardiens farouches de leur forêt. |
| `c1_12.mp3` | Les nains, eux, ont perdu leurs terres. Leurs foyers se cachent. |
| `c1_13.mp3` | Au sud, les capitaines de Varkassa règnent sur les mers. |
| `c1_13b.mp3` | À l'est, une forêt que nul ne traverse. Personne ne dit pourquoi. |
| `c1_14.mp3` | Et au centre, les Terres d'Iblis. Aucune couronne. Le Syndicat y règne sur les arènes. |
| `c1_15.mp3` | Ici, on ne choisit pas qui l'on est. |

## Cinématique 2 — « La capture »
| Fichier | Texte |
|---|---|
| `c2_01.mp3` | Tu n'étais qu'un voyageur de plus sur les routes des Terres d'Iblis. |
| `c2_02.mp3` | On dit que le diable a quitté ces terres. Ses chasseurs, eux, sont restés. |
| `c2_03.mp3` | Le Syndicat ne tue pas ce qui peut rapporter. |
| `c2_04.mp3` | Ainsi débute ton histoire. Comme tant d'autres avant toi… dans les arènes d'Iblis. |
| `c2_05.mp3` | Direction : l'arène. |

## Cinématique 3 — « L'entrée dans l'arène »
| Fichier | Texte |
|---|---|
| `c3_01.mp3` | On ne te demande pas si tu es prêt. |
| `c3_02.mp3` | On te demande seulement de survivre. |
| `c3_03.mp3` | La foule ne connaît pas ton nom. Elle veut ton sang. |
| `c3_04.mp3` | Et ceux qui comptent les pièces… regardent. |
| `c3_05.mp3` | Combats. |

## Cinématique 4 — « Fin de l'intro »
| Fichier | Texte |
|---|---|
| `c4_01.mp3` | Le Champion du Syndicat… à genoux. |
| `c4_02.mp3` | Pour la première fois, l'arène se tait. |
| `c4_03.mp3` | Là-haut, quelqu'un a vu ce que tu vaux. |
| `c4_04.mp3` | Le Syndicat a remarqué ton talent… |
| `c4_05.mp3` | …et le Syndicat n'oublie jamais un bon investissement. |
| `c4_06.mp3` | À suivre. |

**Total : 32 fichiers.** Les plans « … » (noir) n'ont pas de voix.

Pense à noter dans `docs/ASSETS.md` : la voix utilisée, la date, et les conditions d'utilisation de l'offre ElevenLabs (l'usage commercial ou dans un projet publié peut demander une offre payante).
