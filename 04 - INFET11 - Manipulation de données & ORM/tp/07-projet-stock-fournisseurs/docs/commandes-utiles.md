# Commandes utiles

[← Retour au projet](../README.md)

```bash
mvn -q compile exec:java                           # lancer sur SQLite (dans 01-depart/)
mvn -q compile exec:java -Dexec.args=postgresql    # lancer sur PostgreSQL (après l'étape 6)
rm stock.db                                        # repartir d'une base SQLite vide (Windows : supprimer le fichier)
psql -h localhost -U stock stock                   # ouvrir la base PostgreSQL (\dt pour lister les tables, \q pour quitter)
```

Repartir d'une base PostgreSQL vide, dans `psql` connecté en administrateur :

```sql
DROP DATABASE stock;
CREATE DATABASE stock OWNER stock;
```
