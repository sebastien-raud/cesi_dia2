<?php
// Déconnexion : vider et détruire la session.
session_start();
$_SESSION = [];     // vide les données
session_destroy();  // supprime la session côté serveur
header('Location: /login.php');
exit;
