<?php

// Session, fonctions communes et connexion à la base : tout est chargé par inc/bootstrap.php
require 'inc/bootstrap.php';

// Page réservée aux utilisateurs connectés
requireLogin();

// Valeurs affichées dans le formulaire : vides à la première visite, saisies ensuite
$name = '';
$category = '';
$price = '';
$sale_rate = '0';

// Un message par erreur de saisie
$errors = [];

// La page est appelée en POST quand le formulaire est envoyé
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    // ?? '' : valeur vide si le champ n'est pas envoyé (le HTML est contournable)
    $name = trim($_POST['name'] ?? '');
    $category = trim($_POST['category'] ?? '');
    $price = $_POST['price'] ?? '';
    $sale_rate = $_POST['sale_rate'] ?? '';

    // Validation côté serveur : les contrôles du navigateur ne protègent de rien
    if ($name === '') {
        $errors[] = 'Le nom est obligatoire.';
    } elseif (strlen($name) > 100) {
        // strlen compte des octets : un accent en vaut 2, la limite reste approximative
        $errors[] = 'Le nom ne doit pas dépasser 100 caractères.';
    }

    if ($category === '') {
        $errors[] = 'La catégorie est obligatoire.';
    }

    if (!is_numeric($price) || $price < 0) {
        $errors[] = 'Le prix doit être un nombre positif ou nul.';
    }

    if (!is_numeric($sale_rate) || $sale_rate < 0 || $sale_rate > 1) {
        $errors[] = 'Le taux de remise doit être un nombre compris entre 0 et 1.';
    }

    // Enregistrement seulement si tout est valide
    if (count($errors) === 0) {
        // Étape 4 : à la place de loadProducts() et saveProducts(), créer un objet Product et appeler sa méthode save()
        $products = loadProducts();

        // Un formulaire envoie tout sous forme de texte : on convertit les nombres
        $products[] = new Product($name, $category, (float) $price, (float) $sale_rate);

        saveProducts($products);

        // Redirection : recharger la page ne renvoie plus le formulaire
        header('Location: index.php');
        exit;
    }
}

?>

<?php include 'inc/menu.php' ?>

<h1>Ajouter un produit</h1>

<?php if (count($errors) > 0) : ?>
    <ul>
        <?php foreach ($errors as $error) : ?>
            <li><?= $error ?></li>
        <?php endforeach ?>
    </ul>
<?php endif ?>

<!-- La valeur saisie est remise dans le champ, échappée avec e() -->
<form action="add.php" method="post">
    <div>
        <label for="name">Nom* :</label>
        <input type="text" id="name" name="name" value="<?= e($name) ?>" placeholder="Commode en pin" required>
    </div>
    <div>
        <label for="category">Catégorie* :</label>
        <input type="text" id="category" name="category" value="<?= e($category) ?>" placeholder="Chambre" required>
    </div>
    <div>
        <label for="price">Prix (€)* :</label>
        <input type="number" id="price" name="price" value="<?= e($price) ?>" min="0" step="0.01" placeholder="450" required>
    </div>
    <div>
        <label for="sale_rate">Taux de remise (0 à 1)* :</label>
        <input type="number" id="sale_rate" name="sale_rate" value="<?= e($sale_rate) ?>" min="0" max="1" step="0.01" required>
    </div>
    <div>
        <button type="submit">Ajouter</button>
    </div>
</form>
