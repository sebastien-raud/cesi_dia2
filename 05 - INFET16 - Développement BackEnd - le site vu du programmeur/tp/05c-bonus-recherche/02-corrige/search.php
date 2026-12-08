<?php

require 'inc/functions.php';

// Période de soldes : à passer à true pour tester l'affichage des prix soldés
$is_sale_period = false;

// Le terme cherché, sans espaces autour, ou une chaîne vide si le paramètre est absent
$term = trim($_GET['q'] ?? '');

// Pas de recherche sans terme
$results = $term === '' ? [] : searchProducts($term);

?>

<?php include 'inc/menu.php' ?>

<h1>Recherche</h1>

<?php if ($term === '') : ?>

    <p>Saisissez un terme dans le champ de recherche.</p>

<?php else : ?>

    <!-- Le terme vient de l'URL : on l'échappe avant de l'afficher -->
    <h2>Résultats pour « <?= htmlspecialchars($term) ?> » (<?= count($results) ?>)</h2>

    <?php if (count($results) === 0) : ?>

        <p>Aucun produit ne correspond à votre recherche.</p>

    <?php else : ?>

        <div>

            <?php foreach ($results as $product) : ?>

                <article>
                    <h3><?= $product['name'] ?></h3>
                    <p class="category"><?= $product['category'] ?></p>
                    <p class="price"><?= $product['price'] ?> €</p>
                    <?php if ($is_sale_period) : ?>
                        <p class="sale-price">Prix soldé : <?= salePrice($product) ?> €</p>
                    <?php endif ?>
                </article>

            <?php endforeach ?>

        </div>

    <?php endif ?>

<?php endif ?>
