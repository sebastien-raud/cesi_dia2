<?php

require 'inc/functions.php';

$message = '';

// La page est appelée en POST quand le formulaire est envoyé
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $products = loadProducts();

    // Un formulaire envoie tout sous forme de texte : on convertit les nombres
    $products[] = [
        'name' => $_POST['name'],
        'category' => $_POST['category'],
        'price' => (float) $_POST['price'],
        'sale_rate' => (float) $_POST['sale_rate'],
    ];

    saveProducts($products);

    $message = 'Produit ajouté.';
}

?>

<?php include 'inc/menu.php' ?>

<h1>Ajouter un produit</h1>

<?php if ($message !== '') : ?>
    <p><?= $message ?></p>
<?php endif ?>

<!-- method="post" et l'attribut name de chaque champ sont indispensables -->
<form action="add.php" method="post">
    <div>
        <label for="name">Nom* :</label>
        <input type="text" id="name" name="name" placeholder="Commode en pin" required>
    </div>
    <div>
        <label for="category">Catégorie* :</label>
        <input type="text" id="category" name="category" placeholder="Chambre" required>
    </div>
    <div>
        <label for="price">Prix (€)* :</label>
        <input type="number" id="price" name="price" min="0" step="0.01" placeholder="450" required>
    </div>
    <div>
        <label for="sale_rate">Taux de remise (0 à 1)* :</label>
        <input type="number" id="sale_rate" name="sale_rate" min="0" max="1" step="0.01" value="0" required>
    </div>
    <div>
        <button type="submit">Ajouter</button>
    </div>
</form>
