# TP5 : Requêtes sur les factures

## Contexte

> **De :** Ella Lavisse, comptable · **Objet :** Mon bilan de printemps
>
> Bonjour,
>
> Pour mon bilan, il me faut trois choses :
>
> * les factures d'un client donné, sans me taper la liste complète ;
> * le chiffre d'affaires de chaque client, du plus gros au plus petit ;
> * la liste des factures page par page : à l'écran, à partir de cent factures, ça devient pénible.
>
> Et un détail : la liste complète avec les lignes met un temps fou à s'afficher. Guy dit que « ça fait beaucoup de requêtes ». Je ne sais pas ce que ça veut dire, mais je veux que ça aille vite.
>
> Ella

Les factures sont enregistrées, avec leurs clients, leurs lignes et leur statut. Il s'agit maintenant de les **interroger** : requêtes JPQL paramétrées, agrégats, pagination, puis chasse au problème « N+1 ».

## Objectif

Écrire des requêtes JPQL paramétrées, avec agrégat et pagination, et corriger un N+1 constaté grâce au compteur de requêtes d'Hibernate.

## Prérequis

* TP4 terminé, ou son corrigé ;
* Séquences « Chargement des données » et « Requêtes personnalisées » ;
* Java 21 et Maven (voir le [README des TP](../README.md)).

## Ce qui est fourni

```text
01-depart/
  pom.xml                                         dépendances : Hibernate, SQLite, Hibernate Validator, Flyway
  src/main/resources/META-INF/persistence.xml    Hibernate en validate, statistiques activées (comptage des requêtes)
  src/main/resources/db/migration/               V1 et V2, inchangés depuis le TP4
  src/main/java/fr/cesi/invoicing/InvoiceRepository.java  quatre méthodes de recherche à compléter : étapes 1 à 4
  src/main/java/fr/cesi/invoicing/App.java        enregistre huit factures (une fois), appelle les quatre méthodes : rien à modifier
  (Invoice, InvoiceLine, Customer, CustomerRepository, InvoiceStatus : inchangés depuis le TP4)
```

Huit factures, trois clients :

| Facture | Client | Total |
| --- | --- | --- |
| `F-2026-001` | Atelier Dupont | 1280 |
| `F-2026-002` | Mairie de Saint-Rémy | 1760 |
| `F-2026-003` | Hôtel des Tilleuls | 5400 |
| `F-2026-004` | Atelier Dupont | 440 |
| `F-2026-005` | Mairie de Saint-Rémy | 1680 |
| `F-2026-006` | Hôtel des Tilleuls | 1030 |
| `F-2026-007` | Atelier Dupont | 900 |
| `F-2026-008` | Mairie de Saint-Rémy | 840 |

À la fin de `App`, un compteur donne le nombre de **requêtes SQL** envoyées pour afficher les factures avec leurs lignes (étape 4).

## Travail demandé

### Mise en route

1. Dans `01-depart/`, lancer :

   ```bash
   mvn -q compile exec:java
   ```

2. Le programme s'exécute sans erreur. Les trois premières parties sont vides (les méthodes ne sont pas écrites), et la partie 4 affiche les factures avec leurs lignes, suivies de :

   ```text
   Requêtes SQL envoyées : 12
   ```

   Douze requêtes pour afficher huit factures : c'est le problème de l'étape 4.

### Étape 1 : les factures d'un client

Écrire `findByCustomerName(name)` : les factures dont le client porte ce nom, triées par numéro. Le nom est un **paramètre** de la requête.

<details>
<summary>💡 Comment écrire le paramètre ?</summary>

Dans la requête JPQL, un paramètre nommé s'écrit avec deux-points (`:name`), et sa valeur s'affecte ensuite avec `setParameter`. On ne concatène jamais la valeur dans la chaîne : même règle que le `PreparedStatement` en JDBC, contre l'injection SQL.

```text
SELECT i FROM Invoice i WHERE i.customer.name = :name ORDER BY i.number
createQuery(requête, Invoice.class), setParameter("name", name), getResultList()
```

`i.customer.name` suit la relation Java : Hibernate fait la jointure tout seul.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [Paramètres](https://docs.jboss.org/hibernate/orm/current/querylanguage/html_single/Hibernate_Query_Language.html#query-parameters) (Hibernate Query Language) : paramètres nommés.
* [`Query.setParameter()`](https://jakarta.ee/specifications/persistence/3.2/apidocs/jakarta.persistence/jakarta/persistence/query#setParameter(java.lang.String,java.lang.Object)) (Jakarta Persistence) : affecter une valeur.

<details>
<summary>🆘 Toujours coincé ?</summary>

```java
// Étape 1 : les factures d'un client, par son nom. Un paramètre nommé, jamais de concaténation
public List<Invoice> findByCustomerName(String name) {
    try (EntityManager em = emf.createEntityManager()) {
        return em.createQuery(
                        "SELECT i FROM Invoice i WHERE i.customer.name = :name ORDER BY i.number", Invoice.class)
                .setParameter("name", name)
                .getResultList();
    }
}
```

</details>
</details>
</details>

### Étape 2 : le chiffre d'affaires par client

Écrire `revenueByCustomer()` : pour chaque client, le total de ses factures (somme de `quantité × prix unitaire` de toutes les lignes), du plus élevé au plus faible. Chaque résultat est un tableau `[nom du client, total]`.

<details>
<summary>💡 Un résultat qui n'est pas une entité</summary>

`SUM` et `GROUP BY` s'écrivent comme en SQL, mais sur les champs Java. Le résultat n'est plus une `Invoice` : on demande des tableaux d'objets (`Object[].class`).

```text
SELECT <nom du client>, SUM(<quantité> * <prix unitaire>)
FROM Invoice i JOIN i.lines l
GROUP BY <nom du client>
ORDER BY <la même somme> DESC
```

`JOIN i.lines l` joint les lignes de chaque facture ; `l.quantity` et `l.unitPrice` sont les champs de `InvoiceLine`.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [Agrégation et regroupement](https://docs.jboss.org/hibernate/orm/current/querylanguage/html_single/Hibernate_Query_Language.html#aggregate-functions) (Hibernate Query Language) : `SUM`, `COUNT`, `GROUP BY`.
* [Jointures](https://docs.jboss.org/hibernate/orm/current/querylanguage/html_single/Hibernate_Query_Language.html#joins) (Hibernate Query Language) : `JOIN` sur une relation.

<details>
<summary>🆘 Toujours coincé ?</summary>

```java
// Étape 2 : le chiffre d'affaires par client. Le résultat n'est plus une entité : un tableau [nom, total] par ligne
public List<Object[]> revenueByCustomer() {
    try (EntityManager em = emf.createEntityManager()) {
        return em.createQuery(
                        "SELECT i.customer.name, SUM(l.quantity * l.unitPrice) "
                                + "FROM Invoice i JOIN i.lines l "
                                + "GROUP BY i.customer.name "
                                + "ORDER BY SUM(l.quantity * l.unitPrice) DESC", Object[].class)
                .getResultList();
    }
}
```

</details>
</details>
</details>

### Étape 3 : une page de factures

Écrire `findPage(page, size)` : les factures triées par numéro, `size` par page ; la page 1 contient les premières. Dans la console, la requête SQL doit contenir `limit` et `offset`.

<details>
<summary>💡 Combien en sauter, combien en prendre ?</summary>

Deux réglages sur la requête : à partir de quel résultat (en comptant depuis 0), et combien de résultats au plus.

```text
setFirstResult : (page - 1) * size
setMaxResults : size
```

Sans `ORDER BY`, « la page 2 » n'a pas de sens : l'ordre n'est pas garanti.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`setFirstResult()` et `setMaxResults()`](https://jakarta.ee/specifications/persistence/3.2/apidocs/jakarta.persistence/jakarta/persistence/query#setMaxResults(int)) (Jakarta Persistence) : limiter les résultats.

<details>
<summary>🆘 Toujours coincé ?</summary>

```java
// Étape 3 : une page de factures (page 1 = les premières), triées par numéro
public List<Invoice> findPage(int page, int size) {
    try (EntityManager em = emf.createEntityManager()) {
        return em.createQuery("SELECT i FROM Invoice i ORDER BY i.number", Invoice.class)
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }
}
```

</details>
</details>
</details>

### Étape 4 : supprimer le N+1

`findAllWithLines()` fonctionne mais envoie **12 requêtes** : la requête principale, une requête par client (la relation `@ManyToOne` est chargée immédiatement) et une requête par facture pour ses lignes (relation `@OneToMany`, chargée à la demande). Réécrire la méthode pour que le compteur affiche `1`.

<details>
<summary>💡 Tout charger d'un coup</summary>

Dans la console, repérer les `select` répétés sur `customers` et sur `invoice_lines` : c'est le N+1. Le remède est de demander les relations **dans la requête**, avec une jointure qui les charge (`JOIN FETCH`), une par relation.

```text
SELECT DISTINCT i FROM Invoice i JOIN FETCH <client> JOIN FETCH <lignes> ORDER BY i.number
```

`DISTINCT` évite qu'une facture apparaisse une fois par ligne dans le résultat. Le code qui lisait les lignes une par une (`getLines().size()`) n'est plus nécessaire.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [Fetching](https://docs.jboss.org/hibernate/orm/current/introduction/html_single/Hibernate_Introduction.html#association-fetching) (guide Hibernate) : lazy, eager et `join fetch`.
* [`join fetch`](https://docs.jboss.org/hibernate/orm/current/querylanguage/html_single/Hibernate_Query_Language.html#join-fetch) (Hibernate Query Language) : charger une association avec la requête.

<details>
<summary>🆘 Toujours coincé ?</summary>

```java
// Étape 4 : toutes les factures avec leur client et leurs lignes, en une seule requête
public List<Invoice> findAllWithLines() {
    try (EntityManager em = emf.createEntityManager()) {
        return em.createQuery(
                        "SELECT DISTINCT i FROM Invoice i JOIN FETCH i.customer JOIN FETCH i.lines ORDER BY i.number",
                        Invoice.class)
                .getResultList();
    }
}
```

</details>
</details>
</details>

### Vérifications

1. Lancer `mvn -q compile exec:java` : la console ne contient plus qu'**un seul** `select` pour la partie 4, avec deux `join`.
2. Les lignes de résultat donnent :

   ```text
   >>> 1. Factures de Atelier Dupont :
       F-2026-001 du 2026-03-02 : Atelier Dupont [DRAFT]
       F-2026-004 du 2026-03-23 : Atelier Dupont [DRAFT]
       F-2026-007 du 2026-04-13 : Atelier Dupont [DRAFT]

   >>> 2. Chiffre d'affaires par client :
       Hôtel des Tilleuls : 6430
       Mairie de Saint-Rémy : 4280
       Atelier Dupont : 2620

   >>> 3. Factures, trois par page :
       page 1 :
         F-2026-001 ... F-2026-003
       page 2 :
         F-2026-004 ... F-2026-006
       page 3 :
         F-2026-007 ... F-2026-008

   >>> 4. Factures avec leurs lignes :
       F-2026-001 du 2026-03-02 : Atelier Dupont [DRAFT] : 2 ligne(s), total 1280
       ...
       Requêtes SQL envoyées : 1
   ```

3. Vérifier le chiffre d'affaires de la mairie à la main (1760 + 1680 + 840).

### Pour aller plus loin

1. Écrire `findBigInvoices(BigDecimal min)` : les factures dont le total dépasse `min` (`GROUP BY` sur la facture et `HAVING SUM(...) > :min`).
2. Dans `findPage`, remplacer `i.number` par un paramètre de tri choisi par l'appelant : pourquoi ne peut-on **pas** le passer avec `setParameter` ? (un paramètre représente une valeur, pas un nom de champ)
3. Écrire la même recherche de l'étape 1 en SQL natif (`em.createNativeQuery`), et noter ce qu'on perd.

## Points de vigilance

* **jamais de concaténation** dans une requête : `"... WHERE i.customer.name = '" + name + "'"` ouvre la porte à l'injection (un nom comme `x' OR '1'='1`) ; on utilise toujours `setParameter` ;
* **JPQL parle des classes** (`Invoice`, `i.customer.name`), pas des tables (`invoices`, `customers`) ;
* **`DISTINCT` avec `JOIN FETCH`** sur une collection : sans lui, la même facture est renvoyée autant de fois qu'elle a de lignes ;
* **pagination et `JOIN FETCH` d'une collection** : à ne pas combiner. Hibernate ne peut pas limiter les lignes SQL sans couper les collections : il charge **tout** et pagine **en mémoire** (le SQL envoyé ne contient alors aucun `limit`). La page se demande sur les factures seules ;
* **un `SELECT` d'agrégat** ne renvoie pas des entités : lire `row[0]`, `row[1]` et connaître leurs types ; ici les montants sortent sans décimales (SQLite) ;
* **`setFirstResult` compte depuis 0** : d'où `(page - 1) * size` ;
* **l'`ORDER BY` est obligatoire** pour une pagination stable ;
* **le compteur de requêtes** (`hibernate.generate_statistics`) est un outil de développement : on le désactive en production.

## Commandes utiles

```bash
mvn -q compile exec:java    # compiler et lancer le programme (dans 01-depart/ ou 02-corrige/)
rm invoicing.db             # repartir d'une base vide (Windows : supprimer le fichier dans l'explorateur)
```

## Résultat attendu

* les trois requêtes renvoient les bons résultats : trois factures pour Atelier Dupont, un classement `Hôtel des Tilleuls`, `Mairie de Saint-Rémy`, `Atelier Dupont`, trois pages de 3, 3 et 2 factures ;
* la liste des factures avec leurs lignes ne déclenche plus qu'une seule requête (le compteur passe de 12 à 1) ;
* aucune valeur de recherche n'est concaténée dans une requête.
