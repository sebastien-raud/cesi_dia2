<?php
// PHP dans une page HTML : à servir avec  php -S 0.0.0.0:8000  puis ouvrir http://localhost:8000/html.php
// Tout ce qui est hors des balises PHP ouvrantes et fermantes est envoyé tel quel au navigateur.

$artist = 'Renaud';
$albums = [
    ['title' => 'Amoureux de Paname', 'year' => 1975],
    ['title' => 'Laisse Béton (Place de ma Mob)', 'year' => 1977],
    ['title' => 'Marche à l\'ombre', 'year' => 1980],
    ['title' => 'Mistral gagnant', 'year' => 1985],
    ['title' => 'Renaud', 'year' => 2016],
];
$showYears = true;
?>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Discographie de <?= $artist ?></title>
</head>
<body>
    <!-- La balise courte "égal" est un raccourci pour afficher une valeur (équivalent de echo) -->
    <h1><?= $artist ?></h1>
    <p>Nombre d'albums : <?= count($albums) ?></p>

    <?php if (count($albums) === 0): ?>
        <p>Aucun album.</p>
    <?php else: ?>
        <ul>
            <?php foreach ($albums as $album): ?>
                <li>
                    <?= htmlspecialchars($album['title']) ?>
                    <?php if ($showYears): ?>(<?= $album['year'] ?>)<?php endif; ?>
                </li>
            <?php endforeach; ?>
        </ul>
    <?php endif; ?>
    <!-- Syntaxe alternative (if: ... endif; foreach: ... endforeach;) : pas d'accolades au milieu du HTML -->
</body>
</html>
