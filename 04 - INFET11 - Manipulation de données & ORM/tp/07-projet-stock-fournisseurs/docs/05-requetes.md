# Étape 5 : les requêtes

[← Retour au projet](../README.md) · [← Étape précédente](04-enregistrer-relire.md) · [Étape suivante : basculer sur PostgreSQL →](06-postgresql.md)

Écrire deux requêtes paramétrées en JPQL :

1. les produits d'une catégorie, triés par référence ;
2. les mouvements d'un produit (à partir de sa référence), triés par date.

## Bonus : le stock de chaque produit

À faire si tu as terminé et avant la bascule sur PostgreSQL, ou après. Écrire une requête qui renvoie, pour chaque produit, la **somme** des quantités de ses mouvements (un produit sans mouvement doit afficher 0).

<details>
<summary>💡 Une somme qui n'oublie personne</summary>

`SUM` avec un `JOIN` simple ignore les produits sans mouvement. Il faut une jointure qui garde le produit même sans mouvement (`LEFT JOIN`), et un `COALESCE(SUM(...), 0)` pour remplacer le vide par 0. Voir TP5 pour le `GROUP BY` et le résultat en tableau d'objets.

</details>
