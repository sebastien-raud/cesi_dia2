<?php

// La classe Product est chargée ici : toutes les pages qui utilisent functions.php la connaissent
require __DIR__ . '/../src/Product.php';

// Étape 5 : supprimer loadProducts() et saveProducts(), puis data/products.json
// (charger src/Product.php dans inc/bootstrap.php plutôt qu'ici)

// Lit les produits dans le fichier JSON et les retourne sous forme de tableau d'objets Product
function loadProducts()
{
    // __DIR__ est le dossier de ce fichier : le chemin ne dépend pas de l'endroit où on lance le serveur
    $json = file_get_contents(__DIR__ . '/../data/products.json');

    // true : on obtient des tableaux associatifs (et non des objets)
    $rows = json_decode($json, true);

    // Chaque tableau associatif devient un objet Product
    $products = [];
    foreach ($rows as $row) {
        $products[] = new Product($row['name'], $row['category'], $row['price'], $row['sale_rate']);
    }

    return $products;
}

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

// Enregistre le tableau de produits dans le fichier JSON
function saveProducts($products)
{
    // json_encode sait transformer des objets : leurs propriétés publiques deviennent les clés du JSON
    // JSON_PRETTY_PRINT : fichier lisible ; JSON_UNESCAPED_UNICODE : les accents restent des accents
    $json = json_encode($products, JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE);

    file_put_contents(__DIR__ . '/../data/products.json', $json);
}
