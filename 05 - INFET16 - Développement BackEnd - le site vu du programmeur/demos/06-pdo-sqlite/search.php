<?php
// Rechercher un album par son titre : php search.php "Mistral"
// Compare deux écritures de la même requête : concaténée (dangereuse) et préparée.
// Les albums non publiés ne doivent JAMAIS apparaître.

$term = $argv[1] ?? 'Mistral';

$pdo = new PDO('sqlite:' . __DIR__ . '/data/app.db');
$pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
$pdo->setAttribute(PDO::ATTR_DEFAULT_FETCH_MODE, PDO::FETCH_ASSOC); // tableaux associatifs par défaut

echo "Recherche : $term" . PHP_EOL . PHP_EOL;

// 1. VERSION DANGEREUSE : la saisie est collée dans le texte SQL
$sql = "SELECT title, year FROM albums WHERE published = 1 AND title LIKE '%$term%'";
echo '[concaténée] ' . $sql . PHP_EOL;
try {
    foreach ($pdo->query($sql)->fetchAll() as $row) {
        echo "  - {$row['title']} ({$row['year']})" . PHP_EOL;
    }
} catch (PDOException $e) {
    echo '  Erreur SQL : ' . $e->getMessage() . PHP_EOL;
}

echo PHP_EOL;

// 2. VERSION SÛRE : requête préparée, la saisie est envoyée à part et traitée comme une valeur
$statement = $pdo->prepare('SELECT title, year FROM albums WHERE published = 1 AND title LIKE ?');
$statement->execute(['%' . $term . '%']);
echo '[préparée]   ' . $statement->queryString . PHP_EOL;
foreach ($statement->fetchAll() as $row) {
    echo "  - {$row['title']} ({$row['year']})" . PHP_EOL;
}
