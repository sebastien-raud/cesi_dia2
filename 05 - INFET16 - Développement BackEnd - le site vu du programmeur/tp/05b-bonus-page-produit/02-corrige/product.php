<?php

require 'inc/functions.php';

// Période de soldes : à passer à true pour tester l'affichage des prix soldés
$is_sale_period = false;

// L'identifiant demandé dans l'URL, converti en entier : 0 s'il est absent ou invalide
$id = (int) ($_GET['id'] ?? 0);

// Le produit demandé, ou null s'il n'existe pas
$product = findProduct($id);

// Un produit introuvable : le navigateur doit recevoir un code 404, pas un 200
if ($product === null) {
    http_response_code(404);
}

?>

<?php include 'inc/menu.php' ?>

<?php if ($product === null) : ?>

    <h1>Produit introuvable</h1>

    <p>Aucun produit ne porte le numéro <?= $id ?>.</p>

<?php else : ?>

    <h1><?= $product['name'] ?></h1>

    <p class="category"><?= $product['category'] ?></p>
    <p class="price"><?= $product['price'] ?> €</p>
    <?php if ($is_sale_period) : ?>
        <p class="sale-price">Prix soldé : <?= salePrice($product) ?> €</p>
    <?php endif ?>

<?php endif ?>

<p><a href="index.php">Retour à la liste</a></p>
