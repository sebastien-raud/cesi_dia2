<?php

// Échappe une valeur avant de l'afficher dans la page : <script> devient du texte inoffensif
function e($value)
{
    return htmlspecialchars($value, ENT_QUOTES, 'UTF-8');
}

// Réserve une page aux utilisateurs connectés : sinon, redirection vers la connexion
// (session_start() doit avoir été appelé avant)
function requireLogin()
{
    if (!isset($_SESSION['user'])) {
        header('Location: login.php');
        exit;
    }
}
