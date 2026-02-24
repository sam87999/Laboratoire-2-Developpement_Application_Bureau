# Tracker Films & Séries (Starter)

**But**: te donner une base propre (JavaFX + FXML + Neon/PostgreSQL) avec des **TODO** pour que tu complètes toi-même
les parties évaluées (CRUD + filtres + progression).

## Prérequis
- JDK 21+
- Maven
- JavaFX 21 (géré par Maven via javafx-maven-plugin)
- Une DB Neon PostgreSQL

## Démarrer
1) Ouvre le projet dans IntelliJ
2) Mets tes infos Neon dans `src/main/resources/application.properties`
3) Lance:
   ```bash
   mvn clean javafx:run
   ```

## À compléter (important)
- `service/ApiService.java` : requêtes SQL (CRUD) + mapping
- `controller/*` : events (Ajouter/Modifier/Supprimer), validation, filtres, recherche
- `view/form-view.fxml` : formulaire complet + bindings
- Ajoute les tables (`genres`, `contenus`, `progression_series`) dans Neon

> Ce starter compile et ouvre une fenêtre, mais il manque volontairement des blocs de logique.
