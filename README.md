# Holiday Bag Reminder

Application de listes de bagages pour les voyages : choix d'un voyage, saisie de sa durée, puis préparation du sac en
cochant les objets un à un. Les quantités s'adaptent automatiquement au nombre de jours.

Projet **Kotlin Multiplatform / Compose Multiplatform** (Android, iOS, desktop JVM), développé avec un **agent de code
IA piloté et encadré** : spécification, revue et vérification systématique par les tests.

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/liste.png" width="250" alt="Liste des voyages : Plage, Ski, Week end Danse"/></td>
    <td align="center"><img src="docs/screenshots/voyage.png" width="250" alt="Détail du voyage Plage : objets à emporter et objets déjà cochés en bas de liste"/></td>
  </tr>
  <tr>
    <td align="center">Liste des voyages</td>
    <td align="center">Préparation du sac</td>
  </tr>
</table>

## Fonctionnalités

- **Listes de voyage prêtes à l'emploi** : plage, ski, week-end danse, chacune avec son décor illustré.
- **Préparation du sac** : objets cochés déplacés en bas de liste et estompés sur téléphone ; deux colonnes
  « À emporter » / « Dans le sac » avec compteurs sur grand écran (tablette, desktop).
- **Animation de rangement** : glissement vers le bas et fondu de l'objet coché, avec annulation si l'objet est
  décoché pendant l'animation.
- **Durée du voyage** : quantités multipliées par le nombre de jours, sauf pour les objets à quantité fixe.
- **Mode édition** : modification des quantités, bascule quantité fixe / proportionnelle, suppression d'objets.
- **Remise à zéro** d'un voyage.
- **Sac complet** : message de fin et liste estompée quand tout est coché.
- **Écran toujours allumé** (réglage) pendant la préparation du sac.
- **Thèmes clair et sombre**.

## Compétences mises en œuvre

### Développement assisté par IA

- Pilotage d'un agent de code (Claude Code dans Android Studio) : cadrage, relecture, validation ; l'IA comme outil,
  pas comme pilote automatique.
- Rédaction du contexte projet pour l'agent : [`CLAUDE.md`](CLAUDE.md) construit par interview (architecture,
  conventions, commandes, garde-fous).
- Spécification des fonctionnalités en amont par interviews structurées (« grilling »), avant toute ligne de code.
- Revues de code assistées : détection de code smells, déplacement de la validation dans le ViewModel.
- Vérification du travail de l'agent par les tests et le lint, avec obligation de tests pour toute nouvelle logique.
- Utilisation de skills pour encadrer l'agent :
  - **mattpocock-skills** : grilling pour cadrer les besoins, TDD, revue de code, diagnostic de bugs ;
  - **ponytail** : changement minimal et complet, refus de la sur-ingénierie, audit et revue de la dette.
- Automatisation des tâches répétitives par un skill de projet : génération de ce README et de ses captures
  d'écran via [`/readme-screenshots`](.claude/skills/readme-screenshots/SKILL.md).

### Compétences techniques

- **Multiplateforme** : Kotlin Multiplatform et Compose Multiplatform pour Android, iOS et desktop JVM ;
  `expect`/`actual` pour le code propre à chaque plateforme (base de données, réglages, écran allumé).
- **Architecture** : couches domain / data / view, MVVM, `StateFlow` unique par écran (`Loading` / `Value` /
  `Error`), événements de navigation à usage unique, domaine sans dépendance à un framework.
- **Données** : Room multiplateforme (entités, DAO, convertisseurs, initialisation depuis des modèles) ; DataStore pour
  les réglages.
- **Injection de dépendances** : Koin, module commun et module par plateforme.
- **Navigation** : Compose Navigation typée avec routes `@Serializable`.
- **UI** : Material 3, thèmes clair et sombre, décors illustrés par catégorie, mise en page adaptative selon la
  largeur disponible, animations Compose.
- **Accessibilité** : audits TalkBack (descriptions et états annoncés, gestion du focus après une coche), analyse
  visuelle des contrastes avec test automatisé WCAG AA (4.5:1), taille des zones tactiles, police agrandie.
- **Robustesse** : correction des doubles clics, des doubles retours arrière et des taps perdus ; validation des
  saisies.
- **Tests** : ViewModels avec fakes en `commonTest`, Room sur base en mémoire (`BundledSQLiteDriver`), test de
  contraste.
- **Ressources** : textes en Compose Multiplatform Resources, icône et nom d'application.
- **Git** : branches de fonctionnalité et pull requests.

## Compilation et lancement

Commandes à lancer depuis la racine du projet (sous Windows, remplacer `./gradlew` par `.\gradlew.bat`).

| Cible | Commande |
|---|---|
| Android (debug) | `./gradlew :composeApp:assembleDebug` |
| Desktop (JVM) | `./gradlew :composeApp:run` |
| iOS | ouvrir le dossier [`iosApp`](iosApp) dans Xcode et lancer l'app |
| Tests JVM | `./gradlew :composeApp:jvmTest` |
| Tous les tests | `./gradlew :composeApp:allTests` |
| Tests + lint | `./gradlew :composeApp:check` |

## Organisation du code

- [`composeApp/src/commonMain`](composeApp/src/commonMain/kotlin) : code partagé (domaine, données, écrans).
- `androidMain`, `iosMain`, `jvmMain` : implémentations propres à chaque plateforme.
- [`iosApp`](iosApp/iosApp) : point d'entrée de l'application iOS.
