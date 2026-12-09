<?php

// Étape 3 : charger la classe Product avec require, puis faire retourner à loadProducts()
//           un tableau d'objets Product au lieu d'un tableau de tableaux
// Étape 3 : supprimer la fonction salePrice(), remplacée par la méthode getSalePrice() de Product

// Lit les produits dans le fichier JSON et les retourne sous forme de tableau
function loadProducts()
{
    // __DIR__ est le dossier de ce fichier : le chemin ne dépend pas de l'endroit où on lance le serveur
    $json = file_get_contents(__DIR__ . '/../data/products.json');

    // true : on obtient des tableaux associatifs (et non des objets)
    return json_decode($json, true);
}

// Calcule le prix soldé d'un produit à partir de son prix et de son taux de remise
function salePrice($product)
{
    return $product['price'] * (1 - $product['sale_rate']);
}

// Échappe une valeur avant de l'afficher dans la page : <script> devient du texte inoffensif
function e($value)
{
    return htmlspecialchars($value, ENT_QUOTES, 'UTF-8');
}

// Enregistre le tableau de produits dans le fichier JSON
function saveProducts($products)
{
    // JSON_PRETTY_PRINT : fichier lisible ; JSON_UNESCAPED_UNICODE : les accents restent des accents
    $json = json_encode($products, JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE);

    file_put_contents(__DIR__ . '/../data/products.json', $json);
}
