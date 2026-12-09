<?php

// Crée la connexion à la base SQLite
function connectDb(): PDO
{
    $path = __DIR__ . '/../data/app.db';

    // Sans ce contrôle, PDO créerait une base vide au lieu de signaler l'oubli
    if (!file_exists($path)) {
        throw new RuntimeException('Base de données absente : lancer « php create-db.php ».');
    }

    $pdo = new PDO('sqlite:' . $path);

    // Les erreurs SQL deviennent des exceptions, les lignes sont lues en tableaux associatifs
    $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
    $pdo->setAttribute(PDO::ATTR_DEFAULT_FETCH_MODE, PDO::FETCH_ASSOC);

    return $pdo;
}
