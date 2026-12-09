<?php

class Product
{
    // Promotion de propriétés : chaque paramètre du constructeur devient une propriété de l'objet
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
