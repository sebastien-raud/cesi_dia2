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

// La catégorie demandée dans l'URL, ou null si le paramètre est absent
$category = $_GET['category'] ?? null;

// Tous les produits, ou seulement ceux de la catégorie demandée
$filtered = $category === null
    ? $products
    : array_filter($products, fn($product) => $product['category'] === $category);

// Les catégories, sans doublon
$categories = array_unique(array_column($products, 'category'));

?>

<h1>Accueil</h1>

<nav>
    <a href="./">Toutes</a>
    <?php foreach ($categories as $name) : ?>
        <a href="?category=<?= urlencode($name) ?>"><?= $name ?></a>
    <?php endforeach ?>
</nav>

<h2>
    Nos meubles
    <?php if ($category !== null) : ?>
        : <?= htmlspecialchars($category) ?>
    <?php endif ?>
    (<?= count($filtered) ?>)
</h2>

<?php if (count($filtered) === 0) : ?>

    <p>Aucun produit pour le moment.</p>

<?php else : ?>

    <div>

        <?php foreach ($filtered as $product) : ?>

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
