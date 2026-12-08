<?php

// Période de soldes : à passer à true pour tester l'affichage des prix soldés
$is_sale_period = false;

// La liste des produits : un tableau de tableaux associatifs
$products = [
    [
        'name' => 'Table en chêne',
        'category' => 'Salle à manger',
        'price' => 890,
        'sale_rate' => 0.10,
    ],
    [
        'name' => 'Chaise bistrot',
        'category' => 'Bar',
        'price' => 149,
        'sale_rate' => 0.20,
    ],
];

// Ajout d'un produit à la fin du tableau avec []
$products[] = [
    'name' => 'Tabouret d\'atelier',
    'category' => 'Bar',
    'price' => 95,
    'sale_rate' => 0.15,
];

// Ajout d'un produit avec array_push
array_push($products, [
    'name' => 'Bibliothèque en noyer',
    'category' => 'Salon',
    'price' => 620,
    'sale_rate' => 0.10,
]);

// Retourne la description d'un produit, avec son prix soldé en période de soldes
function productToString($product, $is_sale)
{
    $text = $product['name'] . ' | ' . $product['category'] . '<br>' .
        $product['price'] . ' €<br>';

    if ($is_sale) {
        $sale_price = $product['price'] * (1 - $product['sale_rate']);
        $text .= 'prix soldé : ' . $sale_price . ' €<br>';
    }

    return $text;
}

// Affichage de tous les produits, un par un
foreach ($products as $product) {
    echo productToString($product, $is_sale_period);
    echo '<br>';
}
