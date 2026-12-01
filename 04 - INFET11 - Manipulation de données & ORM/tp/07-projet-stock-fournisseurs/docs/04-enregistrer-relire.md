# Étape 4 : enregistrer et relire

[← Retour au projet](../README.md) · [← Étape précédente](03-contraintes.md) · [Étape suivante : les requêtes →](05-requetes.md)

Dans `App`, enregistrer au moins 2 catégories, 2 fournisseurs, 4 produits (dont un avec 2 fournisseurs) et quelques mouvements, **une seule fois** (la base est conservée d'un lancement à l'autre), puis relire les produits et afficher ceux d'une catégorie.

<details>
<summary>💡 Le moins de code possible</summary>

Pas besoin de classes de repository : un `EntityManager` ouvert dans `App` et `persist` suffisent. La cascade du produit vers ses mouvements enregistre les mouvements avec lui (voir `addMovement` dans le corrigé).

</details>

<details>
<summary>💡 Enregistrer une seule fois</summary>

Au deuxième lancement, la référence `T-001` existe déjà et la contrainte `UNIQUE` refuse le doublon. Compte d'abord les catégories (`SELECT COUNT(c) FROM Category c`) et n'enregistre les données que si le résultat est 0.

</details>

<details>
<summary>💡 Voir le SQL généré</summary>

`hibernate.show_sql` est à `true` dans `persistence.xml` : la console affiche chaque ordre SQL (`insert into products ...`). Utile pour comprendre ce que fait la cascade, et pour vérifier qu'une relecture ne déclenche pas une requête par produit.

</details>

<details>
<summary>🆘 Rien n'apparaît en base, ou une erreur à la relecture</summary>

| Symptôme | Cause | Remède |
| --- | --- | --- |
| aucune donnée après le lancement, aucune erreur | transaction jamais validée | `em.getTransaction().begin()` avant `persist`, `commit()` après |
| `LazyInitializationException` | tu lis `getMovements()` ou `getSuppliers()` après `em.close()` | lire avant la fermeture, ou charger avec `JOIN FETCH` (étape 5) |
| `UNIQUE constraint failed: products.reference` | le programme a déjà enregistré ces données | supprimer `stock.db`, ou tester si la base est vide |
| `TransientPropertyValueException` | un produit référence une catégorie pas encore enregistrée | `persist` la catégorie d'abord |

</details>
