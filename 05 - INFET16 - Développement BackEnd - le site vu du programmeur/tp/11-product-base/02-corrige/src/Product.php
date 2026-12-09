<?php

class Product
{
    // La connexion à la base est injectée, comme pour User (voir bootstrap.php)
    private static PDO $pdo;

    public function __construct(
        public string $name,
        public string $category,
        public float $price,
        public float $sale_rate,
    ) {
    }

    public static function setConnection(PDO $pdo): void
    {
        self::$pdo = $pdo;
    }

    // Lit tous les produits en base, dans l'ordre de création
    public static function findAll(): array
    {
        $rows = self::$pdo->query('SELECT name, category, price, sale_rate FROM products ORDER BY id')->fetchAll();

        // Chaque ligne de la table devient un objet Product
        $products = [];
        foreach ($rows as $row) {
            $products[] = new Product($row['name'], $row['category'], $row['price'], $row['sale_rate']);
        }

        return $products;
    }

    // Enregistre ce produit en base
    public function save(): void
    {
        // Requête préparée : les valeurs sont transmises à part, jamais collées dans le SQL
        $stmt = self::$pdo->prepare(
            'INSERT INTO products (name, category, price, sale_rate) VALUES (:name, :category, :price, :sale_rate)'
        );
        $stmt->execute([
            'name' => $this->name,
            'category' => $this->category,
            'price' => $this->price,
            'sale_rate' => $this->sale_rate,
        ]);
    }

    // Calcule le prix soldé : prix × (1 − taux de remise)
    public function getSalePrice(): float
    {
        return $this->price * (1 - $this->sale_rate);
    }
}
