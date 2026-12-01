# Étape 1 : le script `V1__` (SQLite)

[← Retour au projet](../README.md) · [Étape suivante : les entités →](02-entites.md)

Écrire `src/main/resources/db/migration/sqlite/V1__create_stock_tables.sql` à partir du [dictionnaire de données](conception.md#dictionnaire-de-données) : cinq tables, clés primaires, clés étrangères, `NOT NULL` et `UNIQUE`. **Faire relire le script par le formateur avant d'écrire les entités.**

<details>
<summary>💡 Retrouver la syntaxe</summary>

Le script de la facturation du TP4 (`V1__create_tables.sql`) est le modèle : clé auto-incrémentée de SQLite, `REFERENCES`, `NUMERIC(10,2)`, `DATE`. La table d'association n'a pas de colonne `id` : sa clé primaire est le couple de colonnes (`PRIMARY KEY (product_id, supplier_id)`).

</details>

<details>
<summary>💡 Voir ce que Flyway a créé dans la base</summary>

Après un lancement, ouvrir le fichier `stock.db` (créé dans le dossier où tu lances Maven) avec un outil graphique, [DB Browser for SQLite](https://sqlitebrowser.org/) ou [DBeaver](https://dbeaver.io/) par exemple : tu vois les tables, leurs colonnes et leurs données. En ligne de commande, si `sqlite3` est installé :

```bash
sqlite3 stock.db ".schema"
sqlite3 stock.db "SELECT * FROM flyway_schema_history;"
```

La table `flyway_schema_history` est tenue par Flyway : elle liste les scripts déjà joués.

</details>

<details>
<summary>🆘 Flyway refuse de rejouer ou de démarrer</summary>

| Message | Cause | Remède |
| --- | --- | --- |
| `Validate failed: Migration checksum mismatch` | tu as modifié un `V1__` déjà joué | pendant l'écriture : supprimer `stock.db` et relancer |
| `table categories already exists` | une base d'un essai précédent est restée | supprimer `stock.db` |
| `near "...": syntax error` | faute dans le script (virgule en trop avant `)`, par exemple) | relire la ligne indiquée, la virgule finale est la cause la plus fréquente |

</details>
