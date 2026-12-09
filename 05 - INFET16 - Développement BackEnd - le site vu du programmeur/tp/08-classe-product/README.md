# TP8 : Classe `Product`

## Contexte

> **De :** Philippe Parrot, développeur · **Objet :** Des tableaux partout
>
> Salut,
>
> Hier j'ai écrit `$product['sale-rate']` au lieu de `$product['sale_rate']` : aucune erreur, la page affichait juste du vide, et j'ai cherché une heure. Les produits circulent partout sous forme de tableaux, et le calcul du prix soldé est à part, dans une fonction.
>
> Et si un produit était un objet, avec ses propriétés et son calcul de prix soldé ? Tu connais, ça ressemble à ce que tu as fait en Java : seule la syntaxe change. Lola est d'accord.
>
> Ph. P

Un produit n'est plus un tableau anonyme, mais un objet d'une classe `Product` qui sait calculer son prix soldé.

## Objectif

Remplacer le tableau associatif d'un produit par une classe `Product` portant ses propriétés et le calcul du prix soldé.

## Prérequis

* Séquence « POO : syntaxe PHP » ;
* le TP 7, dont le projet est repris.

## Ce qui est fourni

```text
01-depart/
  src/Product.php    la classe Product, déclarée mais vide, avec les étapes en commentaires
  index.php, add.php, inc/functions.php, data/products.json   le projet du TP 7
  login.php, contact.php, cgv.php, legals.php, inc/menu.php
```

Le projet fonctionne comme au TP 7 : il continue à manipuler des tableaux tant que les étapes ne sont pas faites.

## Travail demandé

### Mise en route

1. Dans `01-depart/`, lancer `php -S localhost:8000`.
2. Vérifier que la liste et l'ajout fonctionnent.
3. Repérer dans le code tous les endroits où un produit est lu comme un tableau (`['name']`, `['price']`...).

### Étape 1 : la classe

Dans `src/Product.php`, la classe `Product` est déclarée mais vide : y ajouter un constructeur qui reçoit `name` (texte), `category` (texte), `price` (nombre décimal) et `sale_rate` (nombre décimal) et les conserve comme propriétés publiques.

<details>
<summary>💡 Comment déclarer et initialiser les propriétés en une seule fois ?</summary>

PHP permet de déclarer les propriétés directement dans la liste des paramètres du constructeur : c'est la **promotion de propriétés**. En ajoutant `public` devant un paramètre, il devient une propriété publique, que l'on lit de l'extérieur avec `$product->name`.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [Classes et objets](https://www.php.net/manual/fr/language.oop5.php) : syntaxe générale ;
* [Promotion de propriétés dans le constructeur](https://www.php.net/manual/fr/language.oop5.decon.php#language.oop5.decon.constructor.promotion).

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
<?php

class Product
{
    // Chaque paramètre du constructeur devient une propriété de l'objet
    public function __construct(
        public string $name,
        public string $category,
        public float $price,
        public float $sale_rate,
    ) {
    }
}
```

</details>
</details>
</details>

### Étape 2 : le prix soldé

Ajouter à `Product` une méthode `getSalePrice()` qui retourne le prix soldé du produit (même calcul que la fonction `salePrice()` actuelle).

<details>
<summary>💡 Comment une méthode accède-t-elle aux propriétés de l'objet ?</summary>

Avec `$this->` : `$this->price` est la propriété `price` de l'objet courant. Le type de retour se déclare après les parenthèses : `public function getSalePrice(): float`.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
// Calcule le prix soldé : prix × (1 − taux de remise)
public function getSalePrice(): float
{
    return $this->price * (1 - $this->sale_rate);
}
```

</details>
</details>

### Étape 3 : utiliser des objets dans le projet

1. Dans `inc/functions.php`, charger la classe avec `require` et faire retourner à `loadProducts()` un tableau d'objets `Product` (un `new Product(...)` par produit du JSON).
2. Supprimer la fonction `salePrice()`.
3. Dans `index.php`, remplacer `$product['name']` par `$product->name`, etc., et `salePrice($product)` par `$product->getSalePrice()`.
4. Dans `add.php`, ajouter à la liste un objet `Product` à la place du tableau.

<details>
<summary>💡 Comment créer un objet, puis lire ses propriétés ?</summary>

`new Product(...)` crée un objet en appelant le constructeur avec les arguments dans l'ordre des paramètres. Une propriété se lit avec `->` : `$product->name`. Le tableau de produits reste un tableau PHP : il contient maintenant des objets au lieu de tableaux.

<details>
<summary>🆘 Toujours coincé ?</summary>

Dans `inc/functions.php` :

```php
// La classe Product est chargée ici : toutes les pages qui utilisent inc/functions.php la connaissent
require __DIR__ . '/../src/Product.php';

function loadProducts()
{
    $json = file_get_contents(__DIR__ . '/../data/products.json');
    $rows = json_decode($json, true);

    // Chaque tableau associatif devient un objet Product
    $products = [];
    foreach ($rows as $row) {
        $products[] = new Product($row['name'], $row['category'], $row['price'], $row['sale_rate']);
    }

    return $products;
}
```

Dans `add.php` :

```php
$products[] = new Product($name, $category, (float) $price, (float) $sale_rate);
```

Dans `index.php` : `<?= e($product->name) ?>` et `<?= $product->getSalePrice() ?>`.

</details>
</details>

### Étape 4 : vérifier l'enregistrement

Ajouter un produit par le formulaire et ouvrir `data/products.json` : le produit doit y être, comme avant, sans avoir modifié `saveProducts()`.

<details>
<summary>💡 Pourquoi <code>saveProducts()</code> marche-t-elle encore ?</summary>

`json_encode` sait transformer un objet : ses propriétés publiques deviennent les clés du JSON. C'est pour cela que les propriétés portent les mêmes noms que les clés du fichier (`sale_rate`).

</details>

### Vérifications

1. La liste affiche les mêmes produits qu'avant, avec `$is_sale_period` à `false` puis à `true` (`801 €` pour la table).
2. Un ajout valide fonctionne ; le produit apparaît dans `data/products.json` avec ses quatre clés.
3. Dans tout le projet, plus aucun `$product['...']` : `grep -rn "\['name'\]" .` ne trouve plus rien dans `index.php`.
4. Essayer de modifier une propriété (`$product->price = 0;` dans `index.php`) : lire l'erreur de PHP.

### Pour aller plus loin

1. Passer les propriétés en `private` et ajouter les accesseurs (`getName()`, `getPrice()`...) : que devient le JSON enregistré ? Que faut-il ajouter à la classe pour que `json_encode` fonctionne à nouveau (`JsonSerializable`) ?
2. Ajouter une méthode statique `Product::fromArray($row)` qui construit un produit à partir d'un tableau, et l'utiliser dans `loadProducts()`.
