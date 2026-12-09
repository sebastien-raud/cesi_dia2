<?php
// Un cookie : une petite donnée stockée dans le navigateur, renvoyée à chaque requête.
// php -S 0.0.0.0:8000  puis http://localhost:8000/cookie.php

// $_COOKIE contient les cookies envoyés par le navigateur avec cette requête
$visits = (int) ($_COOKIE['visits'] ?? 0) + 1;

// setcookie : AVANT toute sortie (c'est un en-tête HTTP). Durée : 1 heure.
// httponly : le cookie est invisible pour JavaScript (limite le vol par XSS)
setcookie('visits', (string) $visits, [
    'expires' => time() + 3600,
    'path' => '/',
    'httponly' => true,
    'samesite' => 'Lax',
]);
?>
<!DOCTYPE html>
<html lang="fr">
<head><meta charset="UTF-8"><title>Cookie</title></head>
<body>
    <p>Visite numéro <?= $visits ?>.</p>
    <p>Le compteur est dans le navigateur : l'utilisateur peut le modifier (outils de développement, onglet Application).
       Ne jamais y mettre une donnée sensible sans protection.</p>
</body>
</html>
