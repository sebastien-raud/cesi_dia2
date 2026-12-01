# TP4 : Première migration

## Contexte

> **De :** Ella Lavisse, comptable · **Objet :** Factures payées ou non ?
>
> Bonjour,
>
> Je dois relancer les clients, mais je ne sais pas quelles factures sont payées. Pourriez-vous ajouter un statut : brouillon, envoyée, payée ?
>
> Attention : j'ai déjà saisi des factures, et je ne veux pas tout ressaisir. Elles doivent simplement apparaître en brouillon.
>
> Ella

Jusqu'ici, Hibernate recrée les tables à chaque lancement : c'est pratique pour apprendre, mais cela efface les données. Ella a des factures à conserver. Vous confiez donc le schéma à **Flyway**, qui joue des scripts SQL versionnés, puis vous ajoutez le statut par une seconde migration.

## Objectif

Passer le schéma de la facturation sous Flyway (`V1__`), faire passer Hibernate en `validate`, puis ajouter une colonne `status` par une seconde migration (`V2__`), sans perdre les factures existantes.

## Prérequis

* TP3 terminé, ou son corrigé ;
* Séquence « Migrations avec Flyway » ;
* Java 21 et Maven (voir le [README des TP](../README.md)).

## Ce qui est fourni

```text
01-depart/
  pom.xml                                         dépendances : Hibernate, SQLite, Hibernate Validator, Flyway
  src/main/resources/META-INF/persistence.xml    Hibernate en code first (create) : étape 2
  src/main/resources/db/migration/               à créer : les scripts Flyway, étapes 1 et 3
  src/main/java/fr/cesi/invoicing/Invoice.java    la facture, sans statut : étape 3
  src/main/java/fr/cesi/invoicing/InvoiceStatus.java  l'énumération DRAFT, SENT, PAID : fournie
  src/main/java/fr/cesi/invoicing/App.java        enregistre les données une seule fois, liste les factures, affiche l'historique Flyway : étape 2
  (Customer, InvoiceLine, les repositories : inchangés depuis le TP3)
```

Le programme enregistre ses données **seulement si la base est vide** : avec Flyway, la base est conservée d'un lancement à l'autre.

Le statut :

| Champ | Type | Contrainte |
| --- | --- | --- |
| `status` | `InvoiceStatus` | obligatoire, enregistré en texte (`DRAFT`, `SENT`, `PAID`), valeur par défaut `DRAFT` |

## Travail demandé

### Mise en route

1. Dans `01-depart/`, lancer :

   ```bash
   mvn -q compile exec:java
   ```

2. Le programme affiche les quatre factures et, à la fin, `(aucun historique : Flyway n'a pas été lancé)`. Un fichier `invoicing.db` est apparu : il a été créé par **Hibernate**, ce qui va poser un problème à l'étape 2.

### Étape 1 : le script `V1__`

Créer le dossier `src/main/resources/db/migration/` et y écrire `V1__create_tables.sql` : le schéma actuel, c'est-à-dire les trois tables `customers`, `invoices` et `invoice_lines`, avec leurs colonnes, leurs contraintes et leurs clés étrangères.

<details>
<summary>💡 Où trouver le SQL à écrire ?</summary>

Hibernate l'a déjà écrit : dans la console du TP3 (ou de la mise en route), chaque `create table` affiche les colonnes et leurs contraintes. Il reste à l'adapter à SQLite, à la main :

```text
clé primaire : id INTEGER PRIMARY KEY AUTOINCREMENT
colonne obligatoire : NOT NULL ; unique : UNIQUE
clé étrangère : customer_id INTEGER NOT NULL REFERENCES customers (id)
```

Créer les tables dans l'ordre : un client avant les factures qui le référencent, une facture avant ses lignes.

Le nom du fichier est une convention : `V`, le numéro de version, **deux** tirets bas, une description.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [Migrations](https://documentation.red-gate.com/flyway/flyway-concepts/migrations) (Flyway) : nommage `V1__description.sql`.
* [Types de données et clés étrangères](https://www.sqlite.org/foreignkeys.html) (SQLite) : `REFERENCES`.

<details>
<summary>🆘 Toujours coincé ?</summary>

```sql
-- Schéma initial de la facturation : le SQL que Hibernate générait jusqu'ici, écrit à la main pour SQLite
CREATE TABLE customers (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE
);

CREATE TABLE invoices (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    number VARCHAR(20) NOT NULL UNIQUE,
    date DATE NOT NULL,
    customer_id INTEGER NOT NULL REFERENCES customers (id)
);

CREATE TABLE invoice_lines (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    invoice_id INTEGER NOT NULL REFERENCES invoices (id),
    description VARCHAR(200) NOT NULL,
    quantity INTEGER NOT NULL,
    unit_price NUMERIC(10,2) NOT NULL
);
```

</details>
</details>
</details>

### Étape 2 : Flyway crée le schéma, Hibernate le vérifie

1. **Supprimer le fichier `invoicing.db`** (créé par Hibernate à la mise en route).
2. Dans `App.java`, lancer Flyway tout au début de `main`, avant l'`EntityManagerFactory`.
3. Dans `persistence.xml`, passer `hibernate.hbm2ddl.auto` à `validate` et retirer la propriété `hibernate.column_ordering_strategy`, devenue inutile : Hibernate ne crée plus rien.

Lancer : les factures sont enregistrées et l'historique affiche `V1 create tables (succès : true)`.

<details>
<summary>💡 Comment lancer Flyway ?</summary>

Flyway se configure avec l'adresse de la base (la même que dans `persistence.xml`), puis se lance avec `migrate()`. Il cherche ses scripts dans `db/migration` du classpath.

```text
Flyway.configure().dataSource(<url>, <utilisateur>, <mot de passe>).load().migrate()
SQLite n'a ni utilisateur ni mot de passe : null, null
```

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [API Java](https://documentation.red-gate.com/flyway/api-reference/java-api) (Flyway) : `Flyway.configure()`, `migrate()`.
* [`hbm2ddl.auto`](https://docs.jboss.org/hibernate/orm/current/introduction/html_single/Hibernate_Introduction.html#automatic-schema-export) (guide Hibernate) : `create`, `validate`, les autres valeurs.

<details>
<summary>🆘 Toujours coincé ?</summary>

Dans `App.java` :

```java
// Flyway joue les scripts de db/migration qui ne l'ont pas encore été, avant tout accès par Hibernate
Flyway.configure().dataSource("jdbc:sqlite:invoicing.db", null, null).load().migrate();
```

Import : `org.flywaydb.core.Flyway`.

Dans `persistence.xml` :

```xml
<!-- Flyway crée et fait évoluer le schéma : Hibernate vérifie seulement qu'il correspond aux entités -->
<property name="hibernate.hbm2ddl.auto" value="validate"/>
```

</details>
</details>
</details>

### Étape 3 : le statut, par une seconde migration

1. Écrire `V2__add_status_to_invoices.sql` : ajouter à `invoices` une colonne `status`, texte de 20 caractères, obligatoire, de valeur par défaut `'DRAFT'`.
2. Dans `Invoice`, ajouter le champ `status` (type `InvoiceStatus`, enregistré **en texte**, obligatoire, `DRAFT` par défaut), son getter et son setter, et l'afficher à la fin de `toString` : `... : Atelier Dupont [DRAFT]`.

Relancer **sans supprimer la base** : Flyway joue `V2`, Hibernate valide, les quatre factures déjà enregistrées sont en `DRAFT`.

<details>
<summary>💡 Quel ordre, et quelle valeur par défaut ?</summary>

Le script SQL et l'entité doivent évoluer ensemble : une entité qui devance le script fait échouer la validation au démarrage (c'est voulu). Les deux changements se font avant de relancer.

```text
V2 : ALTER TABLE invoices ADD COLUMN status ... NOT NULL DEFAULT '...'
(une colonne obligatoire ajoutée à une table non vide a besoin d'une valeur par défaut)
Invoice.status : @Enumerated(EnumType.STRING) + @Column(nullable = ..., length = ...)
```

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`@Enumerated`](https://jakarta.ee/specifications/persistence/3.2/apidocs/jakarta.persistence/jakarta/persistence/enumerated) (Jakarta Persistence) : `STRING` écrit le nom de la constante, `ORDINAL` (défaut) écrit son rang.
* [`ALTER TABLE`](https://www.sqlite.org/lang_altertable.html) (SQLite) : `ADD COLUMN`.

<details>
<summary>🆘 Toujours coincé ?</summary>

`V2__add_status_to_invoices.sql` :

```sql
-- Statut d'une facture : les factures déjà enregistrées reçoivent la valeur par défaut DRAFT
ALTER TABLE invoices ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'DRAFT';
```

Dans `Invoice.java` :

```java
// Enregistré sous forme de texte (DRAFT, SENT, PAID) : lisible en base et sans risque si l'ordre de l'enum change
@Enumerated(EnumType.STRING)
@Column(nullable = false, length = 20)
private InvoiceStatus status = InvoiceStatus.DRAFT;

public InvoiceStatus getStatus() {
    return status;
}

public void setStatus(InvoiceStatus status) {
    this.status = status;
}

@Override
public String toString() {
    return number + " du " + date + " : " + customer.getName() + " [" + status + "]";
}
```

</details>
</details>
</details>

### Vérifications

1. Après l'étape 2, puis après l'étape 3, relancer deux fois de suite : la deuxième exécution n'affiche aucun `insert` (les données ne sont enregistrées qu'une fois) et Flyway ne rejoue rien.
2. Après l'étape 3, la sortie donne :

   ```text
   >>> Factures :
       F-2026-001 du 2026-03-02 : Atelier Dupont [DRAFT]
       F-2026-002 du 2026-03-09 : Mairie de Saint-Rémy [DRAFT]
       F-2026-003 du 2026-03-16 : Hôtel des Tilleuls [DRAFT]
       F-2026-004 du 2026-03-23 : Atelier Dupont [DRAFT]

   >>> Historique des migrations :
       V1 create tables (succès : true)
       V2 add status to invoices (succès : true)
   ```

3. Dans `persistence.xml`, Hibernate ne produit plus de `create table` : le SQL de la console ne montre que des `select` et des `insert` de données.

### Pour aller plus loin

1. Ajouter dans `App` un `setStatus(InvoiceStatus.PAID)` sur la première facture, dans une transaction : un `update` part au `commit` (comme au TP1). Relire la facture dans une autre exécution.
2. Écrire `V3__add_paid_on_to_invoices.sql` (colonne `paid_on DATE`, facultative) et le champ correspondant dans `Invoice` : le même scénario, une migration de plus.

## Points de vigilance

* **un script déjà joué ne se modifie plus** : Flyway enregistre une empreinte (checksum) de chaque script. Modifier `V1` après coup, même d'un commentaire, bloque le démarrage :

  ```text
  Validate failed: Migrations have failed validation
  Migration checksum mismatch for migration version 1
  ```

  Pour changer le schéma, on écrit une **nouvelle** migration ;
* **base créée par Hibernate, puis Flyway** : si `invoicing.db` existe déjà avec des tables (mise en route), Flyway refuse de jouer `V1` par-dessus :

  ```text
  Found non-empty schema(s) "main" but no schema history table. Use baseline() or set baselineOnMigrate to true to initialize the schema history table.
  ```

  D'où la suppression du fichier à l'étape 2 ;
* **l'entité devance le script** : `validate` compare les entités et le schéma, et s'arrête au démarrage :

  ```text
  Schema validation: missing column [status] in table [invoices]
  ```

* **colonne obligatoire sur une table non vide** : sans `DEFAULT`, `ALTER TABLE ... ADD COLUMN ... NOT NULL` échoue sur les lignes existantes ;
* **`@Enumerated(EnumType.STRING)`** : sans lui, Hibernate enregistre le rang de la constante (0, 1, 2) ; réordonner l'énumération changerait alors le sens des données existantes ;
* **nom du fichier** : `V1__...` avec **deux** tirets bas ; avec un seul, Flyway ne reconnaît plus le script comme une migration.

## Commandes utiles

```bash
mvn -q compile exec:java    # compiler et lancer le programme (dans 01-depart/ ou 02-corrige/)
rm invoicing.db             # repartir d'une base vide (Windows : supprimer le fichier dans l'explorateur)
```

## Résultat attendu

* deux lignes dans l'historique Flyway (`V1`, `V2`) ;
* Hibernate démarre en `validate` et ne crée plus de table ;
* les factures déjà enregistrées ont le statut `DRAFT` après la migration `V2`, sans ressaisie.
