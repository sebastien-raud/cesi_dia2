# TP11 : `Product` en base

## Contexte

> **De :** Lola Zerty, lead développeuse · **Objet :** Les produits en base aussi
>
> Salut,
>
> Les utilisateurs sont en base, les produits sont encore dans un fichier JSON : on lit et on réécrit tout le fichier à chaque ajout, et deux ajouts simultanés risquent de s'écraser. Passons-les en base.
>
> La table `products` existe déjà et contient les quatre produits de départ. Fais comme pour `User` : `Product` reçoit la connexion et sait lire et enregistrer ses données.
>
> Lola

Les produits quittent le fichier JSON pour la base. La classe `Product` s'inspire de `User`.

## Objectif

Ajouter à `Product` les méthodes `findAll()` puis `save()`, par imitation de `User`, et supprimer le JSON.

![Couches du projet : pages, bootstrap, classes de src, connexion PDO et base SQLite](couches.svg)

Parcours attendu à la fin du TP : les pages ne connaissent plus le stockage, seules les classes de `src/` parlent à la base.

## Prérequis

* Séquence « PDO et SQLite » ;
* le TP 10, dont le projet est repris (`src/User.php`, `inc/db.php`, `inc/bootstrap.php`).

## Ce qui est fourni

```text
01-depart/
  src/User.php         le modèle à imiter
  src/Product.php      la classe Product du TP 8, avec les étapes en commentaires
  inc/bootstrap.php, inc/db.php, create-db.php   la base et son injection (TP 10)
  index.php, add.php, login.php, logout.php, ...
  inc/functions.php, inc/menu.php
  data/products.json   l'ancien stockage, à supprimer à la fin
```

## Travail demandé

### Mise en route

1. Dans `01-depart/`, créer la base : `php create-db.php`. Elle contient déjà les quatre produits dans la table `products`.
2. Lancer `php -S localhost:8000`, se connecter (`admin` / `atelier2026`) : la liste affiche toujours les produits du fichier JSON.
3. Relire `src/User.php` : c'est le modèle.

### Étape 1 : la connexion dans `Product`

1. Dans `src/Product.php`, ajouter une propriété statique pour la connexion et une méthode `setConnection()`, comme dans `User`.
2. Dans `inc/bootstrap.php`, donner la connexion à `Product` en plus de `User`, sans ouvrir deux connexions.

<details>
<summary>🆘 Toujours coincé ?</summary>

Dans `src/Product.php` :

```php
// La connexion à la base est injectée, comme pour User (voir bootstrap.php)
private static PDO $pdo;

public static function setConnection(PDO $pdo): void
{
    self::$pdo = $pdo;
}
```

Dans `inc/bootstrap.php` :

```php
// La connexion est créée une seule fois, puis donnée aux classes
$pdo = connectDb();
User::setConnection($pdo);
Product::setConnection($pdo);
```

</details>

### Étape 2 : lire tous les produits

Écrire dans `Product` la méthode statique `findAll()` : elle lit la table `products` et retourne un tableau d'objets `Product`, dans l'ordre de création.

<details>
<summary>💡 Comment s'inspirer de <code>User::findByUsername()</code> ?</summary>

La requête n'a pas de paramètre ici : inutile de la préparer, `query()` suffit. `fetchAll()` retourne toutes les lignes en tableaux associatifs (le mode de lecture est réglé dans `inc/db.php`). Il reste à transformer chaque ligne en objet `Product`, comme `loadProducts()` le faisait avec le JSON.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`PDO::query`](https://www.php.net/manual/fr/pdo.query.php) : exécuter une requête sans paramètre ;
* [`PDOStatement::fetchAll`](https://www.php.net/manual/fr/pdostatement.fetchall.php) : récupérer toutes les lignes.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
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
```

</details>
</details>
</details>

### Étape 3 : afficher la liste depuis la base

Dans `index.php`, remplacer `loadProducts()` par `Product::findAll()`. La liste affiche les mêmes quatre produits, désormais lus en base.

### Étape 4 : enregistrer un produit

1. Écrire dans `Product` la méthode `save()` qui insère le produit dans la table `products`.
2. Dans `add.php`, remplacer l'ajout dans un tableau et `saveProducts()` par la création d'un objet `Product` suivie de `$product->save()`.

<details>
<summary>💡 Quelle requête utiliser ?</summary>

Un `INSERT` préparé : les valeurs ne sont jamais collées dans le texte SQL, mais passées au `execute()`. Les valeurs sont celles de l'objet courant (`$this->name`...).

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [Requêtes préparées](https://www.php.net/manual/fr/pdo.prepared-statements.php) : paramètres nommés `:name`.

<details>
<summary>🆘 Toujours coincé ?</summary>

Dans `src/Product.php` :

```php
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
```

Dans `add.php` :

```php
// Un formulaire envoie tout sous forme de texte : on convertit les nombres
$product = new Product($name, $category, (float) $price, (float) $sale_rate);

// Le produit sait s'enregistrer lui-même en base
$product->save();
```

</details>
</details>
</details>

### Étape 5 : nettoyer

1. Supprimer `loadProducts()` et `saveProducts()` de `inc/functions.php`.
2. Charger `src/Product.php` dans `inc/bootstrap.php` (avec `src/User.php`), et non plus dans `inc/functions.php`.
3. Supprimer `data/products.json`.

### Vérifications

1. La liste affiche les quatre produits de départ, lus en base.
2. Ajouter un produit : il apparaît dans la liste, et reste après un redémarrage du serveur.
3. `data/products.json` n'existe plus ; `loadProducts` et `saveProducts` n'apparaissent plus dans le code (`grep -rn "loadProducts\|saveProducts" .`).
4. Ajouter un produit dont le nom contient une apostrophe (`L'armoire`) : aucune erreur SQL, le nom s'affiche correctement.

### Pour aller plus loin

1. Ouvrir `data/app.db` avec un client SQLite : retrouver les produits ajoutés, avec `SELECT * FROM products;`.
2. Ajouter à `Product` une méthode statique `count()` qui retourne le nombre de produits avec `SELECT COUNT(*)`, et l'utiliser dans le titre de la liste.
