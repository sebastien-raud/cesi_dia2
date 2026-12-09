<?php

// Session, fonctions communes et connexion à la base : tout est chargé par inc/bootstrap.php
require 'inc/bootstrap.php';

// Page réservée aux utilisateurs connectés
requireLogin();

// Période de soldes : à passer à true pour tester l'affichage des prix soldés
$is_sale_period = false;

// Étape 3 : lire les produits avec Product::findAll() à la place de loadProducts()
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
                <h3><?= e($product->name) ?></h3>
                <p class="category"><?= e($product->category) ?></p>
                <p class="price"><?= $product->price ?> €</p>
                <?php if ($is_sale_period) : ?>
                    <p class="sale-price">Prix soldé : <?= $product->getSalePrice() ?> €</p>
                <?php endif ?>
            </article>

        <?php endforeach ?>

    </div>

<?php endif ?>
