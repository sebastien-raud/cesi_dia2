---
title: Chargement des données
---

# Chargement des données

Lazy, eager et le piège du N+1

---

## Eager et lazy

| Mode | Comportement | Valeur par défaut |
| --- | --- | --- |
| Eager | La relation est chargée **en même temps** que l'entité | `@ManyToOne`, `@OneToOne` |
| Lazy | La relation est chargée **au premier accès** | `@OneToMany`, `@ManyToMany` |

---

## Le proxy

- En lazy, Hibernate place un **objet intermédiaire** (proxy) à la place de la relation
- Le premier appel (`author.getBooks().size()`) déclenche la requête
- Il faut donc une **connexion encore ouverte** à ce moment-là

---

## Une relation lazy lue trop tard

```java
em.close();
author.getBooks().size();   // plus de connexion : exception
```

- Accéder à une relation lazy **après** la fermeture de l'`EntityManager`
- Solutions : lire ce qu'il faut tant qu'il est ouvert, ou le demander dans la requête

<!-- On ne passe pas la relation en eager partout pour faire taire l'erreur : on charge ce dont on a besoin, là où on en a besoin. -->

---

## Le problème N+1

<v-switch>
  <template #0><img class="schema" src="/chargement-n-plus-un-1.svg" alt="1 requête pour les auteurs puis N requêtes pour leurs livres"></template>
  <template #1><img class="schema" src="/chargement-n-plus-un-2.svg" alt="Une seule requête avec jointure"></template>
</v-switch>

<!--
- Clic 1 : lister 100 auteurs et leurs livres, c'est 101 requêtes. Invisible dans le code Java, visible dans la console avec `show_sql`.
- Clic 2 : `JOIN FETCH` : une seule requête avec jointure.
-->

---

## Charger avec JOIN FETCH

```java
em.createQuery(
        "SELECT DISTINCT a FROM Author a JOIN FETCH a.books", Author.class)
  .getResultList();
```

- Une **seule requête** avec jointure
- Les livres arrivent avec leurs auteurs
- `DISTINCT` évite les doublons d'auteurs

---

## Repérer le problème

- Activer `hibernate.show_sql` et **compter** les requêtes
- Une requête qui se répète avec un paramètre qui change : N+1
- Se méfier d'une boucle qui appelle une relation lazy

---

## Des questions ?

---

## Sources

- [Stratégies de chargement, guide Hibernate](https://docs.jboss.org/hibernate/orm/current/introduction/html_single/Hibernate_Introduction.html#association-fetching)
