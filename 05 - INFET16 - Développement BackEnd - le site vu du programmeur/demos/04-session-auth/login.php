<?php
// Connexion : vérifier le mot de passe, ouvrir la session.
session_start(); // toujours en tout début de page

// Utilisateurs : nom => hash (mot de passe de la démo : mistral). En vrai, ils sont en base de données.
$users = [
    'renaud' => '$2y$12$oXzoIF0dCpTUhQeUAjSsju/hGEb9wmF1JGxnxfHNVA.R9ANNmL34W',
];

$error = '';
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $username = $_POST['username'] ?? '';
    $password = $_POST['password'] ?? '';

    // Même message si l'utilisateur n'existe pas ou si le mot de passe est faux : on ne révèle pas lequel
    if (isset($users[$username]) && password_verify($password, $users[$username])) {
        session_regenerate_id(true);       // nouvel identifiant de session après connexion (contre la fixation de session)
        $_SESSION['user'] = $username;     // c'est tout ce que la session retient
        header('Location: /private.php');
        exit;
    }
    $error = 'Identifiants incorrects.';
}
?>
<!DOCTYPE html>
<html lang="fr">
<head><meta charset="UTF-8"><title>Connexion</title></head>
<body>
    <h1>Connexion</h1>
    <?php if ($error !== ''): ?>
        <p style="color: red"><?= htmlspecialchars($error) ?></p>
    <?php endif; ?>
    <form method="post">
        <p><label>Nom <input name="username"></label></p>
        <p><label>Mot de passe <input name="password" type="password"></label></p>
        <button>Se connecter</button>
    </form>
    <p>Démo : <code>renaud</code> / <code>mistral</code></p>
</body>
</html>
