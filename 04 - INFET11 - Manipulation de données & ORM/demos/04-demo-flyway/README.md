# Démo : Migrations avec Flyway

## Objectif

Montrer le schéma géré par des scripts SQL versionnés : Flyway joue les scripts manquants au démarrage et les note dans `flyway_schema_history`, Hibernate se contente de vérifier (`validate`) que les entités correspondent au schéma. Exemple générique (livres). Le TP 4 applique la même démarche au fil rouge.

## Points clés à faire passer

- chaque évolution du schéma est un fichier `V<version>__<description>.sql` dans `src/main/resources/db/migration/` (deux tirets bas) ;
- au démarrage, Flyway compare les fichiers à la table `flyway_schema_history` et ne joue que les nouveaux, dans l'ordre ;
- une migration peut aussi modifier les données (`UPDATE` dans `V2__`), ce que `hbm2ddl.auto = update` ne sait pas faire ;
- un script déjà joué ne se modifie plus : on en écrit un nouveau ;
- Hibernate en `validate` refuse de démarrer si une entité est en avance sur le schéma : c'est une sécurité, pas un bug.

## Projet

```
projet/
  pom.xml                                   # dépendances de la démo 01 + flyway-core
  src/main/resources/
    META-INF/persistence.xml                # hbm2ddl.auto = validate
    simplelogger.properties                 # messages de Flyway affichés, le reste réduit aux erreurs
    db/migration/V1__create_books.sql       # table books + deux livres
    db/migration/V2__add_isbn_to_books.sql  # colonne isbn + mise à jour d'un livre
  src/main/java/fr/cesi/library/
    Book.java                               # id, title, isbn ; pageCount en commentaire (étape 5)
    App.java                                # Flyway migrate, historique, lecture par Hibernate
```

```bash
cd projet
```

Partir d'une base vide : supprimer `library.db` s'il reste d'une répétition.

## Déroulé détaillé

### 1. Lire les deux scripts

`V1__` crée la table et insère deux livres ; `V2__` ajoute une colonne puis met à jour un livre existant. Noter qu'on écrit du SQL du moteur (`AUTOINCREMENT` est propre à SQLite) : point repris dans la démo 05.

### 2. Premier lancement

```bash
mvn -q compile exec:java
```

→ Flyway crée sa table d'historique et joue les deux scripts :

```
... Creating Schema History table "main"."flyway_schema_history" ...
... Current version of schema "main": << Empty Schema >>
... Migrating schema "main" to version "1 - create books"
... Migrating schema "main" to version "2 - add isbn to books"
... Successfully applied 2 migrations to schema "main", now at version v2

>>> Historique des migrations :
    V1 create books : SUCCESS
    V2 add isbn to books : SUCCESS

>>> Livres en base :
    Book #1 : Les Misérables (ISBN 9782253096344)
    Book #2 : Notre-Dame de Paris (ISBN null)
```

Hibernate a démarré en `validate` : les entités correspondent au schéma créé par Flyway.

### 3. Second lancement

```bash
mvn -q exec:java
```

→ Rien n'est rejoué :

```
... Current version of schema "main": 2
... Schema "main" is up to date. No migration necessary.
```

### 4. Regarder la table d'historique (facultatif)

```bash
sqlite3 library.db "SELECT installed_rank, version, description, script, success FROM flyway_schema_history;"
```

```
1|1|create books|V1__create_books.sql|1
2|2|add isbn to books|V2__add_isbn_to_books.sql|1
```

### 5. Entité en avance sur le schéma

Dans `Book.java`, décommenter le champ `pageCount`, puis relancer :

```bash
mvn -q compile exec:java
```

→ Flyway n'a rien à jouer, et Hibernate refuse de démarrer :

```
Schema validation: missing column [page_count] in table [books]
```

Créer `src/main/resources/db/migration/V3__add_page_count_to_books.sql` :

```sql
ALTER TABLE books ADD COLUMN page_count INTEGER;
```

Relancer : Flyway joue la version 3 seulement, et Hibernate démarre.

```
... Migrating schema "main" to version "3 - add page count to books"
    V3 add page count to books : SUCCESS
```

### 6. Remettre la démo dans son état initial

Supprimer `V3__add_page_count_to_books.sql` et `library.db`, recommenter `pageCount`.

## Piège à éviter

Ne pas modifier `V1__` ou `V2__` après les avoir joués pour « corriger » : Flyway stocke une somme de contrôle de chaque script et refuse de démarrer si elle a changé, même pour un simple commentaire ajouté (`Validate failed: Migrations have failed validation`, puis `Migration checksum mismatch for migration version 1`). L'id de `Book` est un `Integer` : en SQLite, seule une colonne `INTEGER PRIMARY KEY` s'auto-incrémente, et `validate` refuserait un `Long` (il attend `bigint`).
