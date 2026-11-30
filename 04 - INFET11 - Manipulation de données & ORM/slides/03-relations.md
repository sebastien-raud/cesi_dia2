---
title: Relations entre entités
---

# Relations entre entités

Du lien Java à la clé étrangère

---

## Un auteur écrit plusieurs livres

<v-switch>
  <template #0><img class="schema" src="./public/orm-relations-1.svg" alt="Author et Book se référencent des deux côtés"></template>
  <template #1><img class="schema" src="./public/orm-relations-2.svg" alt="La clé étrangère author_id dans la table books"></template>
</v-switch>

<!--
- Clic 1 : côté Java, deux classes qui se référencent.
- Clic 2 : côté base, une seule clé étrangère, `author_id` dans `books`.

Deux références Java, une seule colonne.
-->

---

## Le code

```java {all|1-6|8-12}
@Entity
public class Book {
    @ManyToOne(optional = false)
    @JoinColumn(name = "author_id")
    private Author author;
}

@Entity
public class Author {
    @OneToMany(mappedBy = "author")
    private List<Book> books = new ArrayList<>();
}
```

---

## Côté propriétaire, côté inverse

- `@ManyToOne` : le côté qui porte la **clé étrangère** (`author_id` dans `books`)
- `@OneToMany(mappedBy = "author")` : le côté **inverse**, il ne crée pas de colonne et renvoie au champ de l'autre classe

**Seul le côté propriétaire écrit en base**

<!-- Piège classique : ajouter le livre à la liste de l'auteur sans renseigner `book.setAuthor(author)` : rien n'est écrit. -->

---

## Garder les deux côtés cohérents

```java
public void addBook(Book book) {
    books.add(book);
    book.setAuthor(this);
}
```

- Une méthode d'ajout met à jour **les deux** côtés
- Sans elle, l'objet Java et la base racontent deux histoires

---

## La cascade

```java
@OneToMany(mappedBy = "author", cascade = CascadeType.ALL, orphanRemoval = true)
private List<Book> books = new ArrayList<>();
```

| Option | Effet |
| --- | --- |
| `cascade = ALL` | `persist`, `remove`... sur l'auteur s'applique à ses livres |
| `orphanRemoval = true` | un livre retiré de la liste est supprimé de la base |

**À réserver à la composition** : un livre n'existe pas sans son auteur

<!-- Pas de cascade entre objets indépendants : supprimer un client ne doit pas supprimer toutes ses factures sans réfléchir. -->

---

## Les autres relations

| Annotation | Exemple |
| --- | --- |
| `@OneToOne` | une personne et son passeport |
| `@ManyToMany` | un produit, plusieurs fournisseurs, et inversement |

- `@ManyToMany` passe par une **table de jointure** (`@JoinTable`)
- Un `Set` plutôt qu'une `List`

---

## Des questions ?

---

## Sources

- [Associations, guide Hibernate](https://docs.jboss.org/hibernate/orm/current/introduction/html_single/Hibernate_Introduction.html#associations)
