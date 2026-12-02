# Démo : Spring Data JPA

## Objectif

Reprendre la bibliothèque en Spring Boot console : plus de `persistence.xml`, plus d'`EntityManager` ni de transaction à la main, des repositories écrits par Spring à partir d'une interface. Exemple générique (auteurs et livres). Le TP 6 fait la même chose avec `InvoiceRepository`.

## Points clés à faire passer

- les entités ne changent pas : ce sont les mêmes annotations JPA ;
- `application.properties` remplace `persistence.xml` ;
- `JpaRepository<Book, Integer>` fournit `save`, `findById`, `findAll`, `count`, `deleteById`... sans une ligne de code ;
- méthode dérivée : Spring lit le nom (`findByAuthorName`) et en déduit la requête ;
- `@Query` : le JPQL du matin, quand le nom deviendrait illisible ;
- `Pageable` : la pagination sans `setFirstResult` / `setMaxResults`, avec en prime le nombre total de pages ;
- le SQL affiché est le même que celui de la démo 06 : Hibernate travaille toujours en dessous.

## Projet

```
projet/
  pom.xml                               # parent Spring Boot 4.1.2, starter data-jpa, dialecte et driver SQLite
  src/main/resources/
    application.properties              # connexion, ddl-auto=create, show-sql, console allégée
  src/main/java/fr/cesi/library/
    Author.java, Book.java              # entités de la démo 02, sans changement
    AuthorRepository.java               # interface vide : tout est fourni
    BookRepository.java                 # méthodes dérivées, @Query, Page
    LibraryApplication.java             # main + CommandLineRunner : jeu de données puis étapes 1 à 5
```

```bash
cd projet
mvn -q spring-boot:run
```

## Déroulé détaillé

### 1. Ce qui disparaît

Ouvrir `application.properties` à côté du `persistence.xml` de la démo 06 : mêmes informations, plus de liste de classes (Spring trouve les entités seul). Dans `LibraryApplication`, montrer le constructeur : Spring fournit les repositories, on ne crée ni `EntityManagerFactory` ni `EntityManager`.

### 2. Lire `BookRepository`

Une interface sans implémentation. Demander : « qui écrit le code ? » (Spring, au démarrage).

### 3. Lancer

```bash
mvn -q spring-boot:run
```

Passer les `create table` et `insert` du début.

```
>>> 1. Méthodes fournies : count() et findById()
Hibernate: select count(*) from books b1_0
    7 livres
Hibernate: select ... from books b1_0 join authors a1_0 on a1_0.id=b1_0.author_id where b1_0.id=?
    Notre-Dame de Paris (1831, Victor Hugo)

>>> 2. Méthode dérivée : findByAuthorName("Émile Zola")
Hibernate: select ... from books b1_0 join authors a1_0 on a1_0.id=b1_0.author_id where a1_0.name=?
Hibernate: select a1_0.id,a1_0.name from authors a1_0 where a1_0.id=?
    L'Assommoir (1877, Émile Zola)
    Nana (1880, Émile Zola)
    Germinal (1885, Émile Zola)
```

`findByAuthorName` : `By` puis le chemin `author.name`, exactement le `WHERE b.author.name = :name` de la démo 06. Et la même seconde requête pour l'auteur (eager).

```
>>> 3. Méthode dérivée : findAllByOrderByTitle()
Hibernate: select ... from books b1_0 order by b1_0.title
    Germinal (1885, Émile Zola)
    Indiana (1832, George Sand)
    ...

>>> 4. @Query : livres parus depuis 1870
Hibernate: select ... from books b1_0 where b1_0.published_on>=? order by b1_0.published_on
    L'Assommoir (1877, Émile Zola)
    Nana (1880, Émile Zola)
    Germinal (1885, Émile Zola)

>>> 5. Pagination : page 2, trois livres par page, triés par titre
Hibernate: select ... from books b1_0 order by b1_0.title limit ? offset ?
Hibernate: select count(b1_0.id) from books b1_0
    La Mare au diable (1846, George Sand)
    Les Misérables (1862, Victor Hugo)
    Nana (1880, Émile Zola)
    page 2 sur 3, 7 livres en tout
```

- `findAllByOrderByTitle` : la méthode annoncée au jour 1, sans JPQL ;
- `findRecent` porte un nom libre : c'est `@Query` qui donne la requête ;
- `PageRequest.of(1, 3, ...)` : les pages sont numérotées à partir de 0 ; Spring ajoute seul le `count` qui donne le nombre de pages.

### 4. Une méthode dérivée de plus, en direct (facultatif)

Ajouter dans `BookRepository` :

```java
List<Book> findByTitleContaining(String word);
```

et dans `run()` :

```java
books.findByTitleContaining("Mis").forEach(b -> System.out.println("    " + b));
```

Relancer : `where b1_0.title like ? escape '\'`, et « Les Misérables » s'affiche. Retirer ces deux lignes après la démo.

## Piège à éviter

Une faute dans le nom d'une méthode dérivée (`findByAutorName`) ne se voit pas à la compilation : Spring refuse de démarrer, avec un message qui cite la propriété introuvable (`No property 'autorName' found for type 'Book'`). Lire ce message plutôt que chercher dans le code Java. Hibernate et JPA restent en dessous : une `LazyInitializationException` ou un N+1 se diagnostiquent comme dans la démo 06.
