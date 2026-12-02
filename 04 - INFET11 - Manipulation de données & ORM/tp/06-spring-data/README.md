# TP6 : Spring Data

## Contexte

> **De :** Guy Mauve, développeur · **Objet :** On refait la même chose en dix fois moins de code
>
> Salut,
>
> J'ai montré à Ella ce que tu as écrit au TP5. Elle est contente du résultat, mais mon collègue a regardé le code et il a ri : « Quatre méthodes de repository avec `try`, `createQuery`, `setParameter`... chez nous on écrit une interface de cinq lignes. »
>
> Je te propose de reprendre les mêmes requêtes avec **Spring Data JPA** : mêmes factures, mêmes résultats, beaucoup moins de code à écrire.
>
> Guy

## Objectif

Reprendre les recherches du TP5 avec Spring Data JPA : méthode dérivée, `@Query`, pagination fournie, et `JOIN FETCH` contre le N+1.

## Prérequis

* TP5 terminé, ou son corrigé ;
* Séquence « Spring Data JPA » ;
* Java 21 et Maven (voir le [README des TP](../README.md)).

## Ce qui est fourni

```text
01-depart/
  pom.xml                                            parent Spring Boot, starters data-jpa, validation et flyway, SQLite
  src/main/resources/application.properties          connexion SQLite, Hibernate en validate, statistiques, SQL affiché
  src/main/resources/db/migration/                   V1 et V2, inchangés depuis le TP4
  src/main/java/fr/cesi/invoicing/InvoiceRepository.java   interface vide à compléter : étapes 2, 3 et 5
  src/main/java/fr/cesi/invoicing/InvoicingApplication.java  enregistre huit factures (une fois), appelle le repository : TODO aux étapes 2 à 5
  (Invoice, InvoiceLine, Customer, CustomerRepository, InvoiceStatus : entités inchangées, CustomerRepository est déjà une interface)
```

Les données sont celles du TP5 : huit factures, trois clients.

Il n'y a plus de `persistence.xml`, plus de `EntityManagerFactory` à gérer, plus de `try (EntityManager ...)` : Spring Boot lit `application.properties`, lance Flyway puis Hibernate, et fournit les repositories.

## Travail demandé

### Mise en route

1. Dans `01-depart/`, lancer :

   ```bash
   mvn -q spring-boot:run
   ```

   Le premier lancement télécharge Spring Boot : quelques minutes.

2. Le programme s'exécute sans erreur. La partie 1 est complète (`count()` et `findAll()` viennent de `JpaRepository`, sans une ligne écrite), les parties 2 à 5 sont vides, et la fin affiche `Requêtes SQL envoyées : 0`.

### Étape 1 : lire ce qui est déjà là

`InvoiceRepository` ne contient aucune méthode, et pourtant `invoices.count()` et `invoices.findAll()` fonctionnent. Repérer dans la console les `select` envoyés par la partie 1, et dire d'où vient chaque méthode (indice : ce que l'interface étend).

### Étape 2 : une méthode dérivée

Dans `InvoiceRepository`, déclarer (sans code) une méthode qui renvoie les factures d'un client par son nom, triées par numéro, puis l'appeler dans la partie 2 de l'application.

<details>
<summary>💡 Le nom de la méthode est la requête</summary>

Spring lit le nom de la méthode et en déduit la requête : `findBy` + un champ, éventuellement suivi de `OrderBy` + un autre champ. Un chemin dans une relation s'écrit en collant les noms, avec une majuscule à chaque mot.

```text
findBy <client> <nom> OrderBy <numéro>    ->    une méthode qui reçoit le nom en paramètre
```

Les noms de champs sont ceux de la classe Java (`customer`, `name`, `number`), pas ceux des colonnes.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [Query methods](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html) (Spring Data JPA) : construction des requêtes à partir du nom de la méthode.

<details>
<summary>🆘 Toujours coincé ?</summary>

Dans `InvoiceRepository` :

```java
// Étape 2 : méthode dérivée, Spring lit le nom de la méthode et en déduit la requête
List<Invoice> findByCustomerNameOrderByNumber(String name);
```

Dans la partie 2 de l'application :

```java
invoices.findByCustomerNameOrderByNumber("Atelier Dupont").forEach(i -> System.out.println("    " + i));
```

</details>
</details>
</details>

### Étape 3 : une requête écrite à la main

Le nom d'une méthode dérivée devient illisible dès que la requête se complique. Ajouter `revenueByCustomer()` avec **le JPQL du TP5** (chiffre d'affaires par client), puis l'afficher dans la partie 3 sous la forme `nom : total`.

<details>
<summary>💡 Le JPQL se met dans une annotation</summary>

Le nom de la méthode n'a plus d'importance : l'annotation `@Query` porte la requête, que l'on recopie du TP5. Le résultat reste une liste de tableaux (`List<Object[]>`).

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [Using `@Query`](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html#jpa.query-methods.at-query) (Spring Data JPA) : une requête JPQL sur une méthode du repository.

<details>
<summary>🆘 Toujours coincé ?</summary>

Dans `InvoiceRepository` (ajouter `import org.springframework.data.jpa.repository.Query;`) :

```java
// Étape 3 : le JPQL du TP5, quand le nom de la méthode deviendrait illisible
@Query("SELECT i.customer.name, SUM(l.quantity * l.unitPrice) "
        + "FROM Invoice i JOIN i.lines l "
        + "GROUP BY i.customer.name "
        + "ORDER BY SUM(l.quantity * l.unitPrice) DESC")
List<Object[]> revenueByCustomer();
```

Dans la partie 3 de l'application :

```java
invoices.revenueByCustomer().forEach(row -> System.out.println("    " + row[0] + " : " + row[1]));
```

</details>
</details>
</details>

### Étape 4 : la pagination, déjà fournie

Rien à écrire dans le repository : `JpaRepository` sait déjà paginer. Dans la partie 4, demander la **page 2**, de trois factures, triées par numéro, afficher ses factures, puis `page 2 sur 3, 8 factures en tout`.

<details>
<summary>💡 Un objet décrit la page demandée</summary>

`findAll` accepte un objet qui décrit la page voulue (numéro, taille, tri) et renvoie un objet qui contient les factures **et** les totaux. Attention : ici le numéro de page **commence à 0**.

```text
PageRequest.of(<numéro de page>, <taille>, Sort.by("<champ>"))
Page : getNumber(), getTotalPages(), getTotalElements(), et on peut le parcourir comme une liste
```

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [Paging, iterating large results, sorting](https://docs.spring.io/spring-data/jpa/reference/repositories/query-methods-details.html#repositories.special-parameters) (Spring Data) : `Pageable`, `Page`, `Sort`.

<details>
<summary>🆘 Toujours coincé ?</summary>

Ajouter les imports `org.springframework.data.domain.Page`, `PageRequest` et `Sort`, puis :

```java
Page<Invoice> page = invoices.findAll(PageRequest.of(1, 3, Sort.by("number")));
page.forEach(i -> System.out.println("    " + i));
System.out.println("    page " + (page.getNumber() + 1) + " sur " + page.getTotalPages()
        + ", " + page.getTotalElements() + " factures en tout");
```

</details>
</details>
</details>

### Étape 5 : le N+1, version Spring Data

Dans la partie 5, afficher chaque facture avec son nombre de lignes et son total (`facture : N ligne(s), total T`). Écrire `findAllWithLines()` pour que le compteur affiche `Requêtes SQL envoyées : 1`.

<details>
<summary>💡 Même remède qu'au TP5</summary>

Le problème et la solution sont les mêmes : demander le client et les lignes **dans la requête**, avec `JOIN FETCH`. Seul l'emballage change : c'est `@Query` qui porte le JPQL.

```text
@Query("SELECT DISTINCT i FROM Invoice i JOIN FETCH <client> JOIN FETCH <lignes> ORDER BY i.number")
```

Pour constater le N+1, essayer d'abord avec `invoices.findAll()` à la place : le compteur affiche plusieurs requêtes.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`@Query`](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html#jpa.query-methods.at-query) (Spring Data JPA) : même annotation qu'à l'étape 3.
* [`join fetch`](https://docs.jboss.org/hibernate/orm/current/querylanguage/html_single/Hibernate_Query_Language.html#join-fetch) (Hibernate Query Language) : charger une association avec la requête.

<details>
<summary>🆘 Toujours coincé ?</summary>

Dans `InvoiceRepository` :

```java
// Étape 5 : toutes les factures avec leur client et leurs lignes, en une seule requête
@Query("SELECT DISTINCT i FROM Invoice i JOIN FETCH i.customer JOIN FETCH i.lines ORDER BY i.number")
List<Invoice> findAllWithLines();
```

Dans la partie 5 de l'application :

```java
for (Invoice invoice : invoices.findAllWithLines()) {
    System.out.println("    " + invoice + " : " + invoice.getLines().size() + " ligne(s), total " + invoice.getTotal());
}
```

</details>
</details>
</details>

### Vérifications

1. Lancer `mvn -q spring-boot:run`. Les parties donnent :

   ```text
   >>> 2. Méthode dérivée : factures de Atelier Dupont
       F-2026-001 du 2026-03-02 : Atelier Dupont [DRAFT]
       F-2026-004 du 2026-03-23 : Atelier Dupont [DRAFT]
       F-2026-007 du 2026-04-13 : Atelier Dupont [DRAFT]

   >>> 3. @Query : chiffre d'affaires par client
       Hôtel des Tilleuls : 6430
       Mairie de Saint-Rémy : 4280
       Atelier Dupont : 2620

   >>> 4. Pagination : page 2, trois factures par page, triées par numéro
       F-2026-004 du 2026-03-23 : Atelier Dupont [DRAFT]
       F-2026-005 du 2026-03-30 : Mairie de Saint-Rémy [DRAFT]
       F-2026-006 du 2026-04-06 : Hôtel des Tilleuls [DRAFT]
       page 2 sur 3, 8 factures en tout

   >>> 5. Factures avec leurs lignes (JOIN FETCH)
       F-2026-001 du 2026-03-02 : Atelier Dupont [DRAFT] : 2 ligne(s), total 1280
       ...
       Requêtes SQL envoyées : 1
   ```

2. Les résultats sont ceux du TP5 : comparer.
3. Dans la console, repérer pour la partie 4 le `limit` et `offset` du SQL, et un deuxième `select count` : c'est ce qui permet d'afficher « sur 3 pages ».

### Pour aller plus loin

1. Ajouter `findByStatus(InvoiceStatus status)` et vérifier que Spring comprend le nom sans aide.
2. Ajouter `countByCustomerName(String name)` : le préfixe `countBy` suffit.
3. Remplacer le JPQL de l'étape 3 par un nom de méthode dérivée : pourquoi n'y arrive-t-on pas ? (un agrégat sur les lignes n'est pas exprimable dans un nom de méthode)

## Points de vigilance

* **une faute de frappe dans le nom d'une méthode dérivée empêche le démarrage** : avec `findByClientName`, l'application s'arrête avec `No property 'clientName' found for type 'Invoice'` (`Cannot create query for method [InvoiceRepository.findByClientName(java.lang.String)]`). Ce n'est pas un défaut : l'erreur apparaît tout de suite, pas en production ;
* **les noms viennent des classes Java**, pas des colonnes : `CustomerName`, pas `customer_name` ;
* **`LazyInitializationException`** : un `findAll()` suivi d'un `getLines()` échoue avec `Cannot lazily initialize collection of role 'fr.cesi.invoicing.Invoice.lines' with key '1' (no session)`. La session se referme à la fin de la méthode du repository : les lignes doivent être chargées **dans la requête** (`JOIN FETCH`) ;
* **la pagination de Spring Data commence à 0** (`PageRequest.of(0, ...)` est la première page), contrairement à `findPage(1, ...)` du TP5 ;
* **le retour `Page`** déclenche une requête de comptage de plus qu'une simple `List` : on n'en veut que si l'on affiche le nombre de pages ;
* **un `@Query` avec `JOIN FETCH` d'une collection ne se combine pas avec une pagination** (même limite qu'au TP5) ;
* **aucune propriété SQL ou Hibernate dans le code** : tout est dans `application.properties`, et `ddl-auto=validate` garde Flyway seul maître du schéma.

## Commandes utiles

```bash
mvn -q spring-boot:run    # compiler et lancer l'application (dans 01-depart/ ou 02-corrige/)
rm invoicing.db           # repartir d'une base vide (Windows : supprimer le fichier dans l'explorateur)
```

## Résultat attendu

* les parties 2 à 5 donnent les mêmes résultats qu'au TP5 : trois factures pour Atelier Dupont, le même classement du chiffre d'affaires, la page 2 sur 3 de huit factures ;
* `InvoiceRepository` tient en une interface de quelques lignes, sans `EntityManager` ni `try` ;
* le compteur de la partie 5 affiche `1`.
