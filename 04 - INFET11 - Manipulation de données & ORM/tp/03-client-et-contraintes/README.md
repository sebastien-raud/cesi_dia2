# TP3 : Le client et ses contraintes

## Contexte

> **De :** Paul Hissage, secrétaire · **Objet :** Dupont, Dupond, Dupont SARL
>
> Bonjour,
>
> Je viens de m'apercevoir que j'ai saisi le même client sous trois noms différents : « Atelier Dupont », « Atelier Dupond » et « Dupont SARL ». Ella ne retrouve plus le chiffre d'affaires de Dupont, et moi non plus.
>
> Et ce matin, j'ai créé un client sans nom, juste en validant trop vite. Le programme ne m'a rien dit.
>
> Peut-on faire en sorte que chaque client existe une seule fois, et que le programme refuse une fiche incomplète ?
>
> Paul

Dans la base, le client n'est qu'un texte libre dans la facture. Vous en faites une entité `Customer`, référencée par les factures, et vous posez des contraintes sur ses champs.

## Objectif

Créer l'entité `Customer`, la relier aux factures par une clé étrangère, et la protéger par des contraintes Java (Bean Validation) en plus des contraintes de la base.

## Prérequis

* TP2 terminé, ou son corrigé ;
* Séquence « Contraintes sur les attributs » ;
* Java 21 et Maven (voir le [README des TP](../README.md)).

## Ce qui est fourni

```text
01-depart/
  pom.xml                                         dépendances : Hibernate, SQLite, Hibernate Validator
  src/main/resources/META-INF/persistence.xml    unité de persistance "invoicing" : étape 1
  src/main/java/fr/cesi/invoicing/Customer.java   le client : un simple objet Java, étapes 1 et 3
  src/main/java/fr/cesi/invoicing/Invoice.java    la facture : référence un Customer, étape 2
  src/main/java/fr/cesi/invoicing/InvoiceLine.java  inchangée depuis le TP2
  src/main/java/fr/cesi/invoicing/InvoiceRepository.java  inchangé depuis le TP2
  src/main/java/fr/cesi/invoicing/CustomerRepository.java  save et findAll, fournis
  src/main/java/fr/cesi/invoicing/App.java        enregistre trois clients et quatre factures, tente un client invalide : rien à modifier
```

Au TP2, `Invoice` portait un `String client`. Ici, la facture référence un `Customer` : le constructeur est devenu `Invoice(number, date, customer)`.

Le client :

| Champ | Type | Contrainte |
| --- | --- | --- |
| `id` | `Integer` | clé primaire, produite par la base |
| `name` | `String` | obligatoire (ni vide, ni espaces seuls), 100 caractères au plus |
| `email` | `String` | obligatoire, unique, adresse valide, 150 caractères au plus |

Les messages d'erreur attendus : `Le nom est obligatoire`, `L'e-mail est obligatoire`, `L'e-mail est invalide`, ainsi que deux messages de longueur (`Le nom ne doit pas dépasser 100 caractères`, `L'e-mail ne doit pas dépasser 150 caractères`).

## Travail demandé

### Mise en route

1. Dans `01-depart/`, lancer :

   ```bash
   mvn -q compile exec:java
   ```

2. Le programme **ne démarre pas** (c'est attendu) : Hibernate ne connaît pas `Customer` et ne sait pas quoi faire du champ `customer` de `Invoice`.

   ```text
   Could not determine recommended JdbcType for Java type 'fr.cesi.invoicing.Customer'
   ```

   Les étapes 1 et 2 corrigent cela. L'étape 3 vient ensuite.

### Étape 1 : le client devient une entité

Dans `Customer.java`, annoter la classe et ses champs : table `customers`, clé primaire générée, colonnes obligatoires avec leurs longueurs, e-mail unique. Déclarer ensuite la classe dans `persistence.xml`.

<details>
<summary>💡 Quoi annoter ?</summary>

Mêmes annotations qu'aux TP précédents. `unique = true` s'ajoute à `@Column` pour l'e-mail.

```text
classe : @Entity, @Table(name = "customers")
id : @Id, @GeneratedValue(strategy = ...)
name, email : @Column(nullable = ..., length = ...), et unique pour email
persistence.xml : une ligne <class> de plus
```

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [Mapping annotations](https://docs.jboss.org/hibernate/orm/current/introduction/html_single/Hibernate_Introduction.html#basic-attribute-mappings) (guide Hibernate) : `@Column` et ses attributs.

<details>
<summary>🆘 Toujours coincé ?</summary>

```java
@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    // ...
}
```

Dans `persistence.xml` :

```xml
<class>fr.cesi.invoicing.Customer</class>
<class>fr.cesi.invoicing.Invoice</class>
<class>fr.cesi.invoicing.InvoiceLine</class>
```

</details>
</details>
</details>

### Étape 2 : relier la facture à son client

Dans `Invoice`, le champ `customer` doit être une relation **plusieurs vers un** (plusieurs factures pour un client), obligatoire, avec la clé étrangère `customer_id` dans `invoices`. Pas de cascade : un client existe indépendamment de ses factures.

Relancer : `customers` et `invoices` (colonne `customer_id`) sont créées, quatre factures et trois clients sont enregistrés, et le client invalide de la fin est **enregistré** sans broncher. C'est le problème de Paul : l'étape 3 le règle.

<details>
<summary>💡 Même relation qu'au TP2 ?</summary>

C'est la même relation que `InvoiceLine.invoice` au TP2, et le même côté : celui qui porte la clé étrangère. Ici, il n'y a **pas** de côté inverse (`Customer` ne liste pas ses factures) : un seul côté suffit.

```text
Invoice.customer : @ManyToOne(optional = false) + @JoinColumn(name = "customer_id")
```

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [Associations](https://docs.jboss.org/hibernate/orm/current/introduction/html_single/Hibernate_Introduction.html#associations) (guide Hibernate) : `@ManyToOne`, relation unidirectionnelle.

<details>
<summary>🆘 Toujours coincé ?</summary>

```java
// Le client n'est plus un texte libre : une facture référence un client, la clé étrangère customer_id est ici
// Pas de cascade : un client existe indépendamment de ses factures, il doit être enregistré avant
@ManyToOne(optional = false)
@JoinColumn(name = "customer_id")
private Customer customer;
```

Imports : `jakarta.persistence.ManyToOne` et `jakarta.persistence.JoinColumn`.

</details>
</details>
</details>

### Étape 3 : les contraintes Java

Sur `Customer`, ajouter les contraintes Bean Validation du tableau, avec les messages demandés :

* `name` : obligatoire, 100 caractères au plus ;
* `email` : obligatoire, adresse valide, 150 caractères au plus.

Relancer : le client invalide de `App` est maintenant refusé, avec un message par champ en erreur, et **aucun** `insert` n'est envoyé.

<details>
<summary>💡 Quelles annotations ?</summary>

Elles viennent de `jakarta.validation.constraints` et se posent sur les champs, à côté de `@Column`. Le message se règle avec l'attribut `message`.

```text
@NotBlank(message = ...)   : ni null, ni vide, ni espaces
@Size(max = ..., message = ...)
@Email(message = ...)
```

Aucune autre configuration : Hibernate valide dès que Hibernate Validator est dans le `pom.xml` (déjà fait).

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [Contraintes intégrées](https://jakarta.ee/specifications/bean-validation/3.1/jakarta-validation-spec-3.1#builtinconstraints) (Jakarta Validation) : `@NotBlank`, `@Size`, `@Email` et les autres.
* [Hibernate Validator](https://docs.jboss.org/hibernate/validator/9.1/reference/en-US/html_single/#validator-defineconstraints-spec) (documentation) : déclarer des contraintes sur un champ.

<details>
<summary>🆘 Toujours coincé ?</summary>

```java
// Contraintes Java (vérifiées avant l'envoi du SQL) et contraintes de la base (@Column) se complètent
@NotBlank(message = "Le nom est obligatoire")
@Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
@Column(nullable = false, length = 100)
private String name;

@NotBlank(message = "L'e-mail est obligatoire")
@Email(message = "L'e-mail est invalide")
@Size(max = 150, message = "L'e-mail ne doit pas dépasser 150 caractères")
@Column(nullable = false, unique = true, length = 150)
private String email;
```

Imports : `jakarta.validation.constraints.Email`, `NotBlank` et `Size`.

</details>
</details>
</details>

### Vérifications

1. Lancer `mvn -q compile exec:java`. Dans le SQL, `customers` existe avec ses contraintes (`email ... not null unique`), `invoices` porte `customer_id integer not null`.
2. Les lignes `>>>` donnent ce résultat :

   ```text
   >>> Clients :
       Atelier Dupont <contact@atelier-dupont.example>
       Hôtel des Tilleuls <reception@hotel-des-tilleuls.example>
       Mairie de Saint-Rémy <mairie@saint-remy.example>

   >>> Factures :
       F-2026-001 du 2026-03-02 : Atelier Dupont
       F-2026-002 du 2026-03-09 : Mairie de Saint-Rémy
       F-2026-003 du 2026-03-16 : Hôtel des Tilleuls
       F-2026-004 du 2026-03-23 : Atelier Dupont

   >>> Client refusé :
       email : L'e-mail est invalide
       name : Le nom est obligatoire
   ```

3. Dans la console, la liste des factures déclenche **un `select` sur `customers` par client distinct** après le `select` sur `invoices` : Hibernate charge le client avec chaque facture (une relation `@ManyToOne` est chargée immédiatement par défaut). On y reviendra au TP5.

### Pour aller plus loin

1. Dans `App`, enregistrer un second client avec l'e-mail `contact@atelier-dupont.example` : lire l'erreur. Qui la produit, Java ou la base ?
2. Ajouter à `Customer` un champ `phone` facultatif : `@Pattern` pour 10 chiffres, sans `@NotBlank`. Que se passe-t-il quand il vaut `null` ?

## Points de vigilance

* **enregistrer le client avant la facture** : sans cascade, une facture qui référence un client non enregistré est refusée :

  ```text
  java.lang.IllegalStateException : org.hibernate.TransientPropertyValueException: Instance of 'fr.cesi.invoicing.Invoice' references an unsaved transient instance of 'fr.cesi.invoicing.Customer' (persist the transient instance) [fr.cesi.invoicing.Invoice.customer -> fr.cesi.invoicing.Customer]
  ```

* **e-mail en double** : la contrainte `unique` est vérifiée par la base, pas par Java : l'erreur est une erreur SQL, bien moins lisible qu'une violation Bean Validation :

  ```text
  org.hibernate.exception.GenericJDBCException : could not execute statement [[SQLITE_CONSTRAINT_UNIQUE] A UNIQUE constraint failed (UNIQUE constraint failed: customers.email)] [insert into customers (email,name) values (?,?)]
  ```

* **deux familles de contraintes** : `@Column(nullable = false, length = 100)` décrit le schéma et agit à la création des tables ; `@NotBlank` et `@Size` vérifient l'objet Java **avant** l'envoi du SQL. `@NotBlank` refuse aussi `""` et `"   "`, que `nullable = false` laisse passer ;
* **`@Email` et `null`** : `@Email` accepte `null` (une valeur absente est valide pour lui), d'où l'association avec `@NotBlank` ;
* **`ConstraintViolationException`** est dans `jakarta.validation`, pas dans `jakarta.persistence`.

## Commandes utiles

```bash
mvn -q compile exec:java    # compiler et lancer le programme (dans 01-depart/ ou 02-corrige/)
mvn -q compile              # seulement vérifier que ça compile
```

## Résultat attendu

* une table `customers` reliée à `invoices` par `customer_id` : un client n'existe qu'une fois, plusieurs factures y renvoient ;
* un client sans nom ou à l'e-mail invalide est refusé avec un message lisible par champ, sans qu'aucun `insert` ne parte ;
* les messages d'erreur restent affichables tels quels à un utilisateur.
