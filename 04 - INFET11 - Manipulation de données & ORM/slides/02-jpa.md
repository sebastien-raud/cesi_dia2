---
title: JPA et Hibernate
---

# JPA et Hibernate

Une norme, une implémentation

---

## Petit historique

<img class="schema" src="./public/jpa-historique.svg" alt="Frise : EJB 2, Hibernate, JDO, JPA 1.0, JPA 2.0, Jakarta EE, JPA 3.0, JPA 3.2">

<!--
**JPA** = *Java Persistence API* : l'API standard de Java pour la persistance des objets en base. Depuis le passage à Jakarta EE, le nom officiel est *Jakarta Persistence*, mais on dit toujours « JPA ».

Une étape après l'autre.

- 1999 : les entity beans d'EJB 2, la solution officielle de Java : lourde.
- 2001 : Hibernate (Gavin King), un outil simple, adopté en masse.
- 2002 : JDO, une autre norme de persistance, qui n'a pas gagné.
- 2006 : JPA 1.0, la norme, intégrée à Java EE 5 ; Hibernate l'implémente.
- 2009 : JPA 2.0, l'API Criteria : écrire une requête **en code Java** (objets et méthodes) plutôt qu'en texte JPQL. Intérêt : vérifiée à la compilation (une faute de frappe sur un nom de champ est une erreur de compilation, pas une erreur à l'exécution), et pratique pour **assembler une requête dynamiquement** (filtres facultatifs d'un formulaire de recherche). Inconvénient : beaucoup plus verbeuse, donc le JPQL reste préféré pour les requêtes simples, c'est celui du module.
- 2017 : Java EE passe à la fondation Eclipse, il devient Jakarta EE.
- 2020 : Jakarta Persistence 3.0, les paquets passent de `javax.persistence` à `jakarta.persistence`.
- 2025 : Jakarta Persistence 3.2, avec Hibernate 7.

Conséquence pratique : de vieux tutoriels utilisent `javax.persistence`, il faut `jakarta.persistence`.
-->

---

## JPA et Hibernate

| | JPA (Jakarta Persistence) | Hibernate |
| --- | --- | --- |
| Nature | une **norme** | une **implémentation** |
| Contient | interfaces et annotations | le code qui fait le travail |
| Paquet | `jakarta.persistence.*` | `org.hibernate.*` |
| Dans le `pom.xml` | non, c'est une API | oui, c'est la dépendance |

- Le code n'importe que `jakarta.persistence`
- Changer d'implémentation (EclipseLink) ne touche pas aux entités

<!-- Comparaison avec JDBC : l'API `java.sql` est la norme, le driver SQLite ou PostgreSQL est l'implémentation. -->

---

## Les pièces du puzzle

<img class="schema" src="./public/jpa-pieces.svg" alt="persistence.xml, EntityManagerFactory, EntityManager, base">

- `persistence.xml` : l'unité de persistance (URL, driver, dialecte, options)
- `EntityManagerFactory` : créée **une fois** au démarrage
- `EntityManager` : ouvert pour un travail, puis fermé

---

## Le contexte de persistance

- L'`EntityManager` garde en mémoire les entités qu'il **gère**
- Il compare leur état à l'état d'origine et repère seul les modifications
- Il envoie le SQL au `commit`, pas avant

```java
em.getTransaction().begin();
Book book = em.find(Book.class, 1);
book.setTitle("Nouveau titre");     // aucun appel de mise à jour
em.getTransaction().commit();       // le UPDATE part ici
```

---

## Le cycle de vie d'une entité

<img class="schema" src="./public/jpa-cycle-de-vie.svg" alt="Nouvelle, gérée, détachée, supprimée, et les méthodes qui font passer de l'une à l'autre">

<!--
- `persist()` : une entité nouvelle devient gérée.
- `find()` : la base fournit une entité gérée.
- `close()` : l'EntityManager se ferme, l'entité devient détachée : elle n'est plus suivie.
- `merge()` : reprend une entité détachée et la rend gérée.
- `remove()` : l'entité gérée sera supprimée au commit.
-->

---

## Une entité

```java
@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 200)
    private String title;

    private LocalDate publishedOn;

    protected Book() {
    }
}
```

---

## Les annotations de base

| Annotation | Rôle |
| --- | --- |
| `@Entity` | La classe correspond à une table |
| `@Table` | Nom de la table, si différent de la classe |
| `@Id` | Clé primaire |
| `@GeneratedValue` | Valeur de la clé produite par la base |
| `@Column` | Nom, longueur, obligation d'une colonne |

---

## Points de vigilance

- Un **constructeur sans argument** est obligatoire (JPA l'utilise)
- **Types objets** : `Integer` plutôt que `int` pour l'identifiant (une clé non encore attribuée vaut `null`)
- `LocalDate` est géré nativement

---

## Des questions ?

---

## Sources

- [Guide Hibernate ORM](https://docs.jboss.org/hibernate/orm/current/introduction/html_single/Hibernate_Introduction.html)
- [Jakarta Persistence](https://jakarta.ee/specifications/persistence/) : la norme et son historique
