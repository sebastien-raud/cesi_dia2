# Dossier de conception

[← Retour au projet](../README.md)

Le dossier de conception décrit la base à construire : le MCD, le MLD, l'ERD et le dictionnaire de données. C'est la **référence** de tout le projet : le script `V1__` et les entités s'en déduisent.

## Règles de gestion

* une catégorie contient plusieurs produits, un produit est dans une seule catégorie ;
* un produit peut avoir plusieurs fournisseurs, un fournisseur fournit plusieurs produits ;
* un produit a plusieurs mouvements de stock, un mouvement concerne un seul produit.

## MCD

Le MCD (modèle conceptuel, notation Merise) : entités, attributs et cardinalités, sans clés étrangères. Son identifiant (souligné) est l'**identifiant naturel** : ce qui distingue vraiment une occurrence dans le métier (le nom d'une catégorie, l'e-mail d'un fournisseur, un code produit, un code de mouvement).

![MCD Merise du stock et des fournisseurs](images/mcd-merise.svg)

## MLD

Le MLD (modèle logique, Merise) : le MCD traduit en relations. Chaque entité reçoit une clé primaire technique `id`, auto-incrémentée, à la place de l'identifiant naturel du MCD : plus court à référencer dans les clés étrangères et stable si le métier change un nom ou un e-mail. L'identifiant naturel n'est pas perdu : il reste une colonne `UNIQUE` (`name` pour une catégorie, `email` pour un fournisseur, `product_code` du MCD devient la colonne `reference` d'un produit). Les associations de cardinalité 1,1 deviennent des clés étrangères (`#`), et l'association N-N devient la table `product_suppliers`.

![MLD Merise du stock et des fournisseurs](images/mld-merise.svg)

## ERD

Le même modèle en ERD (modèle relationnel, pattes de corbeau) : les tables telles qu'elles existeront dans la base, avec clés primaires, clés étrangères et la table d'association `product_suppliers`.

![ERD du stock et des fournisseurs](images/erd.svg)

## Dictionnaire de données

| Table | Colonne | Type | Contraintes |
| --- | --- | --- | --- |
| `categories` | `id` | entier | clé primaire auto-incrémentée |
| | `name` | texte (80) | obligatoire, unique |
| `products` | `id` | entier | clé primaire auto-incrémentée |
| | `reference` | texte (20) | obligatoire, unique (exemple `T-001`) |
| | `name` | texte (120) | obligatoire |
| | `unit_price` | décimal (10,2) | obligatoire, jamais négatif |
| | `category_id` | entier | clé étrangère vers `categories`, obligatoire |
| `suppliers` | `id` | entier | clé primaire auto-incrémentée |
| | `name` | texte (120) | obligatoire |
| | `email` | texte (150) | obligatoire, unique, au format e-mail |
| `product_suppliers` | `product_id` | entier | clé étrangère vers `products` ; avec `supplier_id`, forme la clé primaire (table d'association de la relation N-N) |
| | `supplier_id` | entier | clé étrangère vers `suppliers` ; avec `product_id`, forme la clé primaire |
| `stock_movements` | `id` | entier | clé primaire auto-incrémentée |
| | `product_id` | entier | clé étrangère vers `products`, obligatoire |
| | `quantity` | entier | obligatoire : **positif** pour une entrée, **négatif** pour une sortie |
| | `moved_on` | date | obligatoire |
| | `reason` | texte (100) | obligatoire (« Livraison fournisseur », « Vente »...) |
