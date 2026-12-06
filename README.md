# Dead Man's Arena

RPG 2D dark fantasy en pixel art — Java orienté objet + libGDX.
Résumé du jeu : [docs/resume-du-jeu.md](docs/resume-du-jeu.md) · Plan : [docs/tasks/plan.md](docs/tasks/plan.md) · Tâches : [docs/tasks/todo.md](docs/tasks/todo.md) · Assets : [docs/ASSETS.md](docs/ASSETS.md) · Sujet : [docs/sujet-2DGame-project.pdf](docs/sujet-2DGame-project.pdf)

## Lancer
Il faut un JDK 17 ou plus.

| Action | PowerShell | cmd / Linux / Mac |
|--------|-----------|-------------------|
| Lancer le jeu | `.\gradlew.bat run` | `gradlew run` |
| Lancer les tests (+ couverture) | `.\gradlew.bat test` | `gradlew test` |
| Générer la Javadoc | `.\gradlew.bat javadoc` | `gradlew javadoc` |

Le code du jeu est en cours d'écriture.

## Organisation
```
src/main/java/fr/deadmansarena/   le code du jeu
    fr.deadmansarena.Launcher.java                 ouvre la fenêtre
    DeadMansArena.java            le jeu : gère les écrans
    screen/                       les écrans
src/test/java/                    les tests JUnit
assets/                           les images
docs/                             la documentation
build.gradle                      la configuration du projet (Gradle)
```

Rapports générés : couverture dans `build/reports/jacoco/test/html/index.html`, Javadoc dans `build/docs/javadoc/index.html`.
