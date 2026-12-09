<?php

// Étape 2 : démarrer la session (avant toute sortie), puis traiter le formulaire :
//   - charger les utilisateurs avec : $users = require __DIR__ . '/data/users.php';
//   - si l'identifiant existe et que password_verify() valide le mot de passe : mémoriser l'utilisateur
//     dans la session et rediriger vers index.php
//   - sinon : afficher un message d'erreur

require 'inc/functions.php';

?>

<?php include 'inc/menu.php' ?>

<h1>Connexion</h1>

<!-- Étape 2 : afficher ici le message d'erreur, s'il y en a un -->

<form action="login.php" method="post">
    <div>
        <label for="username">Identifiant* :</label>
        <input type="text" id="username" name="username" required>
    </div>
    <div>
        <label for="password">Mot de passe* :</label>
        <input type="password" id="password" name="password" required>
    </div>
    <div>
        <button type="submit">Se connecter</button>
    </div>
</form>
