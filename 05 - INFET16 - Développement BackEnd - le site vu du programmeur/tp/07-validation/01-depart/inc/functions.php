<?php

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

// Étape 2 : écrire une fonction e($value) qui échappe une valeur avant de l'afficher dans la page

// Enregistre le tableau de produits dans le fichier JSON
function saveProducts($products)
{
    // JSON_PRETTY_PRINT : fichier lisible ; JSON_UNESCAPED_UNICODE : les accents restent des accents
    $json = json_encode($products, JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE);

    file_put_contents(__DIR__ . '/../data/products.json', $json);
}
