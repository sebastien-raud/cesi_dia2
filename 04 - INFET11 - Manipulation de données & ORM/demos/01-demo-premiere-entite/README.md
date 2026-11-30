# Démo : Première entité JPA

## Objectif

Montrer le cycle complet d'une entité JPA avec Hibernate et SQLite : configuration (`persistence.xml`), annotations de base, CRUD avec l'`EntityManager`, et le SQL qu'Hibernate écrit à notre place. Exemple générique : une bibliothèque de livres, sans lien avec la facturation. Le TP 1 applique la même démarche à `Invoice`.

## Points clés à faire passer

- le code n'importe que `jakarta.persistence` (la norme JPA) ; Hibernate (l'implémentation) n'apparaît que dans le `pom.xml` et `persistence.xml` ;
- `@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `@Column` suffisent à décrire la table ; un champ sans annotation devient une colonne du même nom ;
- `hbm2ddl.auto = create` : Hibernate crée la table à partir de la classe (code first) ;
- créer, lire par id, modifier, supprimer : **aucune ligne de SQL écrite** ;
- une entité **gérée** modifiée part toute seule en `UPDATE` au `commit`, sans appel explicite ;
- seule la recherche (lister, trier) demande une requête, en JPQL, sur la classe `Book` et non sur la table `books`.

## Projet

```
projet/
  pom.xml                                  # hibernate-core, hibernate-community-dialects (SQLite), sqlite-jdbc, slf4j-simple
  src/main/resources/
    META-INF/persistence.xml               # unité de persistance "library" : URL, dialecte, create, show_sql
    META-INF/services/...LoggerProvider    # envoie le journal d'Hibernate vers slf4j
    simplelogger.properties                # journal réduit aux erreurs : seul le SQL reste visible
  src/main/java/fr/cesi/library/
    Book.java                              # l'entité
    App.java                               # les 5 étapes du CRUD
```

Se placer dans le projet avant de lancer les commandes :

```bash
cd projet
```

## Déroulé détaillé

### 1. Lire le `pom.xml` et `persistence.xml`

- `hibernate-core` apporte Hibernate et les annotations `jakarta.persistence` ;
- `hibernate-community-dialects` : le dialecte SQLite n'est pas dans le cœur d'Hibernate ;
- `persistence.xml` : le nom de l'unité (`library`), l'URL `jdbc:sqlite:library.db`, le dialecte, `create`, `show_sql` ;
- `hibernate.column_ordering_strategy = legacy` : réglage technique, sans le commenter au groupe (voir « Piège à éviter »).

### 2. Lire `Book.java`

Annotations une par une ; insister sur le constructeur sans argument (obligatoire pour JPA, `protected` pour ne pas l'offrir au reste du code) et sur `Integer` plutôt que `int` (un livre pas encore enregistré n'a pas d'id : `null`). `Integer` plutôt que `Long` : SQLite n'auto-incrémente qu'une colonne `INTEGER`, et Hibernate en `validate` (démo 04) refuse un `Long` face à cette colonne.

### 3. Lancer

```bash
mvn -q compile exec:java
```

→ Hibernate commence par créer la table, déduite de la classe :

```
Hibernate: 
    drop table if exists books
Hibernate: 
    create table books (
        id integer,
        publishedOn date,
        title varchar(200) not null,
        primary key (id)
    )
```

### 4. Suivre les étapes dans la console, en regard de `App.java`

Étape 1, `persist` : un `insert` par livre (suivi de `select last_insert_rowid()` pour récupérer l'id produit par SQLite).

```
>>> Enregistré : Book #1 : Les Misérables (1862-04-03)
```

Étapes 2 et 3, `find` puis modification du titre : un `select ... where b1_0.id=?`, puis un `update` **alors qu'aucune méthode n'a été appelée** : c'est le contexte de persistance qui a repéré le changement au `commit`.

```
>>> Relu : Book #1 : Les Misérables (1862-04-03)

Hibernate: 
    update
        books 
    set
        publishedOn=?,
        title=? 
    where
        id=?
```

Étape 4, requête JPQL `SELECT b FROM Book b ORDER BY b.title` : Hibernate la traduit en SQL (`from books b1_0 order by b1_0.title`).

```
>>> Livres triés par titre :
    Book #3 : Les Contemplations (1856-04-23)
    Book #1 : Les Misérables (édition intégrale) (1862-04-03)
    Book #2 : Notre-Dame de Paris (1831-03-16)
```

Étape 5, `remove` : un `select` (l'entité doit être gérée pour être supprimée) puis le `delete`.

```
>>> Supprimé : livre #1
```

### 5. Regarder la base (facultatif)

```bash
sqlite3 library.db "SELECT *, typeof(publishedOn) FROM books;"
```

→ Deux livres restants ; la date est stockée en nombre de millisecondes depuis 1970, SQLite n'ayant pas de vrai type date (point repris au jour 2, lors du changement de moteur) :

```
-4380048000000|2|Notre-Dame de Paris|integer
-3587760000000|3|Les Contemplations|integer
```

Hibernate refait la conversion dans l'autre sens : côté Java, on ne voit que des `LocalDate`.

### 6. Poser la question au groupe

> Combien de lignes de SQL a-t-on écrites ? Combien en aurait-il fallu en JDBC, comme dans l'`InvoiceRepository` d'INFET9 ?

Réponse : une seule requête (la recherche JPQL), contre une requête, un `PreparedStatement` et la lecture du `ResultSet` pour chaque opération en JDBC.

## Piège à éviter

Garder `hibernate.column_ordering_strategy = legacy` dans `persistence.xml` (clé primaire en première colonne). Sans ce réglage, Hibernate 7 trie les colonnes par ordre alphabétique, et le dialecte SQLite crée l'id **sans type** dès qu'une colonne `integer` le précède (ex. `author_id`) : SQLite ne l'auto-incrémente plus et les lignes ont un id `null`. C'est un défaut d'Hibernate (`ColumnDefinitions.appendColumnDefinition`, qui cherche le mot `integer` dans tout le `CREATE TABLE` déjà écrit), constaté avec Hibernate 7.4.15.

Ne pas parler des relations ici : une seule entité, pour que le cycle de vie et le SQL généré restent lisibles. Ne pas réutiliser le même `EntityManager` pour toutes les étapes : un `EntityManager` par étape montre qu'une entité relue dans un nouvel `EntityManager` est de nouveau gérée.
