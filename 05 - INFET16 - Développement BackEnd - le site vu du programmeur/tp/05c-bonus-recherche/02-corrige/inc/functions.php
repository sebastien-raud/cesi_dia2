<?php

// Lit les produits dans le fichier JSON et les retourne sous forme de tableau
function loadProducts()
{
    // __DIR__ est le dossier de ce fichier : le chemin ne dépend pas de l'endroit où on lance le serveur
    $json = file_get_contents(__DIR__ . '/../data/products.json');

    // true : on obtient des tableaux associatifs (et non des objets)
    return json_decode($json, true);
}

// Retourne les produits dont le nom ou la catégorie contient $term, sans tenir compte de la casse
function searchProducts($term)
{
    // mb_stripos et non stripos : stripos ne connaît que les majuscules sans accent, « CHÊNE » ne trouverait pas « chêne »
    return array_filter(
        loadProducts(),
        fn($product) => mb_stripos($product['name'], $term) !== false
            || mb_stripos($product['category'], $term) !== false
    );
}

// Calcule le prix soldé d'un produit à partir de son prix et de son taux de remise
function salePrice($product)
{
    return $product['price'] * (1 - $product['sale_rate']);
}
