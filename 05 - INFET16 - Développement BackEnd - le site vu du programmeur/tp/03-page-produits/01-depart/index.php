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
    [
        'name' => 'Tabouret d\'atelier',
        'category' => 'Bar',
        'price' => 95,
        'sale_rate' => 0.15,
    ],
    [
        'name' => 'Bibliothèque en noyer',
        'category' => 'Salon',
        'price' => 620,
        'sale_rate' => 0.10,
    ],
];

?>

<h1>Accueil</h1>

<!-- Étape 3 : afficher le nombre de produits dans ce titre, par exemple "Nos meubles (4)" -->
<h2>Nos meubles</h2>

<!-- Étape 4 : afficher "Aucun produit pour le moment." quand le tableau est vide -->
<div>

    <?php foreach ($products as $product) : ?>

        <article>
            <h3><?= $product['name'] ?></h3>
            <p class="category"><?= $product['category'] ?></p>
            <!-- Étape 1 : afficher le prix du produit à la place de XXX -->
            <p class="price">XXX €</p>
            <?php if ($is_sale_period) : ?>
                <!-- Étape 2 : afficher le prix soldé à la place de YYY -->
                <p class="sale-price">Prix soldé : YYY €</p>
            <?php endif ?>
        </article>

    <?php endforeach ?>

</div>
