# Démo : Chargement des données et requêtes

## Objectif

Rendre visibles les requêtes qu'Hibernate envoie quand on parcourt des relations (lazy, N+1, `JOIN FETCH`), puis écrire les recherches que l'ORM ne devine pas : paramètre, agrégat, pagination, requête native. Exemple générique (auteurs et livres). Le TP 5 applique ces requêtes aux factures.

La démo se joue en deux parties, chacune après la séquence de cours correspondante.

## Points clés à faire passer

- une relation lazy (`@OneToMany`) est chargée au premier accès, par une requête de plus ;
- parcourir N auteurs et leurs livres coûte 1 + N requêtes : rien ne le montre dans le code Java, tout se voit dans la console ;
- après fermeture de l'`EntityManager`, une relation lazy non chargée n'est plus accessible : `LazyInitializationException` ;
- `JOIN FETCH` charge la relation dans la même requête ;
- eager (`@ManyToOne`) n'est pas gratuit non plus : un livre chargé sans jointure fait charger son auteur par une requête séparée ;
- les recherches métier s'écrivent en JPQL, toujours avec des paramètres nommés ;
- une requête native est du SQL du moteur : elle ne suit pas un changement de base.

## Projet

```
projet/
  pom.xml                                # dépendances de la démo 02
  src/main/resources/
    META-INF/persistence.xml             # create, show_sql, generate_statistics (comptage des requêtes)
  src/main/java/fr/cesi/library/
    Author.java                          # @OneToMany lazy (valeur par défaut)
    Book.java                            # @ManyToOne eager (valeur par défaut), publishedOn (LocalDate)
    App.java                             # 3 auteurs, 8 livres, puis les étapes 1 à 7
```

Chaque étape ouvre un `EntityManager` neuf, puis affiche le nombre de requêtes SQL envoyées (statistiques d'Hibernate). Les lignes `Hibernate: ...` sont les requêtes elles-mêmes.

```bash
cd projet
```

## Déroulé détaillé

### Partie chargement

```bash
mvn -q compile exec:java -Dexec.args="chargement"
```

Passer les `create table` et `insert` du début : on s'intéresse aux étapes.

#### 1. N+1

```
>>> 1. N+1 : les auteurs, puis les livres de chacun
Hibernate: select a1_0.id,a1_0.name from authors a1_0 order by a1_0.name
Hibernate: select ... from books b1_0 where b1_0.author_id=?
    George Sand : 2 livre(s)
Hibernate: select ... from books b1_0 where b1_0.author_id=?
    Victor Hugo : 3 livre(s)
Hibernate: select ... from books b1_0 where b1_0.author_id=?
    Émile Zola : 3 livre(s)
    → 4 requête(s) SQL
```

Montrer la boucle dans `App.java` : rien n'y ressemble à une requête, c'est `getBooks().size()` qui déclenche chaque `select`. Avec 100 auteurs : 101 requêtes.

(« Émile » arrive après « Victor » : SQLite trie par code de caractère, le É vient après les lettres sans accent.)

#### 2. `LazyInitializationException`

```
>>> 2. Accès à une relation lazy après fermeture de l'EntityManager
Hibernate: select a1_0.id,a1_0.name from authors a1_0 where a1_0.id=?
    LazyInitializationException : Cannot lazily initialize collection of role 'fr.cesi.library.Author.books' with key '1' (no session)
```

L'auteur a été chargé, pas ses livres ; l'`EntityManager` est fermé, plus de connexion pour aller les chercher.

#### 3. `JOIN FETCH`

```
>>> 3. JOIN FETCH : auteurs et livres en une seule requête
Hibernate: select distinct a1_0.id,b1_0.author_id,... from authors a1_0 join books b1_0 on a1_0.id=b1_0.author_id order by a1_0.name
    George Sand : 2 livre(s)
    Victor Hugo : 3 livre(s)
    Émile Zola : 3 livre(s)
    → 1 requête(s) SQL
```

Même affichage qu'à l'étape 1, une seule requête. Elle corrige aussi l'étape 2 : les livres sont chargés avant la fermeture.

### Partie requêtes

```bash
mvn -q compile exec:java -Dexec.args="requetes"
```

#### 4. Recherche par auteur

```
>>> 4. Recherche par auteur, avec un paramètre nommé
Hibernate: select ... from books b1_0 join authors a1_0 on a1_0.id=b1_0.author_id where a1_0.name=? order by b1_0.published_on
Hibernate: select a1_0.id,a1_0.name from authors a1_0 where a1_0.id=?
    Notre-Dame de Paris (1831, Victor Hugo)
    Les Contemplations (1856, Victor Hugo)
    Les Misérables (1862, Victor Hugo)
    → 2 requête(s) SQL
```

- `b.author.name` en JPQL devient une jointure en SQL ;
- le `?` est le paramètre `:name` : jamais de concaténation ;
- la seconde requête charge l'auteur (eager) : la jointure sert au filtre, pas au chargement. `JOIN FETCH b.author` la supprimerait.

#### 5. Nombre de livres par auteur

```
>>> 5. Nombre de livres par auteur (le résultat n'est plus une entité)
Hibernate: select a1_0.name,count(b1_0.id) from books b1_0 join authors a1_0 on a1_0.id=b1_0.author_id group by a1_0.name order by a1_0.name
    George Sand : 2
    Victor Hugo : 3
    Émile Zola : 3
```

Chaque ligne est un `Object[]` : `row[0]` le nom, `row[1]` le nombre.

#### 6. Pagination

```
>>> 6. Pagination : page 2, trois livres par page
Hibernate: select ... from books b1_0 order by b1_0.title limit ? offset ?
Hibernate: select a1_0.id,a1_0.name from authors a1_0 where a1_0.id=?
Hibernate: select a1_0.id,a1_0.name from authors a1_0 where a1_0.id=?
    La Mare au diable (1846, George Sand)
    Les Contemplations (1856, Victor Hugo)
    Les Misérables (1862, Victor Hugo)
    → 3 requête(s) SQL
```

`setFirstResult(3)` et `setMaxResults(3)` deviennent `limit ? offset ?`. Les deux requêtes suivantes chargent les deux auteurs de la page (eager, une requête par auteur différent).

#### 7. Requête native

```
>>> 7. Requête native : les tables de la base, lues dans le catalogue de SQLite
Hibernate: SELECT name FROM sqlite_master WHERE type = 'table' ORDER BY name
    authors
    books
```

Le SQL part tel quel : `sqlite_master` n'existe pas dans PostgreSQL (démo 05), la requête casserait au changement de moteur.

## Piège à éviter

Ne pas « corriger » le N+1 en passant `@OneToMany` en `fetch = FetchType.EAGER` : les livres seraient chargés partout, même quand on ne les affiche pas, et le nombre de requêtes ne baisse pas forcément. Garder lazy, et demander `JOIN FETCH` dans les requêtes qui en ont besoin. Sans argument, le programme joue les deux parties à la suite.
