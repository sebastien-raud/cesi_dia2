# Installer PostgreSQL

[← Retour au projet](../README.md)

À faire **le soir du jour 2**, vérifié le lendemain matin. Version 16 ou plus récente (testé avec la 18). Aucune installation de Docker n'est demandée.

## Linux (Debian, Ubuntu)

```bash
sudo apt install postgresql
sudo -u postgres psql
```

## Windows

1. Télécharger l'installeur sur <https://www.postgresql.org/download/windows/> (EDB).
2. Garder les composants par défaut et le port `5432`, choisir un mot de passe pour l'administrateur `postgres` (à retenir).
3. Ouvrir **SQL Shell (psql)** dans le menu Démarrer : valider les valeurs par défaut en appuyant sur Entrée, puis saisir le mot de passe.

## macOS

```bash
brew install postgresql@18
brew services start postgresql@18
psql postgres
```

Sans Homebrew, [Postgres.app](https://postgresapp.com/) fait la même chose.

## Créer l'utilisateur et la base

Dans `psql` (le prompt se termine par `=#`) :

```sql
CREATE USER stock WITH PASSWORD 'stock';
CREATE DATABASE stock OWNER stock;
```

Quitter avec `\q`, puis vérifier la connexion :

```bash
psql -h localhost -U stock stock -c "SELECT 1"
```

La commande demande le mot de passe (`stock`) et affiche une table avec un `1`. Sur Windows, l'exécuter depuis SQL Shell (psql) en choisissant `localhost`, `stock` pour la base et l'utilisateur.
