<?php
// Livre d'or : démonstration d'une faille XSS, puis de sa correction.
// Lancer :  php -S 0.0.0.0:8000   puis ouvrir http://localhost:8000/guestbook.php
//   ?safe=0 (défaut) : affichage SANS échappement (vulnérable)
//   ?safe=1          : affichage avec htmlspecialchars (corrigé)

$file = __DIR__ . '/messages.json';
$messages = file_exists($file) ? json_decode(file_get_contents($file), true) : [];

// Enregistrement d'un message. On enregistre tel quel : on échappe à l'AFFICHAGE, pas à l'enregistrement.
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $messages[] = [
        'author' => trim($_POST['author'] ?? ''),
        'text' => trim($_POST['text'] ?? ''),
    ];
    file_put_contents($file, json_encode($messages), LOCK_EX);
    header('Location: /guestbook.php?safe=' . (int) ($_GET['safe'] ?? 0)); // redirection : un rechargement ne renvoie pas le formulaire
    exit;
}

$safe = ($_GET['safe'] ?? '0') === '1';

// Affichage sûr : les caractères < > & " ' deviennent des entités HTML (&lt; &gt; ...), affichées comme du texte
function e(string $value): string
{
    return htmlspecialchars($value, ENT_QUOTES, 'UTF-8');
}
?>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Livre d'or</title>
</head>
<body>
    <h1>Livre d'or <?= $safe ? '(version corrigée)' : '(version vulnérable)' ?></h1>
    <p>
        <a href="?safe=0">Version vulnérable</a> |
        <a href="?safe=1">Version corrigée</a>
    </p>

    <form method="post" action="?safe=<?= (int) $safe ?>">
        <p><label>Nom <input name="author"></label></p>
        <p><label>Message <input name="text" size="60"></label></p>
        <button>Envoyer</button>
    </form>

    <h2>Messages (<?= count($messages) ?>)</h2>
    <?php foreach ($messages as $message): ?>
        <p>
            <?php if ($safe): ?>
                <strong><?= e($message['author']) ?></strong> : <?= e($message['text']) ?>
            <?php else: ?>
                <strong><?= $message['author'] ?></strong> : <?= $message['text'] ?>
            <?php endif; ?>
        </p>
    <?php endforeach; ?>
</body>
</html>
