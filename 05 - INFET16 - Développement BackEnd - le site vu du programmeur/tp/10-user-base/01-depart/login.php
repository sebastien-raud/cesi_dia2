<?php

// Session, fonctions communes et connexion à la base : tout est chargé par inc/bootstrap.php
require 'inc/bootstrap.php';

// Étape 3 : remplacer la lecture de data/users.php par User::findByUsername()
$users = require __DIR__ . '/data/users.php';

$username = '';
$error = '';

// La page est appelée en POST quand le formulaire est envoyé
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $username = trim($_POST['username'] ?? '');
    $password = $_POST['password'] ?? '';

    // Même message si l'identifiant est inconnu ou si le mot de passe est faux : on ne révèle rien
    if (isset($users[$username]) && password_verify($password, $users[$username])) {
        // Nouvel identifiant de session après la connexion (protège de la fixation de session)
        session_regenerate_id(true);
        $_SESSION['user'] = $username;

        header('Location: index.php');
        exit;
    }

    $error = 'Identifiant ou mot de passe incorrect.';
}

?>

<?php include 'inc/menu.php' ?>

<h1>Connexion</h1>

<?php if ($error !== '') : ?>
    <p><?= $error ?></p>
<?php endif ?>

<form action="login.php" method="post">
    <div>
        <label for="username">Identifiant* :</label>
        <input type="text" id="username" name="username" value="<?= e($username) ?>" required>
    </div>
    <div>
        <label for="password">Mot de passe* :</label>
        <input type="password" id="password" name="password" required>
    </div>
    <div>
        <button type="submit">Se connecter</button>
    </div>
</form>
