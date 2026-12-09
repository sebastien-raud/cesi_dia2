<?php include 'inc/menu.php' ?>

<h1>Connexion</h1>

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
