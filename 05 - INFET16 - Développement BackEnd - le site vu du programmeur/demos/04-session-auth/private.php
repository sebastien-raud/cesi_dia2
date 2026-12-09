<?php
// Page protégée : réservée aux utilisateurs connectés.
session_start();

// Si la session ne contient pas d'utilisateur, on renvoie vers la connexion
if (!isset($_SESSION['user'])) {
    header('Location: /login.php');
    exit; // sans exit, le reste de la page serait quand même exécuté
}
?>
<!DOCTYPE html>
<html lang="fr">
<head><meta charset="UTF-8"><title>Zone privée</title></head>
<body>
    <h1>Zone privée</h1>
    <p>Bonjour <?= htmlspecialchars($_SESSION['user']) ?>.</p>
    <p>Identifiant de session (le seul élément stocké dans le cookie du navigateur) : <code><?= htmlspecialchars(session_id()) ?></code></p>
    <p><a href="/logout.php">Se déconnecter</a></p>
</body>
</html>
