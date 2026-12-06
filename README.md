# Dead Man's Arena

RPG 2D dark fantasy en pixel art, écrit en **Java orienté objet** avec **libGDX**.
Projet d'équipe réalisé à Epitech Nancy (module Java, 2026).

![Menu principal](assets/ui/main_menu_background.png)

## Le jeu

Dans un monde médiéval sombre, tu ne choisis pas qui tu es : **tu nais**. Ta race, tes origines et tes dons sont tirés au hasard.
Capturé par le Syndicat, l'organisation criminelle la plus puissante du continent, tu es réduit en esclavage. Ta seule chance de survivre : **combattre dans l'arène**.

1. **La naissance** : le jeu tire ta race, ton origine et tes statistiques. Tu choisis ton prénom, ton nom de famille dépend de ta naissance.
2. **La capture** : une cinématique raconte comment le Syndicat t'a enchaîné.
3. **La cellule** : tu te déplaces librement (ZQSD, E pour interagir). C'est le tutoriel des déplacements.
4. **Le choix de la voie** : Guerrier, DPS (physique ou Mage) ou Healer, si tes dons te le permettent.
5. **L'arène** : 3 combats au tour par tour, puis le champion de l'arène.

Le résumé complet est dans [docs/resume-du-jeu.md](docs/resume-du-jeu.md), le game design dans [docs/gdd.md](docs/gdd.md).

## Technique

- **Java 17**, programmation orientée objet (diagrammes UML dans [docs/uml](docs/uml))
- **libGDX** (LWJGL3) pour l'affichage, les entrées et le son
- **Gradle** pour la compilation
- **JUnit** : plus de 300 tests, couverture avec **JaCoCo**, documentation **Javadoc**
- **GitHub Actions** : compilation, tests et rapports à chaque envoi

## Lancer le jeu

Il faut un JDK 17 ou plus.

| Action | Windows (PowerShell) | Linux / Mac |
|--------|----------------------|-------------|
| Lancer le jeu | `.\gradlew.bat run` | `./gradlew run` |
| Lancer les tests et la couverture | `.\gradlew.bat test` | `./gradlew test` |
| Générer la Javadoc | `.\gradlew.bat javadoc` | `./gradlew javadoc` |

Rapports : couverture dans `build/reports/jacoco/test/html/index.html`, Javadoc dans `build/docs/javadoc/index.html`.

## Organisation

```
src/main/java/fr/deadmansarena/   le code du jeu
    Launcher.java                 ouvre la fenêtre
    DeadMansArena.java            le jeu : gère les écrans
    model/                        les règles (races, statistiques, combat, monde)
    screen/                       les écrans (démarrage, menus, cellule, arène)
    cutscene/                     les cinématiques
src/test/java/                    les tests JUnit
assets/                           images, musiques, sons et voix
docs/                             documentation (game design, UML, cinématiques, assets)
```

## Crédits

Projet d'équipe Epitech. Les sources et licences des images, musiques et sons sont listées dans [docs/ASSETS.md](docs/ASSETS.md).
