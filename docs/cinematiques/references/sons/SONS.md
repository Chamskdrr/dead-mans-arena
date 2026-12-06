# Sons des cinématiques

Tous viennent de **Pixabay** : gratuits, utilisables dans un jeu (y compris commercial), **sans crédit obligatoire** ([licence Pixabay](https://pixabay.com/service/license-summary/)). On les crédite quand même dans l'écran des crédits du jeu. Téléchargés le 2026-11-04.

La colonne « IA » reprend l'indication de la page Pixabay : ces pistes ont peut-être été générées par IA. Elles restent utilisables sous la même licence.

## Musiques
| Fichier | Titre, auteur | IA | Usage prévu |
|---|---|---|---|
| `02_choeur_sombre_epique.mp3` | [Epic Dark Cinematic Choir Music](https://pixabay.com/music/choir-epic-dark-cinematic-choir-music-for-trailers-and-dramatic-scenes-428827/) — DesiFreeMusic | oui | **c4** Fin de l'intro (le Champion à genoux, la loge) |
| `03_shadow_of_the_forsaken.mp3` | [Shadow of the Forsaken](https://pixabay.com/music/orchestral-shadow-of-the-forsaken-dark-gothic-fantasy-music-529037/) — ONECinematicStudio | oui | **c2** La capture par le Syndicat |
| `04_song_of_the_ancients.mp3` | [Song of the Ancients](https://pixabay.com/music/adventure-song-of-the-ancients-epic-gothic-fantasy-music-436511/) — kaazoom | oui | **c1 partie B** Le tour du continent Pandragon ; en attendant, **écran de naissance** (`assets/music/birth_song_of_the_ancients.mp3`) |
| `05_whispers_of_the_past.mp3` | [Whispers of the Past](https://pixabay.com/music/adventure-whispers-of-the-past-epic-gothic-fantasy-music-436510/) — kaazoom | oui | **c1 partie A** La légende (fresques), `assets/music/prologue_whispers_of_the_past.mp3` |
| `06_latin_opera.mp3` | [Latin Opera](https://pixabay.com/music/choir-latin-opera-370442/) — Jean-Paul-V | oui | **c4** Variante pour la fin, ou le combat contre le Champion |
| `10_war_drum.mp3` | [War Drum](https://pixabay.com/music/adventure-war-drum-484498/) — Stereo_Color | non | **c3** Entrée dans l'arène (tension) |
| `12_taiko_war_drums.mp3` | [Intense Taiko War Drums](https://pixabay.com/music/adventure-intense-taiko-war-drums-for-epic-action-and-cinematic-trailers-428826/) — DesiFreeMusic | oui | Combat contre le Champion (en jeu) |

## Ambiances et bruitages
| Fichier | Titre, auteur | IA | Usage prévu |
|---|---|---|---|
| `13_foule_stade.mp3` | [Crowd Cheering in Stadium](https://pixabay.com/sound-effects/people-crowd-cheering-in-stadium-435357/) — vishiv | oui | **c3** La foule qui hurle ; arène en jeu |
| `21_herse_lourde.mp3` | [Gate Heavy Open/Close](https://pixabay.com/sound-effects/film-special-effects-gate-heavy-openclose-wav-103288/) — freesound_community | non | **c3** La herse se lève ; **c4** elle se referme ; fin de **c2** (porte de fer) |
| `22_air_donjon.mp3` | [Dungeon Air](https://pixabay.com/sound-effects/film-special-effects-dungeon-air-6983/) — freesound_community | non | Cellule (en jeu), en boucle |
| `23_gouttes_grotte.mp3` | [Cave Dripping Water](https://pixabay.com/sound-effects/cave-dripping-water-sound-effect-473424/) — PWLPL | oui | Cellule (en jeu), par-dessus l'air du donjon |
| `24_catacombes.mp3` | [Ancient Temple Horror Ambience – Dark Catacombs](https://pixabay.com/sound-effects/film-special-effects-ncient-temple-horror-ambience-dark-catacombs-atmosphere-539976/) — Coghezzi | non | **c3** Le couloir sombre vers l'arène |
| `25_cheval_charrette.mp3` | [Horse with Old Cart](https://pixabay.com/sound-effects/nature-horse-with-old-cart-27042/) — freesound_community | non | **c2** Le chariot-cage roule de nuit |
| `27_chaine_trainee.mp3` | [Steel chain dragged, shower reverb](https://pixabay.com/sound-effects/film-special-effects-steel-chain-dragged-shower-reverb-106252/) — freesound_community | non | **c2** Les chaînes sur les mains (son court, ~2 s : à **rejouer plusieurs fois**, voir plus bas) |
| `33_vent_desert.mp3` | [Desert Wind 2](https://pixabay.com/sound-effects/nature-desert-wind-2-350417/) — TanwerAman | non | **c2** La route des Terres d'Iblis ; **c1** les ruines (plan 4) |
| `38_torche.mp3` | [Waving Torch](https://pixabay.com/sound-effects/film-special-effects-waving-torch-85569/) — freesound_community | non | **c3** Les torches du couloir ; cellule (en jeu) |
| `39_pas_pierre.mp3` | [Stone Steps](https://pixabay.com/sound-effects/film-special-effects-stone-steps-6748/) — freesound_community | non | **c3** Les pas dans le couloir ; marche dans la cellule (en jeu) |
| `43_foule_rugissement.mp3` | [Stadium Roar](https://pixabay.com/sound-effects/people-stadium-roar-concert-for-hire-message-me-471943/) — MrMark81 | non | **c3** L'arène qui explose quand la herse s'ouvre ; victoires (en jeu) |
| `assets/music/cell_dungeon_piano.mp3` | [Atmosphere Dark Fantasy (Dungeon synth)(Piano Verse.)](https://pixabay.com/music/ambient-atmosphere-dark-fantasy-dungeon-synthpiano-verse-248215/) — DeusLower (2 min 40) | non | **Cellule** (en jeu), en boucle, avec les gouttes (23) très bas en dessous. Téléchargée le 2026-11-17 |

## Répéter un son court (les chaînes)
Pas besoin d'un fichier plus long : le jeu rejoue le même son.
- `sound.loop()` le répète en continu, et `sound.stop()` l'arrête à la fin du plan.
- Pour un rendu moins mécanique, on le rejoue 3 ou 4 fois de suite en changeant un peu la hauteur à chaque fois : `sound.play(volume, pitch, pan)`, avec un pitch au hasard entre 0.9 et 1.1.

## Couverture des cinématiques
Les 4 cinématiques ont maintenant **tout ce qu'il faut** :
| Cinématique | Musique | Ambiances et bruitages |
|---|---|---|
| c1 Prologue | 05 puis 04 | 33 vent (ruines) |
| c2 La capture | 03 | 33 vent, 27 chaînes, 25 chariot, 21 porte de fer |
| c3 Entrée dans l'arène | 10 | 24 couloir, 38 torches, 39 pas, 21 herse, 13 + 43 foule |
| c4 Fin de l'intro | 02 (ou 06) | 13 foule qui se tait, 21 herse |

## Pour plus tard (en jeu, pas les cinématiques)
- **Combats :** coups d'épée, impacts sur armure, parade, mort ; un son par pouvoir (sort de Mana, soin sacré, soin de la Forêt).
- **Arène :** un gong ou un cor au début de chaque combat.
- **Menu :** un clic sur les boutons et une musique d'écran titre.

Les fichiers sont en MP3. Dans libGDX, la musique se joue avec `Music` (fichiers longs) et les bruitages avec `Sound` (fichiers courts) ; le format MP3 est accepté par les deux.
