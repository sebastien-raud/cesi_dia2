---
title: Pourquoi un ORM
---

# Pourquoi un ORM

Des objets Java aux tables, sans traduire à la main

---

## Le JDBC écrit à la main

```java
String sql = "SELECT id, title, published_on FROM books WHERE id = ?";
try (Connection c = dataSource.getConnection();
     PreparedStatement ps = c.prepareStatement(sql)) {
    ps.setInt(1, id);
    try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
            Book book = new Book();
            book.setId(rs.getInt("id"));
            book.setTitle(rs.getString("title"));
            book.setPublishedOn(LocalDate.parse(rs.getString("published_on")));
            return book;
        }
    }
}
```

<!-- Compter ensemble ce qui est écrit pour lire un seul livre, puis ce qui reste à écrire pour ses auteurs, pour l'insertion, la modification, la suppression. -->

---

## Ce que ça coûte

- La requête SQL est un **texte** : aucune vérification à la compilation
- Ouvrir et fermer la connexion, le `PreparedStatement`, le `ResultSet`
- Reconstruire chaque objet **champ par champ**
- Une seconde requête pour les objets liés
- Convertir les types (une date stockée en texte)

**Le même code, recopié pour chaque classe**

---

## Petit historique

<img class="schema" src="./public/orm-historique.svg" alt="Frise : modèle relationnel (1970), objets, premiers ORM, EJB 2, Hibernate, Fowler, Rails, JPA">

<!--
Une époque après l'autre.

- 1970 : Edgar Codd, modèle relationnel (IBM). Les bases de données sont des tables.
- Années 1980 : les langages à objets se répandent (Smalltalk, C++). On programme en objets mais on stocke en tables.
- Années 1990 : premiers outils de correspondance objet / relationnel (TopLink pour Smalltalk puis Java).
- 1999 : EJB 2, les entity beans : la solution officielle de Java, trop lourde, trop de fichiers de configuration.
- 2001 : Hibernate, Gavin King, par réaction aux entity beans.
- 2002 : Martin Fowler décrit les patrons Active Record et Data Mapper dans « Patterns of Enterprise Application Architecture ».
- 2004 : Ruby on Rails popularise l'Active Record.
- 2006 : JPA 1.0, la norme Java, nourrie par l'expérience d'Hibernate.
-->

---

## L'écart objet / relationnel

<img class="schema" src="./public/orm-ecart.svg" alt="Objets Java (Author, Book) et tables (authors, books) reliés par l'ORM">

<!-- On parle de « décalage d'impédance » : deux manières de décrire la même chose. -->

---

## Deux mondes, deux vocabulaires

| Côté Java | Côté base |
| --- | --- |
| Objets, références (`author.getBooks()`) | Tables, clés étrangères (`author_id`) |
| Héritage | Pas d'héritage |
| Collections | Jointures |
| Identité (`==`) et égalité (`equals`) | Clé primaire |

---

## Un ORM

**Object-Relational Mapping** : on décrit **une fois** la correspondance entre classes et tables, l'outil écrit le SQL

- Une classe correspond à une table
- Un champ correspond à une colonne
- Une référence correspond à une clé étrangère

---

## Deux façons de faire

<v-switch>
  <template #0><img class="schema" src="./public/orm-modeles-1.svg" alt="Active Record : l'objet se sauvegarde lui-même"></template>
  <template #1><img class="schema" src="./public/orm-modeles-2.svg" alt="Data Mapper : un mapper sépare l'objet de la base"></template>
</v-switch>

<!--
Deux patrons décrits par Martin Fowler en 2002.

- Clic 1 : Active Record. L'objet porte les champs et sait se sauvegarder : `book.save()`.
- Clic 2 : Data Mapper. L'objet est un objet Java ordinaire, un mapper à part (`EntityManager`) fait le travail : `em.persist(book)`.
-->

---

## Active Record ou Data Mapper

| | Active Record | Data Mapper |
| --- | --- | --- |
| L'objet sait-il se sauvegarder ? | oui : `book.save()` | non : `em.persist(book)` |
| Objet métier | mélangé avec l'accès à la base | simple objet Java |
| Tester sans base | difficile | facile |
| Mise en route | très rapide | plus de pièces |
| Exemples | Rails (ActiveRecord), Laravel (Eloquent), Django ORM | Hibernate / JPA, Doctrine, SQLAlchemy, Entity Framework |

**JPA est un Data Mapper**

<!-- Les deux fonctionnent. Active Record : très productif sur des applications simples. Data Mapper : mieux quand le métier grossit. TypeORM propose les deux styles. -->

---

## Ce que l'ORM ne fait pas

- Il n'invente pas les **recherches métier** : on les exprime en JPQL
- Il ne dispense pas de **connaître SQL** : il faut savoir lire ce qu'il génère
- Il ne rend pas une requête lente rapide (le problème N+1, jour 3)
- Il ne **conçoit pas le schéma** à la place du développeur

---

## Panorama

| Langage | ORM |
| --- | --- |
| Java | Hibernate, EclipseLink (norme JPA) |
| C# / .NET | Entity Framework Core |
| PHP | Doctrine, Eloquent |
| JavaScript / TypeScript | Prisma, TypeORM |
| Python | SQLAlchemy, Django ORM |

---

## Des questions ?

---

## Sources

- Martin Fowler, *Patterns of Enterprise Application Architecture* (2002) : Active Record, Data Mapper
- [Hibernate ORM](https://hibernate.org/orm/) : documentation
