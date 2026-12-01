# Étape 2 : les entités

[← Retour au projet](../README.md) · [← Étape précédente](01-script-sql.md) · [Étape suivante : les contraintes →](03-contraintes.md)

Écrire `Category`, `Supplier`, `Product` et `StockMovement`, les déclarer dans `persistence.xml`. Hibernate est en `validate` : s'il refuse de démarrer, le message dit ce qui diffère entre le script et les entités.

<details>
<summary>💡 Les relations</summary>

| Relation | Annotation | Où |
| --- | --- | --- |
| produit → catégorie | `@ManyToOne` + `@JoinColumn(name = "category_id")` | dans `Product` |
| mouvement → produit | `@ManyToOne` + `@JoinColumn(name = "product_id")` | dans `StockMovement` |
| produit → mouvements | `@OneToMany(mappedBy = "product", cascade = ALL)` | dans `Product` (côté inverse) |
| produit ↔ fournisseurs | `@ManyToMany` + `@JoinTable(name = "product_suppliers", joinColumns = ..., inverseJoinColumns = ...)` | dans `Product` seulement : un seul côté suffit |

Pour la relation N-N, utiliser un `Set<Supplier>`.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`@ManyToMany`](https://docs.jboss.org/hibernate/orm/current/introduction/html_single/Hibernate_Introduction.html#many-to-many) (guide Hibernate) : relation plusieurs à plusieurs et table d'association.
* [`@JoinTable`](https://jakarta.ee/specifications/persistence/3.2/apidocs/jakarta.persistence/jakarta/persistence/jointable) (Jakarta Persistence) : nom de la table et des colonnes.

</details>
</details>

<details>
<summary>💡 Un <code>Set</code> plutôt qu'une <code>List</code>, et un seul côté propriétaire</summary>

Un fournisseur n'apparaît qu'une fois dans les fournisseurs d'un produit : c'est la définition d'un ensemble, donc `Set` (`HashSet` à l'initialisation). Et seul le côté qui porte `@JoinTable` écrit dans `product_suppliers` : si tu ajoutes un fournisseur à un produit mais que le produit n'est pas enregistré, rien n'est écrit en base.

</details>

<details>
<summary>🆘 Hibernate refuse de démarrer (<code>validate</code>)</summary>

| Message | Cause | Remède |
| --- | --- | --- |
| `Schema-validation: missing column [category_id] in table [products]` | le script et l'entité ne portent pas le même nom de colonne | comparer le nom du script avec `@JoinColumn` ou `@Column` |
| `Schema-validation: missing table [product_suppliers]` | nom de table différent entre `@JoinTable` et le script | aligner les deux |
| `wrong column type encountered in column [unit_price]` | `BigDecimal` attendu pour un `NUMERIC`, ou l'inverse | utiliser `BigDecimal` pour le prix |
| `Unable to locate class` ou entité inconnue | l'entité n'est pas déclarée dans `persistence.xml` | ajouter `<class>fr.cesi.stock.Product</class>` |

Règle : l'erreur dit ce qui ne colle pas entre l'entité et la base. Le script `V1__` est la référence (il vient du dictionnaire de données), c'est donc l'entité qu'on corrige, sauf faute dans le script.

</details>
