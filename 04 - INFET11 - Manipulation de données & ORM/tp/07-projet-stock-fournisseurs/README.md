# TP7 : Projet stock et fournisseurs

## Contexte

> **De :** Sarah Bote, gérante · **Objet :** Mon stock, enfin
>
> Bonjour,
>
> L'Atelier du Meuble va bien, trop bien : je ne sais plus ce qu'il y a en stock. Je note les livraisons sur un cahier et les ventes sur un autre, et en fin de mois les deux ne collent jamais.
>
> Il me faut un outil simple :
>
> * mes **produits**, rangés par **catégorie** (tables, chaises...) ;
> * mes **fournisseurs**, sachant qu'un produit peut venir de plusieurs fournisseurs, et qu'un fournisseur me livre plusieurs produits ;
> * les **entrées et sorties de stock** de chaque produit, pour connaître la quantité en rayon.
>
> Guy m'a dit que ma base serait d'abord légère (SQLite) puis qu'on passerait sur un vrai serveur (PostgreSQL) quand l'atelier grandira. Je veux juste être sûre que ça ne casse rien.
>
> Sarah

Ce projet change de domaine : plus de factures, mais le stock de l'atelier. Il est à faire **seul, en autonomie**, du jour 2 (11h15) au jour 3, puis présenté au groupe.

## Objectif

À partir d'un MCD, écrire le schéma de la base, les entités JPA et quelques requêtes, d'abord sur SQLite, puis basculer sur PostgreSQL en notant ce qui change ou casse.

## Prérequis

* TP1 à TP4 terminés (entités, relations, contraintes, Flyway) ;
* Séquences « Code first et database first » et « Migrations avec Flyway » ;
* Java 21 et Maven (voir le [README des TP](../README.md)) ;
* pour l'étape 6 : PostgreSQL installé (voir [Installer PostgreSQL](docs/installer-postgresql.md)).

## Le dossier de conception

La base à construire est décrite dans [`docs/conception.md`](docs/conception.md) : règles de gestion, **MCD**, **MLD**, **ERD** et **dictionnaire de données**. À lire en premier : tout le reste s'en déduit.

## Ce qui est fourni

```text
01-depart/
  pom.xml                                          dépendances : Hibernate, SQLite, PostgreSQL, Flyway, Hibernate Validator
  src/main/resources/META-INF/persistence.xml      unité SQLite sans entité (TODO) ; l'unité PostgreSQL est à écrire au jour 3
  src/main/resources/db/migration/sqlite/          vide : le script V1 est à écrire
  src/main/java/fr/cesi/stock/App.java             lance Flyway, ouvre la connexion, puis TODO
02-corrige/                                        une solution complète SQLite et PostgreSQL : à ne consulter qu'à la fin
docs/                                              dossier de conception, étapes détaillées, annexes
```

Lancer le programme de départ dans `01-depart/` :

```bash
mvn -q compile exec:java
```

Il affiche `>>> Connexion à la base : OK` : le projet est prêt, tout le reste est à écrire.

## Travail demandé

| Étape | Sujet | Détail |
| --- | --- | --- |
| 1 | Le script `V1__` de SQLite, à faire relire avant la suite | [docs/01-script-sql.md](docs/01-script-sql.md) |
| 2 | Les entités et leurs relations | [docs/02-entites.md](docs/02-entites.md) |
| 3 | Les contraintes | [docs/03-contraintes.md](docs/03-contraintes.md) |
| 4 | Enregistrer et relire des données | [docs/04-enregistrer-relire.md](docs/04-enregistrer-relire.md) |
| 5 | Les requêtes JPQL (bonus : le stock par produit) | [docs/05-requetes.md](docs/05-requetes.md) |
| 6 | Basculer sur PostgreSQL (jour 3) | [docs/06-postgresql.md](docs/06-postgresql.md) |

### Où dois-je en être ?

| Moment | Étapes terminées |
| --- | --- |
| Fin du jour 2 | 1 à 5 : le script relu, les entités, les contraintes, des données enregistrées et relues, les deux requêtes JPQL |
| Début de l'après-midi du jour 3 | 6 entamée : l'unité PostgreSQL et le script écrits |
| Avant la présentation | 6 : même résultat sur PostgreSQL, liste des écarts prête ; bonus (stock par produit) si le temps le permet |

En retard sur un jalon : le dire au formateur, qui débloque ou allège l'étape suivante.

## Annexes

* [Dossier de conception](docs/conception.md) : MCD, MLD, ERD, dictionnaire de données ;
* [Installer PostgreSQL](docs/installer-postgresql.md) : Linux, Windows, macOS, à faire le soir du jour 2 ;
* [Commandes utiles](docs/commandes-utiles.md).

## La présentation (jour 3, 10 minutes)

* démonstration du programme (enregistrer, relire, requêtes) ;
* **un choix de mapping expliqué** : une relation, une cascade ou une contrainte, et pourquoi ;
* **la migration de moteur** : ce qui a cassé, comment c'est réparé. Une migration tentée et des écarts expliqués valent mieux qu'une migration réussie sans explication.

Ce qui est regardé :

| Critère | Attendu |
| --- | --- |
| Démonstration | le programme enregistre, relit et répond aux requêtes sans accroc |
| Mapping expliqué | un choix (relation, cascade ou contrainte) justifié avec tes mots |
| Migration de moteur | les écarts SQLite / PostgreSQL listés, avec la cause et le remède |
| Clarté | 10 minutes tenues, on comprend sans lire le code |

## Points de vigilance

* **le script de SQLite ne tourne pas sur PostgreSQL** : `AUTOINCREMENT` y est refusé. Flyway s'arrête avec `ERROR: syntax error at or near "AUTOINCREMENT"` (`Migration of schema "public" to version "1 - create stock tables" failed! Changes successfully rolled back.`). PostgreSQL déclare une clé automatique avec `INTEGER GENERATED BY DEFAULT AS IDENTITY` ;
* **les entités ne bougent pas**, ni les requêtes JPQL : si elles cassent, c'est le signe d'une dépendance cachée au moteur ;
* **deux dossiers de migrations** : `db/migration/sqlite` et `db/migration/postgresql`, sinon Flyway joue le mauvais script ;
* **la base est conservée** entre deux lancements : supprimer `stock.db` pour repartir de zéro (et recréer la base PostgreSQL, voir les [commandes utiles](docs/commandes-utiles.md)) ;
* **ne pas modifier un script `V1__` déjà joué** : Flyway refuse (somme de contrôle). Pendant l'écriture, supprimer la base ; ensuite, ajouter un `V2__` ;
* **bonus, un `LEFT JOIN` pour le stock** : un produit sans mouvement doit afficher 0, pas disparaître ;
* **le driver PostgreSQL et le module Flyway PostgreSQL** sont déjà dans le `pom.xml` fourni : rien à ajouter.

## Résultat attendu

* un `V1__` par moteur, relu par le formateur avant les entités ;
* quatre entités avec leurs relations (dont la `@ManyToMany`) et leurs contraintes ;
* un programme qui enregistre puis relit des données, sur SQLite **et** sur PostgreSQL, avec les mêmes résultats ;
* deux requêtes JPQL paramétrées (produits d'une catégorie, mouvements d'un produit) ; en bonus, le stock de chaque produit (somme, produit sans mouvement à 0) ;
* la liste des écarts SQLite / PostgreSQL, prête pour la présentation.
