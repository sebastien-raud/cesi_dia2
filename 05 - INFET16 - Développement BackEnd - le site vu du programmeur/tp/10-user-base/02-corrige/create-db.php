<?php

// Crée la base SQLite et ses données de départ. À lancer une seule fois : php create-db.php

$path = __DIR__ . '/data/app.db';

if (file_exists($path)) {
    echo "La base existe déjà : supprimer data/app.db pour la recréer.\n";
    exit(1);
}

$pdo = new PDO('sqlite:' . $path);
$pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);

$pdo->exec('
    CREATE TABLE users (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        username TEXT NOT NULL UNIQUE,
        password_hash TEXT NOT NULL
    )
');

$pdo->exec('
    CREATE TABLE products (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        name TEXT NOT NULL,
        category TEXT NOT NULL,
        price REAL NOT NULL,
        sale_rate REAL NOT NULL DEFAULT 0
    )
');

// Utilisateur de départ : admin / atelier2026 (seul le hash est stocké)
$stmt = $pdo->prepare('INSERT INTO users (username, password_hash) VALUES (:username, :password_hash)');
$stmt->execute([
    'username' => 'admin',
    'password_hash' => password_hash('atelier2026', PASSWORD_DEFAULT),
]);

// Produits de départ
$products = [
    ['Table en chêne', 'Salle à manger', 890, 0.10],
    ['Chaise bistrot', 'Bar', 149, 0.20],
    ['Tabouret d\'atelier', 'Bar', 95, 0.15],
    ['Bibliothèque en noyer', 'Salon', 620, 0.10],
];

$stmt = $pdo->prepare('INSERT INTO products (name, category, price, sale_rate) VALUES (?, ?, ?, ?)');
foreach ($products as $product) {
    $stmt->execute($product);
}

echo "Base créée : data/app.db (1 utilisateur, " . count($products) . " produits).\n";
