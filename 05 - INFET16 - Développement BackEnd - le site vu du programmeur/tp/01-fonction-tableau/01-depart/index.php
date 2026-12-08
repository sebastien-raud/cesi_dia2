<?php

// Période de soldes : à passer à true pour tester l'affichage des prix soldés
$is_sale_period = false;

// Un produit de L'Atelier du Meuble : un tableau associatif (clé => valeur)
$product = [
    'name' => 'Table en chêne',
    'category' => 'Salle à manger',
    'price' => 890,
    'sale_rate' => 0.10,
];

// Astuce : écrire echo '<br>'; fait un saut de ligne dans la page

// Étape 1 : afficher le nom et la catégorie du produit, sous la forme "nom | catégorie"

// Étape 2 : afficher le prix du produit, sous la forme "890 €"

// Étape 3 : afficher le prix soldé, sous la forme "prix soldé : 801 €",
//           uniquement quand $is_sale_period est vrai

// Étape 4 : écrire une fonction productToString() qui reprend les étapes 1 à 3
//           et retourne le texte, puis l'afficher

// Étape 5 : déclarer un second produit (Chaise bistrot, Bar, 149 €, taux 0.20)
//           et l'afficher avec la même fonction
