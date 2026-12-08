<?php

// Période de soldes : à passer à true pour tester l'affichage des prix soldés
$is_sale_period = false;

// Étape 1 : lire le fichier data/products.json et le transformer en tableau $products
// (pour l'instant le tableau est vide : la page affiche "Aucun produit pour le moment.")
$products = [];

// Étape 2 : déplacer cette lecture dans une fonction loadProducts() du fichier inc/functions.php,
// charger ce fichier avec require, puis écrire ici : $products = loadProducts();

?>

<?php include 'inc/menu.php' ?>

<h1>Accueil</h1>

<h2>Nos meubles (<?= count($products) ?>)</h2>

<?php if (count($products) === 0) : ?>

    <p>Aucun produit pour le moment.</p>

<?php else : ?>

    <div>

        <?php foreach ($products as $product) : ?>

            <article>
                <h3><?= $product['name'] ?></h3>
                <p class="category"><?= $product['category'] ?></p>
                <p class="price"><?= $product['price'] ?> €</p>
                <?php if ($is_sale_period) : ?>
                    <!-- Étape 3 : remplacer ce calcul par un appel à une fonction salePrice($product) de inc/functions.php -->
                    <p class="sale-price">Prix soldé : <?= $product['price'] * (1 - $product['sale_rate']) ?> €</p>
                <?php endif ?>
            </article>

        <?php endforeach ?>

    </div>

<?php endif ?>
