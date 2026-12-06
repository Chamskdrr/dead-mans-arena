# Mois PixelLab Tier 1 (12 $) : liste des générations

Abonnement pris une seule fois, **à résilier avant le renouvellement** (date de résiliation : _à noter le jour de l'achat_).
Budget : 2 000 générations ≈ 200 lancements. Estimation de cette liste : ~60 à 80 lancements, il reste de la marge pour refaire ce qui ne plaît pas.

Règle : toujours la même charte (bloc de style dark fantasy, couleurs ternes, contour sombre) et, dès qu'un sprite est retenu, s'en servir comme **référence de style** pour les suivants.

## 1. Sprites de combat (vue de côté, 64×64)
Tout est sur **le compte abonné** (2026-11-02). Les anciennes générations du compte du collègue ne servent plus.

| Personnage | Variante retenue (ligne, colonne) |
|------------|-----------------------------------|
| Barbare du Sud femme | **v3 (style des barbares du Nord) : L2 C1**, déjà sans arme |
| Barbare du Sud homme | **v3 (style des barbares du Nord) : L1 C2**, déjà sans arme |
| Elfe femme | L2 C1 |
| Elfe homme | L2 C1, rendu plus masculin, rhabillé sans capuche dans le style de l'elfe femme : **version de droite** (cape foncée, bandages clairs aux avant-bras) |
| Barbare du Nord femme | L1 C2 |
| Barbare du Nord homme | L1 C3 |
| Humaine | L1 C1 |
| Humain (version B, épée longue) | L2 C2 |
| Naine | L3 C3 |
| Nain (1re génération) | L2 C2 |
| Champion | L2 C2 |
| Garde | à choisir |

✅ **Les 11 modèles retenus sont désarmés** (outil Edit image, mode Pixen, 1 génération chacune, 64×64 sauf le champion) : ils sont dans la galerie PixelLab, en tête. Consigne utilisée : « remove the weapon from the character's hands, both hands empty, keep the same character, pose, clothes and colors ».

**Décision (2026-11-02)** : les modèles retenus sont **désarmés** (mains vides) pour servir de base ; les armes viendront ensuite en **déclinaisons par spécialisation** :
- Guerrier / Tank : bouclier + masse, marteau ou épée
- DPS physique : arme de la race (hache, dagues, cimeterre, épée)
- DPS Mage : bâton ou focus
- Healer : relique sacrée (ou branche vivante pour l'elfe)

## 1 bis. Déclinaisons par spécialisation ✅ (2026-11-02)
Les 10 personnages jouables ont leurs 4 versions (Guerrier, DPS, Mage, Healer) via l'outil Edit image, soit environ 50 générations avec les corrections. Les essais ratés ont été supprimés de la galerie par l'utilisateur.

| Race | Guerrier | DPS | Mage | Healer |
|------|----------|-----|------|--------|
| Nain / Naine | bouclier + marteau | hache à deux mains | bâton à cristal | relique sacrée |
| Humain / Humaine | bouclier + épée | épée longue | bâton à cristal | relique sacrée |
| Barbares du Nord | bouclier + hache | grande hache | bâton chaman (os, runes) | relique sacrée |
| Barbares du Sud | bouclier carapace + gourdin | hache d'abordage | bâton vaudou | relique sacrée |
| Elfes | bouclier feuille + lame | lames courbes jumelles | bâton de bois vivant | branche vivante |

**Astuces apprises (Edit image)**
- Bouclier + arme dans la même main : faire **2 retouches** — d'abord le bouclier seul sur le bras arrière (« far arm »), puis l'arme dans la main libre.
- Éviter le mot **« bearded axe »** : PixelLab ajoute une barbe au personnage. Dire « hatchet » ou « hand axe ».
- Pour un bâton : ajouter « only one character in the image, nothing else around » (sinon des mini-personnages apparaissent).

## 2. Animations de combat (outil « Animate », sur la variante retenue)
Pour chacun des 10 personnages jouables (5 races × 2 sexes) :
- ☐ Attaque (4 à 6 images) — priorité 1
- ☐ Repos / respiration (4 images) — priorité 2
- ☐ Sort ou soin (4 images) — pour un ou deux modèles, réutilisable avec des effets

Le coup reçu et la mort se font **par le code** (flash, tremblement, fondu), pas d'animation à générer.

## 3. Exploration (vue de dessus, outil « Characters »)
- ☐ Les 10 personnages jouables : 4 directions + marche animée, **à la même échelle que la cellule** (32×32 conseillé)
- ☐ Le garde : 4 directions (idle suffit)

## 4. La cellule (outil « Maps » / tilesets, débloqué par le Tier 1)
- ☐ Tileset de cachot vu de dessus : sol de pierre, murs, barreaux, porte
- ☐ Objets (outil « Objects ») : lit de paille, seau, chaînes, torche murale, ossements
- ☐ Assembler la cellule dans Tiled (`assets/maps/cell.tmx`)

## 5. Bonus si le budget le permet
- ☐ Effets de combat : coup, sort, soin sacré, soin de la forêt (outil « Pixel Art VFX »)
- ☐ Icônes de compétences 32×32
- ☐ Éléments d'interface (cadres, barres de vie) dans le même style

## Après chaque séance
- Télécharger les originaux (pas les captures d'écran) dans `assets/…` avec des noms en anglais et en minuscules (`elf_female_attack.png`)
- Noter dans `ASSETS.md` : outil PixelLab, date, prompt, compte utilisé
