---
title: Spring Data JPA
---

# Spring Data JPA

Le repository qui s'écrit tout seul

---

## Spring, Spring Boot, Spring Data

- **Spring Framework** : un conteneur qui **crée les objets et les relie entre eux** (injection de dépendances), pensé comme alternative légère aux EJB
- **Spring Boot** : démarre une application Spring avec le **minimum de configuration**
- **Spring Data** : une famille de projets qui **écrivent les repositories** (JPA, MongoDB, Redis...)

**Spring Data JPA** = Spring Data + JPA, avec Hibernate dessous

<!--
L'injection de dépendances : une classe ne fabrique pas ses collaborateurs avec `new`, elle les reçoit. Spring les construit et les lui fournit.

Spring Data JPA ne remplace pas JPA ni Hibernate : il s'appuie dessus.
-->

---

## Petit historique de Spring

<img class="schema" src="./public/spring-historique.svg" alt="Frise : Rod Johnson, Spring 1.0, Spring Data, Spring Boot 1.0, Spring Boot 3, Spring Boot 4">

<!--
Une étape après l'autre.

- 2002 : Rod Johnson publie « Expert One-on-One J2EE Design and Development », qui critique la lourdeur des EJB et propose une approche plus simple. Son code d'exemple est à l'origine de Spring.
- 2004 : Spring Framework 1.0.
- 2010 : Spring Data, pour retirer le code répétitif d'accès aux données.
- 2014 : Spring Boot 1.0. Avant, démarrer une application Spring demandait des fichiers de configuration et un serveur à installer.
- 2022 : Spring Boot 3, Java 17 minimum et passage à `jakarta` (comme JPA 3.0).
- 2025 : Spring Boot 4, avec Spring Framework 7.

Même histoire qu'Hibernate : une réaction à la lourdeur des EJB.
-->

---

## Les trois idées de Spring Boot

- **Starters** : une seule dépendance (`spring-boot-starter-data-jpa`) tire tout ce qu'il faut, en versions compatibles
- **Configuration automatique** : Spring Boot détecte ce qui est sur le classpath et configure l'essentiel (base, `EntityManagerFactory`, transactions)
- **Application exécutable** : un `main` ordinaire, sans serveur à installer

---

## Une application Spring Boot

```java
@SpringBootApplication
public class App {
    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }
}
```

---

## Spring Boot et la persistance

- La configuration de la base dans `application.properties`, plus de `persistence.xml`
- Plus d'`EntityManagerFactory` à créer, plus de transaction à ouvrir à la main
- Ici, une application console (`CommandLineRunner`), sans serveur web

---

## Le repository

<v-switch>
  <template #0><img class="schema" src="./public/spring-data-1.svg" alt="Repository écrit à la main au-dessus de l'EntityManager"></template>
  <template #1><img class="schema" src="./public/spring-data-2.svg" alt="Interface de repository, implémentation écrite par Spring Data"></template>
</v-switch>

<!--
- Clic 1 : le repository écrit à la main avec l'EntityManager.
- Clic 2 : une interface, Spring Data écrit l'implémentation. Dessous, ce sont toujours JPA et Hibernate.
-->

---

## L'interface

```java
public interface BookRepository extends JpaRepository<Book, Integer> {

    List<Book> findByAuthorName(String name);

    @Query("SELECT b FROM Book b WHERE b.publishedOn >= :date")
    List<Book> findRecent(@Param("date") LocalDate date);
}
```

- `JpaRepository` fournit `save`, `findById`, `findAll`, `deleteById`... sans une ligne de code

---

## Les méthodes dérivées

| Méthode | Requête déduite |
| --- | --- |
| `findByTitle(t)` | `WHERE title = ?` |
| `findByAuthorName(n)` | `WHERE author.name = ?` (traverse la relation) |
| `findByTitleContaining(s)` | `WHERE title LIKE %s%` |
| `findByPublishedOnAfter(d)` | `WHERE publishedOn > ?` |
| `findAllByOrderByTitle()` | `ORDER BY title` |

**Spring lit le nom de la méthode et en déduit la requête**

<!-- Si le nom devient illisible, on passe à `@Query` avec du JPQL. -->

---

## `@Query` et la pagination

- `@Query` : le JPQL de la matinée, quand le nom deviendrait illisible
- `Pageable` : la pagination sans `setFirstResult` ni `setMaxResults`

```java
Page<Book> page = repository.findAll(PageRequest.of(0, 10, Sort.by("title")));
```

---

## Le revers

- Beaucoup de choses se passent **sans être écrites**
- En cas d'erreur, il faut savoir que **JPA et Hibernate** sont dessous
- C'est pour cela que le module commence **sans** Spring

---

## Des questions ?

---

## Sources

- [Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/) : documentation
- [Méthodes de requête](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html)
