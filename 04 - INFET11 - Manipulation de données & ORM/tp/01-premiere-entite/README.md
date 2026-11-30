# TP1 : Première entité

## Contexte

> **De :** Guy Mauve, stagiaire · **Objet :** Le code des factures
>
> Bonjour,
>
> On m'a confié la maintenance de l'enregistrement des factures. J'ai ouvert le code : 80 lignes de JDBC pour ajouter une facture, autant pour la lire. Je n'ose plus y toucher.
>
> Il paraît qu'il existe plus simple, où l'on manipule directement des objets Java ? Si c'est vrai, je suis preneur.
>
> Guy

Le projet de L'Atelier du Meuble démarre ici. Une classe `Invoice` existe déjà (un simple objet Java) : vous en faites une **entité JPA** et vous réalisez le CRUD complet, sans écrire une ligne de SQL.

## Objectif

Transformer `Invoice` en entité JPA, puis créer, lire, modifier, lister et supprimer des factures, en lisant le SQL généré dans la console.

## Prérequis

* Séquences « Pourquoi un ORM ? » et « Première entité et CRUD » ;
* Java 21, Maven et VS Code (voir le [README des TP](../README.md)).

## Ce qui est fourni

```text
01-depart/
  pom.xml                                         dépendances : Hibernate, SQLite
  src/main/resources/META-INF/persistence.xml     unité de persistance "invoicing" : base SQLite, SQL affiché
  src/main/java/fr/cesi/invoicing/Invoice.java    la facture : étape 1, c'est ici que vous la transformez en entité
  src/main/java/fr/cesi/invoicing/App.java        le programme principal : étapes 2 à 6, des TODO à remplacer
```

`persistence.xml` est fourni et déjà complet : base SQLite dans le fichier `invoicing.db`, tables recréées à chaque lancement, SQL affiché dans la console. Vous n'avez pas à le modifier.

La facture :

| Champ | Type | Contrainte |
| --- | --- | --- |
| `id` | `Integer` | clé primaire, produite par la base |
| `number` | `String` | obligatoire, unique, 20 caractères au plus (ex. `F-2026-001`) |
| `date` | `LocalDate` | obligatoire |
| `client` | `String` | obligatoire, 100 caractères au plus |

## Travail demandé

### Mise en route

1. Dans `01-depart/`, lancer :

   ```bash
   mvn -q compile exec:java
   ```

   Le premier lancement télécharge les dépendances (une minute environ).
2. Le programme s'exécute sans erreur et affiche des `...` à la place des factures : aucune table n'est créée, aucun SQL n'apparaît, c'est normal. `Invoice` n'est pas encore une entité.

### Étape 1 : déclarer l'entité

Dans `Invoice.java`, annoter la classe et ses champs pour qu'elle corresponde à une table `invoices` :

* la classe est une entité, mappée sur la table `invoices` ;
* `id` est la clé primaire, valeur générée par la base (`IDENTITY`) ;
* `number`, `date` et `client` sont obligatoires, `number` est unique, avec les longueurs du tableau ci-dessus.

Relancer : la console affiche maintenant le `create table invoices (...)`. Lire la requête : chaque contrainte annotée y figure.

<details>
<summary>💡 Quelles annotations ?</summary>

Cinq annotations de `jakarta.persistence` suffisent : deux sur la classe, deux sur le champ `id`, et une sur chacun des autres champs :

```text
classe : @Entity, @Table(name = ...)
id : @Id, @GeneratedValue(strategy = ...)
autres champs : @Column(nullable = ..., unique = ..., length = ...)
```

Le constructeur sans argument existe déjà (`protected`) : JPA en a besoin pour recréer les objets lus en base.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [Entity classes](https://docs.jboss.org/hibernate/orm/current/introduction/html_single/Hibernate_Introduction.html#entities) (guide Hibernate) : ce qu'est une entité et ses règles.
* [Mapping annotations](https://docs.jboss.org/hibernate/orm/current/introduction/html_single/Hibernate_Introduction.html#basic-attribute-mappings) (guide Hibernate) : `@Column` et ses attributs.
* [Identifier generation](https://docs.jboss.org/hibernate/orm/current/introduction/html_single/Hibernate_Introduction.html#generated-identifiers) (guide Hibernate) : `@GeneratedValue` et les stratégies.

<details>
<summary>🆘 Toujours coincé ?</summary>

```java
// Une facture de L'Atelier du Meuble : la classe correspond à la table invoices
@Entity
@Table(name = "invoices")
public class Invoice {

    // Clé primaire technique, valeur produite par la base ; le numéro de facture reste une clé métier
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 20)
    private String number;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false, length = 100)
    private String client;

    // ... constructeurs, getters et toString inchangés
}
```

</details>
</details>
</details>

### Étape 2 : créer trois factures

Dans `App.java`, dans la première transaction, enregistrer trois factures avec `persist` :

| Numéro | Date | Client |
| --- | --- | --- |
| `F-2026-001` | 2026-03-02 | Atelier Dupont |
| `F-2026-002` | 2026-03-09 | Mairie de Saint-Rémy |
| `F-2026-003` | 2026-03-16 | Hôtel des Tilleuls |

Conserver l'`id` de la première facture dans la variable `id` : les étapes suivantes en ont besoin. Remplacer le `...` du message par la facture enregistrée.

<details>
<summary>💡 Quand l'id est-il connu ?</summary>

`persist` met l'objet sous la surveillance de l'`EntityManager`, mais l'`INSERT` part au `commit`. C'est à ce moment que la base attribue l'`id` et que Hibernate le recopie dans l'objet.

```text
créer les trois objets Invoice
les passer à persist (l'un après l'autre)
(commit déjà écrit dans le squelette)
lire l'id de la première facture, après le commit
```

Dans la console, chaque `insert` est suivi d'un `select last_insert_rowid()` : c'est ainsi que Hibernate récupère l'`id` choisi par SQLite.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`EntityManager.persist()`](https://jakarta.ee/specifications/persistence/3.2/apidocs/jakarta.persistence/jakarta/persistence/entitymanager#persist(java.lang.Object)) (Jakarta Persistence) : rendre un objet persistant.
* [`LocalDate.of()`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/LocalDate.html#of(int,int,int)) (JDK) : construire une date.

<details>
<summary>🆘 Toujours coincé ?</summary>

```java
// Étape 2 : créer trois factures
Integer id;
try (EntityManager em = emf.createEntityManager()) {
    em.getTransaction().begin();
    Invoice first = new Invoice("F-2026-001", LocalDate.of(2026, 3, 2), "Atelier Dupont");
    em.persist(first);
    em.persist(new Invoice("F-2026-002", LocalDate.of(2026, 3, 9), "Mairie de Saint-Rémy"));
    em.persist(new Invoice("F-2026-003", LocalDate.of(2026, 3, 16), "Hôtel des Tilleuls"));
    em.getTransaction().commit();
    // L'id est renseigné par la base au moment du commit
    id = first.getId();
    System.out.println("\n>>> Enregistré : " + first + " (id " + id + ")\n");
}
```

`Integer id = null;` du squelette peut devenir `Integer id;` : la variable est affectée dans le bloc.

</details>
</details>
</details>

### Étape 3 : lire une facture par son id

Dans un nouvel `EntityManager`, relire la première facture avec `find` et l'afficher à la place du `...`.

<details>
<summary>💡 find ou requête ?</summary>

Quand on connaît la clé primaire, `find` suffit : pas de requête à écrire. Il prend la **classe** de l'entité et l'**id**.

```text
demander à l'EntityManager l'Invoice dont l'id est id
l'afficher
```

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`EntityManager.find()`](https://jakarta.ee/specifications/persistence/3.2/apidocs/jakarta.persistence/jakarta/persistence/entitymanager#find(java.lang.Class,java.lang.Object)) (Jakarta Persistence) : lire par clé primaire ; renvoie `null` si l'id n'existe pas.

<details>
<summary>🆘 Toujours coincé ?</summary>

```java
// Étape 3 : lire une facture par son id
try (EntityManager em = emf.createEntityManager()) {
    Invoice invoice = em.find(Invoice.class, id);
    System.out.println("\n>>> Relu : " + invoice + "\n");
}
```

</details>
</details>
</details>

### Étape 4 : modifier le client

Dans une transaction, relire la première facture et changer son client en `Atelier Dupont SARL` avec `setClient`. **Ne pas appeler `persist` ni aucune autre méthode** : observer dans la console si un `update` part, et quand.

<details>
<summary>💡 Où est l'UPDATE ?</summary>

Une entité lue par `find` est **gérée** : l'`EntityManager` mémorise son état à la lecture et le compare au `commit`. Si un champ a changé, il émet l'`UPDATE` tout seul.

```text
ouvrir la transaction (déjà fait)
relire la facture par son id
changer son client avec le setter
(commit déjà écrit : c'est lui qui déclenche l'UPDATE)
```

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [Persistence context](https://docs.jboss.org/hibernate/orm/current/introduction/html_single/Hibernate_Introduction.html#persistence-contexts) (guide Hibernate) : entités gérées et détection des modifications (« dirty checking »).

<details>
<summary>🆘 Toujours coincé ?</summary>

```java
// Étape 4 : modifier le client, aucun appel explicite : l'UPDATE part au commit
try (EntityManager em = emf.createEntityManager()) {
    em.getTransaction().begin();
    Invoice invoice = em.find(Invoice.class, id);
    invoice.setClient("Atelier Dupont SARL");
    em.getTransaction().commit();
}
```

</details>
</details>
</details>

### Étape 5 : lister les factures

Remplacer `List.of()` par une requête **JPQL** qui renvoie toutes les factures triées par numéro. La modification de l'étape 4 doit apparaître dans la liste.

<details>
<summary>💡 JPQL : sur quoi porte la requête ?</summary>

Le JPQL ressemble à du SQL, mais il s'écrit sur la **classe** `Invoice` et ses **champs**, pas sur la table `invoices` et ses colonnes.

```text
SELECT i FROM <classe> i ORDER BY i.<champ>
createQuery(requête, Invoice.class), puis getResultList()
```

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [Query language (HQL/JPQL)](https://docs.jboss.org/hibernate/orm/current/querylanguage/html_single/Hibernate_Query_Language.html#select-clause) (Hibernate) : `SELECT`, `FROM`, `ORDER BY`.
* [`EntityManager.createQuery()`](https://jakarta.ee/specifications/persistence/3.2/apidocs/jakarta.persistence/jakarta/persistence/entitymanager#createQuery(java.lang.String,java.lang.Class)) (Jakarta Persistence) : une requête typée.

<details>
<summary>🆘 Toujours coincé ?</summary>

```java
// Étape 5 : lister, une recherche, donc une requête JPQL (sur la classe Invoice, pas sur la table invoices)
try (EntityManager em = emf.createEntityManager()) {
    List<Invoice> invoices = em
            .createQuery("SELECT i FROM Invoice i ORDER BY i.number", Invoice.class)
            .getResultList();
    System.out.println("\n>>> Factures triées par numéro :");
    invoices.forEach(i -> System.out.println("    " + i));
    System.out.println();
}
```

</details>
</details>
</details>

### Étape 6 : supprimer une facture

Supprimer la première facture avec `remove`, puis afficher son numéro à la place du `...`.

<details>
<summary>💡 Remove : quelle condition ?</summary>

`remove` n'accepte qu'une entité **gérée par cet `EntityManager`**. Un objet créé à la main avec `new`, ou lu par un autre `EntityManager` (déjà fermé), est refusé.

```text
relire la facture par son id, dans cet EntityManager
la passer à remove
(commit déjà écrit)
```

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`EntityManager.remove()`](https://jakarta.ee/specifications/persistence/3.2/apidocs/jakarta.persistence/jakarta/persistence/entitymanager#remove(java.lang.Object)) (Jakarta Persistence) : supprimer une entité gérée.

<details>
<summary>🆘 Toujours coincé ?</summary>

```java
// Étape 6 : supprimer, l'entité doit être gérée, donc relue dans cet EntityManager
try (EntityManager em = emf.createEntityManager()) {
    em.getTransaction().begin();
    Invoice invoice = em.find(Invoice.class, id);
    em.remove(invoice);
    em.getTransaction().commit();
    System.out.println("\n>>> Supprimé : " + invoice.getNumber() + "\n");
}
```

</details>
</details>
</details>

### Vérifications

1. Lancer `mvn -q compile exec:java` : la console affiche, dans l'ordre, le `create table`, trois `insert`, un `select ... where id=?`, un deuxième `select` suivi d'un `update`, le `select ... order by`, puis un `select` et un `delete`.
2. Les lignes `>>>` donnent ce résultat :

   ```text
   >>> Enregistré : F-2026-001 du 2026-03-02 : Atelier Dupont (id 1)

   >>> Relu : F-2026-001 du 2026-03-02 : Atelier Dupont

   >>> Factures triées par numéro :
       F-2026-001 du 2026-03-02 : Atelier Dupont SARL
       F-2026-002 du 2026-03-09 : Mairie de Saint-Rémy
       F-2026-003 du 2026-03-16 : Hôtel des Tilleuls

   >>> Supprimé : F-2026-001
   ```

3. Compter : combien de lignes Java pour l'ensemble du CRUD ? Comparer avec les 80 lignes de JDBC de Guy.

### Pour aller plus loin

1. Chercher une facture par son numéro avec une requête JPQL paramétrée (`WHERE i.number = :number`, puis `setParameter`, puis `getSingleResult`). Pourquoi `find` ne convient-il plus ?
2. Provoquer la contrainte d'unicité : enregistrer deux factures de même numéro et lire l'erreur. Quelle partie du message permet d'identifier le champ en cause ?

## Points de vigilance

* **`Integer` et non `int`** pour `id` : tant que l'objet n'est pas enregistré, l'id vaut `null` (et non `0`), ce qui permet de distinguer une facture nouvelle d'une facture connue ;
* **`remove` sur une entité non gérée** est refusé : relire l'objet dans l'`EntityManager` courant, sinon

  ```text
  java.lang.IllegalArgumentException : org.hibernate.DetachedObjectException: Given entity is not associated with the persistence context
  ```

* **numéro en double** : l'erreur vient de la base, pas de Java :

  ```text
  org.hibernate.exception.GenericJDBCException : could not execute statement [[SQLITE_CONSTRAINT_UNIQUE] A UNIQUE constraint failed (UNIQUE constraint failed: invoices.number)] [insert into invoices (client,date,number) values (?,?,?)]
  ```

* **`hbm2ddl.auto=create`** : les tables sont supprimées et recréées à chaque lancement, les données ne survivent pas entre deux exécutions. C'est voulu pour le TP, pas pour une vraie application (voir la séquence sur Flyway) ;
* **la date dans SQLite** : `LocalDate` est stockée comme un nombre (millisecondes depuis 1970) ; ouvrir `invoicing.db` avec un outil externe affiche un entier, pas `2026-03-02`. Hibernate, lui, relit bien une `LocalDate` ;
* **JPQL** s'écrit sur les classes et les champs Java (`Invoice`, `i.number`), pas sur les tables et colonnes ;
* **`persistence.xml`** : le nom de l'unité (`invoicing`) doit être identique dans le fichier et dans `Persistence.createEntityManagerFactory("invoicing")`.

## Commandes utiles

```bash
mvn -q compile exec:java    # compiler et lancer le programme (dans 01-depart/ ou 02-corrige/)
mvn -q compile              # seulement vérifier que ça compile
rm invoicing.db             # repartir d'une base vide (inutile : les tables sont recréées)
```

## Résultat attendu

* `Invoice` est une entité annotée ; le `create table invoices` apparaît dans la console au démarrage ;
* trois factures sont enregistrées, la première est relue par son id, son client est modifié sans appel explicite (un `update` part au `commit`), la liste triée par numéro est affichée avec la modification, puis la première facture est supprimée ;
* aucune ligne de SQL n'est écrite dans le code : tout le SQL de la console est produit par Hibernate.
