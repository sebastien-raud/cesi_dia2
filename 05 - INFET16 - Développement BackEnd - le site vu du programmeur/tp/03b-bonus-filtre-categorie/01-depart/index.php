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

// Étape 1 : lire la catégorie demandée dans l'URL

// Étape 2 : construire la liste des produits à afficher (tous, ou ceux de la catégorie)

// Étape 3 : construire la liste des catégories distinctes

?>

<h1>Accueil</h1>

<!-- Étape 3 : afficher un lien "Toutes" et un lien par catégorie -->

<!-- Étape 4 : afficher la catégorie et le nombre de produits affichés, par exemple "Nos meubles : Bar (2)" -->
<h2>Nos meubles (<?= count($products) ?>)</h2>

<?php if (count($products) === 0) : ?>

    <p>Aucun produit pour le moment.</p>

<?php else : ?>

    <div>

        <!-- Étape 2 : parcourir la liste filtrée à la place de $products -->
        <?php foreach ($products as $product) : ?>

            <article>
                <h3><?= $product['name'] ?></h3>
                <p class="category"><?= $product['category'] ?></p>
                <p class="price"><?= $product['price'] ?> €</p>
                <?php if ($is_sale_period) : ?>
                    <p class="sale-price">Prix soldé : <?= $product['price'] * (1 - $product['sale_rate']) ?> €</p>
                <?php endif ?>
            </article>

        <?php endforeach ?>

    </div>

<?php endif ?>
