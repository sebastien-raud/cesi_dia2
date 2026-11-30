# TP2 : Les lignes de facture

## Contexte

> **De :** Ella Lavisse, comptable · **Objet :** Des factures sans lignes ?
>
> Bonjour,
>
> Guy m'a montré l'enregistrement des factures : c'est plus lisible, je le reconnais. Mais une facture sans ses lignes, ça ne vaut rien. Je ne peux pas envoyer à la Mairie de Saint-Rémy un document qui dit « 1760 € » sans dire pour quoi.
>
> Il me faut les lignes (désignation, quantité, prix unitaire) et le total, enregistrés avec la facture et relus avec elle. Et si on supprime la facture, les lignes doivent partir aussi.
>
> Ella

Le projet reprend le corrigé du TP1. La facture sait déjà calculer son total à partir de ses lignes ; il reste à les rendre persistantes et à ranger l'accès aux factures dans une classe dédiée, `InvoiceRepository`.

## Objectif

Relier `InvoiceLine` à `Invoice` (relation un-à-plusieurs), enregistrer une facture avec ses lignes en un seul `persist`, et réécrire `InvoiceRepository` en JPA.

## Prérequis

* TP1 terminé, ou son corrigé ;
* Séquence « Relations entre entités » ;
* Java 21 et Maven (voir le [README des TP](../README.md)).

## Ce qui est fourni

```text
01-depart/
  pom.xml                                         dépendances : Hibernate, SQLite
  src/main/resources/META-INF/persistence.xml     unité de persistance "invoicing" : étape 1
  src/main/java/fr/cesi/invoicing/Invoice.java    la facture du TP1, avec lines, addLine() et getTotal() : étape 2
  src/main/java/fr/cesi/invoicing/InvoiceLine.java  la ligne : un simple objet Java, étapes 1 et 2
  src/main/java/fr/cesi/invoicing/InvoiceRepository.java  save, findById, findAll, deleteById à écrire : étape 3
  src/main/java/fr/cesi/invoicing/App.java        enregistre trois factures et les relit : rien à modifier
```

Les lignes de chaque facture :

| Facture | Lignes |
| --- | --- |
| `F-2026-001` | 1 × Table en chêne 180 cm à 890,00 ; 6 × Chaise empilable à 65,00 |
| `F-2026-002` | 4 × Banc de square à 420,00 ; 1 × Livraison à 80,00 |
| `F-2026-003` | 10 × Lit 160 cm à 540,00 |

Une ligne :

| Champ | Type | Contrainte |
| --- | --- | --- |
| `id` | `Integer` | clé primaire, produite par la base |
| `invoice` | `Invoice` | obligatoire : la clé étrangère `invoice_id` |
| `description` | `String` | obligatoire, 200 caractères au plus |
| `quantity` | `int` | obligatoire |
| `unitPrice` | `BigDecimal` | obligatoire, colonne `unit_price`, 10 chiffres dont 2 décimales |

## Travail demandé

### Mise en route

1. Dans `01-depart/`, lancer :

   ```bash
   mvn -q compile exec:java
   ```

2. Le programme s'exécute sans erreur, mais n'affiche rien d'utile : `(id null)`, `(facture introuvable)`, `0 factures`. Le repository est vide et le champ `lines` de `Invoice` est marqué `@Transient` : Hibernate l'ignore.

### Étape 1 : la ligne devient une entité

Dans `InvoiceLine.java`, annoter la classe et ses champs (sauf `invoice`, à l'étape 2) comme au TP1 : table `invoice_lines`, clé primaire générée, colonnes obligatoires avec leurs longueurs, `unitPrice` dans la colonne `unit_price`.

Déclarer ensuite la classe dans `persistence.xml`, à côté d'`Invoice`.

<details>
<summary>💡 Quoi annoter, et où déclarer ?</summary>

Les annotations sont celles du TP1. Seule nouveauté : un nom de colonne et une précision pour l'argent.

```text
classe : @Entity, @Table(name = ...)
id : @Id, @GeneratedValue(strategy = ...)
description, quantity, unitPrice : @Column(nullable = ..., ...)
unitPrice : name = "unit_price", precision = 10, scale = 2
```

Le fichier `persistence.xml` liste les entités : une ligne `<class>` par classe.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [Mapping annotations](https://docs.jboss.org/hibernate/orm/current/introduction/html_single/Hibernate_Introduction.html#basic-attribute-mappings) (guide Hibernate) : `@Column`, dont `name`, `precision` et `scale`.
* [`BigDecimal`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/math/BigDecimal.html) (JDK) : pourquoi on ne représente pas l'argent avec un `double`.

<details>
<summary>🆘 Toujours coincé ?</summary>

```java
@Entity
@Table(name = "invoice_lines")
public class InvoiceLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // (le champ invoice est traité à l'étape 2)
    private Invoice invoice;

    @Column(nullable = false, length = 200)
    private String description;

    @Column(nullable = false)
    private int quantity;

    // BigDecimal pour l'argent : jamais de double
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    // ...
}
```

Dans `persistence.xml` :

```xml
<class>fr.cesi.invoicing.Invoice</class>
<class>fr.cesi.invoicing.InvoiceLine</class>
```

Le programme ne démarre pas tant que l'étape 2 n'est pas faite : `invoice` est un champ de type entité, il faut dire à Hibernate comment le relier.

</details>
</details>
</details>

### Étape 2 : la relation facture / lignes

Une facture a plusieurs lignes ; une ligne appartient à une seule facture. La clé étrangère `invoice_id` se trouve dans `invoice_lines`.

* dans `InvoiceLine` : le champ `invoice` est le côté qui **porte** la clé étrangère (colonne `invoice_id`, obligatoire) ;
* dans `Invoice` : remplacer `@Transient` par le côté **inverse**, qui renvoie au champ `invoice` de la ligne ; enregistrer ou supprimer la facture doit enregistrer ou supprimer ses lignes, et une ligne retirée de la liste doit être supprimée de la base.

Relancer : le `create table invoice_lines` contient la colonne `invoice_id`.

<details>
<summary>💡 Quel côté porte la clé étrangère ?</summary>

La clé étrangère est toujours du côté « plusieurs » : une ligne connaît sa facture, pas l'inverse. Ce côté est le **propriétaire** de la relation.

```text
InvoiceLine.invoice : @ManyToOne (optional = false) + @JoinColumn(name = ...)
Invoice.lines : @OneToMany(mappedBy = <nom du champ dans InvoiceLine>, cascade = ..., orphanRemoval = ...)
```

`mappedBy` dit : « la relation est décrite de l'autre côté, ne crée pas de colonne ici ».

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [Associations](https://docs.jboss.org/hibernate/orm/current/introduction/html_single/Hibernate_Introduction.html#associations) (guide Hibernate) : `@ManyToOne`, `@OneToMany`, `mappedBy`.
* [`CascadeType`](https://jakarta.ee/specifications/persistence/3.2/apidocs/jakarta.persistence/jakarta/persistence/cascadetype) (Jakarta Persistence) : les opérations qui se propagent.

<details>
<summary>🆘 Toujours coincé ?</summary>

Dans `InvoiceLine` :

```java
// Côté propriétaire de la relation : c'est lui qui porte la clé étrangère invoice_id
@ManyToOne(optional = false)
@JoinColumn(name = "invoice_id")
private Invoice invoice;
```

Dans `Invoice` :

```java
// Côté inverse : pas de colonne ici, la clé étrangère est dans invoice_lines (champ invoice de InvoiceLine)
// Cascade : enregistrer ou supprimer la facture fait de même pour ses lignes ; orphanRemoval : une ligne retirée de la liste est supprimée
@OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
private List<InvoiceLine> lines = new ArrayList<>();
```

L'import `jakarta.persistence.Transient` de `Invoice` n'est plus utilisé : le retirer.

</details>
</details>
</details>

### Étape 3 : écrire `InvoiceRepository`

Compléter les quatre méthodes. Chacune ouvre son propre `EntityManager` (dans un `try`, il se ferme tout seul) et, quand elle écrit, sa transaction.

| Méthode | Travail |
| --- | --- |
| `save(invoice)` | enregistrer la facture ; les lignes suivent par cascade |
| `findById(id)` | relire la facture **avec ses lignes**, sous forme d'`Optional` |
| `findAll()` | toutes les factures, triées par numéro (JPQL) |
| `deleteById(id)` | supprimer la facture et ses lignes, sans erreur si elle n'existe pas |

Lancer `App` : le résultat est celui des vérifications ci-dessous.

<details>
<summary>💡 Les lignes sont-elles déjà chargées ?</summary>

Non : une relation `@OneToMany` est chargée **à la demande** (lazy). `find` ne lit que la facture ; les lignes sont lues au premier accès à `getLines()`... à condition que l'`EntityManager` soit encore ouvert.

```text
save : begin, persist, commit
findById : find, puis toucher les lignes (getLines().size()) avant la fermeture, Optional.ofNullable
findAll : requête JPQL triée par numéro (comme au TP1)
deleteById : begin, find, remove s'il existe, commit
```

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`Optional.ofNullable()`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Optional.html#ofNullable(T)) (JDK) : `Optional` vide si `null`.
* [Fetching](https://docs.jboss.org/hibernate/orm/current/introduction/html_single/Hibernate_Introduction.html#association-fetching) (guide Hibernate) : lazy et eager.

<details>
<summary>🆘 Toujours coincé ?</summary>

```java
// Une seule opération : la cascade enregistre aussi les lignes
public void save(Invoice invoice) {
    try (EntityManager em = emf.createEntityManager()) {
        em.getTransaction().begin();
        em.persist(invoice);
        em.getTransaction().commit();
    }
}

public Optional<Invoice> findById(Integer id) {
    try (EntityManager em = emf.createEntityManager()) {
        Invoice invoice = em.find(Invoice.class, id);
        if (invoice != null) {
            // Les lignes sont chargées à la demande (lazy) : il faut les lire tant que l'EntityManager est ouvert
            invoice.getLines().size();
        }
        return Optional.ofNullable(invoice);
    }
}

public List<Invoice> findAll() {
    try (EntityManager em = emf.createEntityManager()) {
        return em.createQuery("SELECT i FROM Invoice i ORDER BY i.number", Invoice.class)
                .getResultList();
    }
}

// L'entité doit être gérée : on la relit dans cet EntityManager, la cascade supprime ses lignes
public void deleteById(Integer id) {
    try (EntityManager em = emf.createEntityManager()) {
        em.getTransaction().begin();
        Invoice invoice = em.find(Invoice.class, id);
        if (invoice != null) {
            em.remove(invoice);
        }
        em.getTransaction().commit();
    }
}
```

Compléter les imports (`EntityManager`).

</details>
</details>
</details>

### Vérifications

1. Lancer `mvn -q compile exec:java` : à l'enregistrement, chaque facture produit un `insert` dans `invoices` puis un `insert` par ligne dans `invoice_lines` (3 factures, 5 lignes : 8 `insert`) ; à la suppression, un `delete` par ligne puis un pour la facture.
2. Les lignes `>>>` donnent ce résultat :

   ```text
   >>> Enregistré : F-2026-001 du 2026-03-02 : Atelier Dupont (id 1)

   >>> Relu :
       F-2026-001 du 2026-03-02 : Atelier Dupont
         1 x Table en chêne 180 cm à 890 = 890
         6 x Chaise empilable à 65 = 390
       Total : 1280

   >>> Toutes les factures :
       F-2026-001 du 2026-03-02 : Atelier Dupont
       F-2026-002 du 2026-03-09 : Mairie de Saint-Rémy
       F-2026-003 du 2026-03-16 : Hôtel des Tilleuls

   >>> Après suppression : 2 factures
   ```

   Les montants s'affichent sans décimales (`890`) : SQLite stocke un nombre sans mémoriser le nombre de chiffres après la virgule.
3. Comparer `InvoiceRepository` avec la version JDBC du TP d'INFET9 : nombre de lignes, requêtes écrites à la main, conversion ligne par ligne des résultats.

### Pour aller plus loin

1. Dans `App`, remplacer `addLine(...)` par `getLines().add(...)` pour une des factures : lire l'erreur, puis expliquer pourquoi `addLine` met à jour **les deux côtés**.
2. Ajouter dans `InvoiceRepository` une méthode `update(Invoice)` qui utilise `merge`, puis retirer une ligne de la liste d'une facture relue et vérifier qu'un `delete` part (c'est `orphanRemoval`).

## Points de vigilance

* **`mappedBy` pointe vers le nom du champ** de l'autre classe (`"invoice"`), pas vers le nom de la colonne ;
* **les deux côtés de la relation** doivent rester cohérents en Java : `addLine` renseigne `line.invoice`, sinon la clé étrangère reste vide et l'enregistrement échoue :

  ```text
  org.hibernate.PropertyValueException : not-null property references a null or transient value for entity fr.cesi.invoicing.InvoiceLine.invoice
  ```

* **chargement à la demande** : lire `getLines()` après la fermeture de l'`EntityManager` échoue, d'où `getLines().size()` dans `findById` :

  ```text
  org.hibernate.LazyInitializationException : Cannot lazily initialize collection of role 'fr.cesi.invoicing.Invoice.lines' with key '2' (no session)
  ```

* **classe oubliée dans `persistence.xml`** : le démarrage échoue avec

  ```text
  Association 'fr.cesi.invoicing.Invoice.lines' targets the type 'fr.cesi.invoicing.InvoiceLine' which does not belong to the same persistence unit
  ```

* **cascade et `orphanRemoval`** : à réserver à une vraie composition (une ligne n'existe pas sans sa facture) ; on ne les met pas sur une relation entre deux objets indépendants ;
* **`BigDecimal`** pour l'argent, créé avec une chaîne : `new BigDecimal("890.00")` et non `new BigDecimal(890.00)`.

## Commandes utiles

```bash
mvn -q compile exec:java    # compiler et lancer le programme (dans 01-depart/ ou 02-corrige/)
mvn -q compile              # seulement vérifier que ça compile
```

## Résultat attendu

* `invoice_lines` est une table reliée à `invoices` par `invoice_id` ;
* une facture est enregistrée avec ses lignes en un seul `persist`, relue avec ses lignes et son total ;
* supprimer une facture supprime ses lignes ;
* `InvoiceRepository` tient en une cinquantaine de lignes, sans SQL ni conversion à la main.
