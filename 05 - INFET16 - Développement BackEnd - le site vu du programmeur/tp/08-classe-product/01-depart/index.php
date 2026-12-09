<?php

// Les fonctions communes sont rangées dans un fichier à part : sans lui, la page ne peut pas fonctionner
require 'inc/functions.php';

// Période de soldes : à passer à true pour tester l'affichage des prix soldés
$is_sale_period = false;

// La liste des produits vient maintenant du fichier JSON
$products = loadProducts();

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
                <!-- Étape 3 : $product devient un objet : $product->name à la place de $product['name'],
                     et $product->getSalePrice() à la place de salePrice($product) -->
                <h3><?= e($product['name']) ?></h3>
                <p class="category"><?= e($product['category']) ?></p>
                <p class="price"><?= $product['price'] ?> €</p>
                <?php if ($is_sale_period) : ?>
                    <p class="sale-price">Prix soldé : <?= salePrice($product) ?> €</p>
                <?php endif ?>
            </article>

        <?php endforeach ?>

    </div>

<?php endif ?>
