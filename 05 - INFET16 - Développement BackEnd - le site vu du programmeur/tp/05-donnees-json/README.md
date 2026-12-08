# TP5 : Données en JSON et `require`

## Contexte

> **De :** Lola Zerty, lead développeuse · **Objet :** Les données ne vont pas dans le code
>
> Salut,
>
> Tant que les produits sont écrits dans `index.php`, il faut modifier le code pour changer un prix : ce n'est pas sérieux. J'ai mis les produits dans un fichier JSON, il faut maintenant les lire.
>
> Profites-en pour ranger les fonctions dans un fichier à part, on en aura besoin dans d'autres pages.
>
> J'ai aussi fait un peu de rangement : `data/` contient les données et `inc/` les fichiers inclus par les pages. Le menu y est déjà (`inc/menu.php`), mets-y aussi tes fonctions.
>
> Lola

Les données sortent du code, et le code se découpe en fichiers.

## Objectif

Sortir les données du code et découper le code avec `require`.

## Prérequis

* Séquence « JSON et fichiers » ;
* le TP 4, dont les pages sont reprises.

## Ce qui est fourni

```text
01-depart/
  index.php          la page produits : le tableau de produits a disparu
  contact.php        la page de contact
  cgv.php            les CGV
  legals.php         les mentions légales
  inc/menu.php       le menu commun, inclus par chaque page
  data/products.json les produits, au format JSON
```

## Travail demandé

### Mise en route

1. Dans `01-depart/`, lancer `php -S localhost:8000`.
2. Ouvrir <http://localhost:8000/index.php> : `Aucun produit pour le moment.` s'affiche, puisque le tableau est vide.
3. Ouvrir `data/products.json` : repérer les ressemblances avec un tableau PHP (liste de produits, clés, valeurs).

### Étape 1 : lire le fichier JSON

Dans `index.php`, lire `data/products.json` et le transformer en tableau PHP dans `$products`. Les produits doivent apparaître dans la page.

<details>
<summary>💡 Comment lire un fichier, puis transformer du JSON en tableau ?</summary>

Deux fonctions PHP : l'une lit le contenu d'un fichier sous forme de texte, l'autre transforme un texte JSON en tableau. Pour obtenir des tableaux associatifs (comme `$product['name']`), il faut un second paramètre.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`file_get_contents`](https://www.php.net/manual/fr/function.file-get-contents.php) : lire un fichier dans une chaîne ;
* [`json_decode`](https://www.php.net/manual/fr/function.json-decode.php) : décoder un JSON ; le second paramètre `true` donne des tableaux associatifs ;
* [`__DIR__`](https://www.php.net/manual/fr/language.constants.magic.php) : le dossier du fichier courant.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
// __DIR__ : le dossier du fichier courant, pour un chemin toujours correct
$json = file_get_contents(__DIR__ . '/data/products.json');

// true : on obtient des tableaux associatifs
$products = json_decode($json, true);
```

</details>
</details>
</details>

### Étape 2 : ranger la lecture dans `inc/functions.php`

1. Créer `inc/functions.php` avec une fonction `loadProducts()` qui lit le fichier JSON et retourne le tableau des produits.
2. Dans `index.php`, charger ce fichier avec `require`, puis récupérer les produits avec `$products = loadProducts();`. Supprimer la lecture écrite à l'étape 1.

La page doit s'afficher comme avant.

<details>
<summary>💡 Comment utiliser une fonction écrite dans un autre fichier ?</summary>

Un fichier PHP qui ne contient que des fonctions n'affiche rien : il suffit de le charger avec `require` avant d'appeler ses fonctions. Un fichier qui ne contient que du PHP commence par `<?php` et n'a pas besoin de balise de fin.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`require`](https://www.php.net/manual/fr/function.require.php) : inclure un fichier, avec une erreur fatale s'il manque.

<details>
<summary>🆘 Toujours coincé ?</summary>

`inc/functions.php` :

```php
<?php

// Lit les produits dans le fichier JSON et les retourne sous forme de tableau
function loadProducts()
{
    // __DIR__ est maintenant le dossier inc/ : '..' remonte d'un niveau, vers le dossier du projet
    $json = file_get_contents(__DIR__ . '/../data/products.json');

    return json_decode($json, true);
}
```

En haut de `index.php` :

```php
// Les fonctions communes sont rangées dans un fichier à part
require 'inc/functions.php';

$products = loadProducts();
```

</details>
</details>
</details>

### Étape 3 : le prix soldé dans une fonction

Ajouter à `inc/functions.php` une fonction `salePrice($product)` qui retourne le prix soldé d'un produit, et l'utiliser dans `index.php` à la place du calcul écrit dans la page. Tester avec `$is_sale_period` à `true`.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
// Calcule le prix soldé d'un produit à partir de son prix et de son taux de remise
function salePrice($product)
{
    return $product['price'] * (1 - $product['sale_rate']);
}
```

Dans la page : `Prix soldé : <?= salePrice($product) ?> €`.

</details>

### Vérifications

1. La page affiche les quatre produits, lus dans `data/products.json`.
2. Modifier un prix dans `data/products.json` (sans toucher au PHP) : la page affiche la nouvelle valeur.
3. Avec `$is_sale_period` à `true`, le prix soldé de la table est `801 €`.
4. Le projet compte maintenant `index.php`, `contact.php`, `cgv.php`, `legals.php`, `inc/menu.php`, `inc/functions.php` et `data/products.json`.

### Pour aller plus loin

1. Renommer `inc/functions.php` sans toucher à `index.php` : lire l'erreur. Remplacer `require` par `include` et recommencer : que se passe-t-il, et pourquoi `require` est-il plus adapté ici ?
2. Dans `inc/functions.php`, remplacer `__DIR__ . '/../data/products.json'` par `'data/products.json'` et lancer `php -S` depuis le dossier parent : que se passe-t-il ? Qu'apporte `__DIR__` ?
3. Casser volontairement le JSON (supprimer une virgule) : que retourne `json_decode` ? Comment réagir proprement ?
