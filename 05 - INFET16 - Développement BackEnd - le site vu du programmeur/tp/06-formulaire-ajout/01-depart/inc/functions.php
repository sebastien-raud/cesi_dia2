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

// Enregistre le tableau de produits dans le fichier JSON (le contraire de loadProducts)
function saveProducts($products)
{
    // Étape 4 : écrire le corps de la fonction : transformer $products en JSON, puis l'écrire dans data/products.json
}
