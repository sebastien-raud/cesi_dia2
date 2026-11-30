# Démo : Contraintes sur les attributs

## Objectif

Comparer les deux niveaux de contrainte : celles de la base (`@Column`) et celles de Java (Bean Validation, avec Hibernate Validator). Les mêmes saisies invalides sont enregistrées deux fois : sans Bean Validation, puis avec. Exemple générique (livres et auteurs), sans la relation de la démo 02 pour isoler les contraintes. Le TP 3 applique ces contraintes à `Customer` (avec `@Email`).

## Points clés à faire passer

- `@Column(nullable = false, length = 100, unique = true)` décrit le schéma : c'est la base qui refuse, avec une erreur SQL peu lisible ;
- `@NotBlank`, `@Size`, `@Pattern` sont vérifiées par Hibernate Validator **avant** l'envoi du SQL : aucun `insert` ne part, un message par champ ;
- il suffit d'ajouter la bibliothèque : Hibernate déclenche la validation tout seul au `persist` et au `merge` ;
- certaines règles n'existent que d'un côté : le format d'un ISBN (Java seulement), l'unicité (base seulement, Java ne connaît pas les autres lignes) ;
- les deux se complètent : la base reste la dernière barrière.

## Projet

```
projet/
  pom.xml                       # dépendances de la démo 01 + hibernate-validator et expressly (messages)
  src/main/resources/           # persistence.xml (SQL sur une ligne), journal réduit
  src/main/java/fr/cesi/library/
    Book.java                   # title : @NotBlank, @Size, @Column(nullable = false) ; isbn : @Pattern, @Column(unique = true)
    Author.java                 # name : @NotBlank, @Size, @Column(nullable = false)
    App.java                    # phase sans Bean Validation, puis phase avec
```

```bash
cd projet
mvn -q compile exec:java
```

## Déroulé détaillé

### 1. Lire `Book.java` et `Author.java`

Pour chaque champ, distinguer ce qui vient de `jakarta.persistence` (la base) et ce qui vient de `jakarta.validation` (Java).

### 2. Phase 1 : sans Bean Validation

Dans `App.java`, la fabrique est créée avec la validation désactivée (`jakarta.persistence.validation.mode = none`) et le contrôle des `nullable` d'Hibernate coupé (`hibernate.check_nullability = false`) : seule la base vérifie.

```
========== Sans Bean Validation ==========
Hibernate: insert into books (isbn,title) values (?,?)
>>> Refusé par la base : GenericJDBCException : could not execute statement [[SQLITE_CONSTRAINT_NOTNULL] A NOT NULL constraint failed (NOT NULL constraint failed: books.title)] [insert into books (isbn,title) values (?,?)]
Hibernate: insert into books (isbn,title) values (?,?)
Hibernate: select last_insert_rowid()
>>> Enregistré : Book #1 : Les Misérables (ISBN 978-2-253)
```

- le livre sans titre part en `insert`, et la base le refuse : message technique, en anglais ;
- l'ISBN `978-2-253` est **accepté** : aucune contrainte de base ne sait vérifier un format d'ISBN.

### 3. Phase 2 : avec Bean Validation

Comportement par défaut, dès que Hibernate Validator est dans le `pom.xml` :

```
========== Avec Bean Validation ==========
>>> Refusé par Bean Validation :
    title : Le titre est obligatoire
>>> Refusé par Bean Validation :
    isbn : L'ISBN doit comporter 13 chiffres
>>> Refusé par Bean Validation :
    name : Le nom de l'auteur est obligatoire
Hibernate: insert into books (isbn,title) values (?,?)
Hibernate: select last_insert_rowid()
>>> Enregistré : Book #1 : Les Misérables (ISBN 9782253096344)
Hibernate: insert into books (isbn,title) values (?,?)
>>> Refusé par la base : GenericJDBCException : could not execute statement [[SQLITE_CONSTRAINT_UNIQUE] A UNIQUE constraint failed (UNIQUE constraint failed: books.isbn)] [insert into books (isbn,title) values (?,?)]
```

- les trois saisies invalides (titre absent, ISBN mal formé, auteur sans nom) sont refusées **sans aucun `insert`** dans la console, avec les messages écrits dans les annotations ;
- le dernier livre reprend l'ISBN des Misérables : Bean Validation le laisse passer (il ne connaît pas les autres lignes), la contrainte `unique` de la base le refuse.

### 4. Poser la question au groupe

> Pourquoi garder `@Column(nullable = false)` si `@NotBlank` refuse déjà un titre vide ?

Réponse : la base peut être modifiée par d'autres programmes ou par un script SQL, sans passer par les entités Java. La contrainte en base protège toujours.

## Piège à éviter

Deux exceptions portent le nom `ConstraintViolationException` : celle de `jakarta.validation` (Bean Validation, celle qu'on attrape ici) et celle de `org.hibernate.exception` (erreur de contrainte SQL, selon le moteur : avec SQLite, Hibernate renvoie une `GenericJDBCException`, comme on le voit ici). Vérifier l'import. Les réglages de la phase 1 (`validation.mode = none`, `check_nullability = false`) ne servent qu'à la démonstration, ils ne se mettent pas dans un vrai projet.
