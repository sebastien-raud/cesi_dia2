<?php

session_start();

// Détruit la session côté serveur : l'utilisateur n'est plus connecté
session_destroy();

header('Location: login.php');
exit;
