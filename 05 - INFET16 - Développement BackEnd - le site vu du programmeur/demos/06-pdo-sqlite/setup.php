<?php
// Création de la base SQLite : php setup.php
// Le fichier data/app.db est créé s'il n'existe pas (SQLite n'a pas de serveur : une base = un fichier).

if (!is_dir(__DIR__ . '/data')) {
    mkdir(__DIR__ . '/data');
}

$pdo = new PDO('sqlite:' . __DIR__ . '/data/app.db');
// Sans ce mode, une erreur SQL renvoie false en silence : avec lui, PDO lève une exception
$pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);

$pdo->exec('DROP TABLE IF EXISTS albums');
$pdo->exec('CREATE TABLE albums (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    year INTEGER NOT NULL,
    published INTEGER NOT NULL DEFAULT 1
)');

// Requête préparée : le ? est remplacé par une valeur envoyée à part, jamais collée dans le SQL
$insert = $pdo->prepare('INSERT INTO albums (title, year, published) VALUES (?, ?, ?)');
$insert->execute(['Amoureux de Paname', 1975, 1]);
$insert->execute(['Laisse Béton (Place de ma Mob)', 1977, 1]);
$insert->execute(['Marche à l\'ombre', 1980, 1]);
$insert->execute(['Mistral gagnant', 1985, 1]);
$insert->execute(['Brouillon interne (non publié)', 2030, 0]);

echo 'Base créée : ' . $pdo->query('SELECT COUNT(*) FROM albums')->fetchColumn() . ' lignes.' . PHP_EOL;
