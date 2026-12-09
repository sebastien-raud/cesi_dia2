<?php

require 'inc/functions.php';

// Étape 3 : si la page est appelée en POST, afficher le contenu de $_POST avec var_dump() pour vérifier
// Étape 4 : ajouter le produit à la liste, puis enregistrer la liste dans le fichier JSON

?>

<?php include 'inc/menu.php' ?>

<h1>Ajouter un produit</h1>

<!-- Étape 2 : ce formulaire ne marche pas, trouver ce qui manque -->
<form action="add.php">
    <div>
        <label for="name">Nom* :</label>
        <input type="text" id="name" placeholder="Commode en pin" required>
    </div>
    <div>
        <label for="category">Catégorie* :</label>
        <input type="text" id="category" placeholder="Chambre" required>
    </div>
    <div>
        <label for="price">Prix (€)* :</label>
        <input type="number" id="price" min="0" step="0.01" placeholder="450" required>
    </div>
    <div>
        <label for="sale_rate">Taux de remise (0 à 1)* :</label>
        <input type="number" id="sale_rate" min="0" max="1" step="0.01" value="0" required>
    </div>
    <div>
        <button type="submit">Ajouter</button>
    </div>
</form>
