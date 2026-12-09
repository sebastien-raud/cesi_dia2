<?php

class Product
{
    // Promotion de propriétés : chaque paramètre du constructeur devient une propriété de l'objet
    // Étape 1 : sur le modèle de User, ajouter une propriété statique $pdo et la méthode setConnection()
    // Étape 2 : écrire la méthode statique findAll() qui retourne un tableau de Product lus dans la table products
    // Étape 4 : écrire la méthode save() qui insère ce produit dans la table products

    public function __construct(
        public string $name,
        public string $category,
        public float $price,
        public float $sale_rate,
    ) {
    }

    // Calcule le prix soldé : prix × (1 − taux de remise)
    public function getSalePrice(): float
    {
        return $this->price * (1 - $this->sale_rate);
    }
}
