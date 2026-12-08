<?php

// Période de soldes : à passer à true pour tester l'affichage des prix soldés
$is_sale_period = false;

// Des produits de L'Atelier du Meuble : des tableaux associatifs (clé => valeur)
$product = [
    'name' => 'Table en chêne',
    'category' => 'Salle à manger',
    'price' => 890,
    'sale_rate' => 0.10,
];

$other_product = [
    'name' => 'Chaise bistrot',
    'category' => 'Bar',
    'price' => 149,
    'sale_rate' => 0.20,
];

// Retourne la description d'un produit, avec son prix soldé en période de soldes ;
// $product et $is_sale sont les paramètres, les valeurs passées à l'appel sont les arguments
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

echo productToString($product, $is_sale_period);
echo '<br>';
echo productToString($other_product, $is_sale_period);

// Étape 1 : regrouper les deux produits dans un seul tableau $products
//           (supprimer les variables $product et $other_product)

// Étape 2 : afficher le premier produit, puis le second, à partir du tableau

// Étape 3 : afficher tous les produits d'un coup, avec une boucle

// Étape 4 : ajouter deux produits au tableau, après sa déclaration,
//           puis vérifier que la boucle affiche les quatre
