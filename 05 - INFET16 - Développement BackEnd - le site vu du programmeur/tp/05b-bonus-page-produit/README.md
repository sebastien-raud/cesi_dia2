# TP5 bonus : Une page par produit

> Bonus, pour celles et ceux qui ont terminé le TP 5. Il n'est pas nécessaire pour la suite.

## Contexte

> **De :** Lola Zerty, lead développeuse · **Objet :** Une fiche par meuble
>
> Salut,
>
> Les clients veulent voir un meuble en détail : une page par produit, atteinte en cliquant sur son nom dans la liste. L'adresse portera le numéro du produit, par exemple `/product.php?id=2`.
>
> Pense au cas où quelqu'un tape un numéro qui n'existe pas : le navigateur (et Google) doit comprendre que la page n'existe pas.
>
> Lola

La liste vient du fichier JSON et des fonctions communes du TP 5. Vous allez les réutiliser pour une deuxième page, qui dépend d'un paramètre de l'URL.

## Objectif

Réutiliser une fonction commune (`require`) pour retrouver un produit à partir d'un identifiant lu dans l'URL, et traiter proprement le produit introuvable.

## Prérequis

* le TP 5, dont le site est repris ;
* la notion de `$_GET` (voir le TP 3 bonus : l'opérateur `??` y est présenté).

## À savoir : une page qui n'existe pas renvoie un code 404

Chaque réponse du serveur porte un code : `200` (tout va bien), `404` (page introuvable). Un message « Produit introuvable » affiché avec un code `200` trompe le navigateur et les moteurs de recherche. En PHP, [`http_response_code`](https://www.php.net/manual/fr/function.http-response-code.php) change le code de la réponse :

```php
http_response_code(404);
```

Elle doit être appelée avant d'afficher le moindre HTML.

## Ce qui est fourni

```text
01-depart/
  index.php, contact.php, cgv.php, legals.php   les pages du TP 5
  inc/menu.php                                  le menu commun
  inc/functions.php                             loadProducts() et salePrice()
  data/products.json                            les quatre produits, sans identifiant
```

## Travail demandé

### Mise en route

1. Dans `01-depart/`, lancer :

   ```bash
   php -S localhost:8000
   ```

2. Ouvrir <http://localhost:8000/index.php> : quatre produits s'affichent.

### Étape 1 : des identifiants

Ajouter à chaque produit de `data/products.json` un champ `id` : un entier, de 1 à 4, unique.

### Étape 2 : retrouver un produit

Dans `inc/functions.php`, écrire `findProduct($id)` : elle retourne le produit dont l'identifiant est `$id`, ou `null` s'il n'y en a aucun.

Pour la tester, ajouter temporairement à la fin de `index.php` :

```php
var_dump(findProduct(2)['name'], findProduct(99));
```

Résultat attendu : `string(14) "Chaise bistrot"` puis `NULL`. Retirer le test ensuite.

<details>
<summary>💡 Comment chercher dans une liste ?</summary>

Parcourir `loadProducts()` avec un `foreach`. Dès qu'un produit a le bon identifiant, `return` l'envoie et arrête la fonction. Si la boucle se termine sans rien trouver, la fonction retourne `null`.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
// Retourne le produit dont l'identifiant est $id, ou null s'il n'existe pas
function findProduct($id)
{
    foreach (loadProducts() as $product) {
        if ($product['id'] === $id) {
            return $product;
        }
    }

    return null;
}
```

</details>
</details>

### Étape 3 : la page produit

Créer `product.php`. Elle charge `inc/functions.php` avec `require`, lit le paramètre `id` de l'URL, retrouve le produit et affiche son nom, sa catégorie et son prix (et son prix soldé en période de soldes), sous le menu commun. Ajouter un lien « Retour à la liste ».

Dans `index.php`, faire du nom de chaque produit un lien vers sa page : `product.php?id=` suivi de son identifiant.

Tester : `/product.php?id=2` affiche la chaise bistrot, et le clic sur un nom de la liste mène à la bonne page.

<details>
<summary>💡 Comment lire l'identifiant, et pourquoi le convertir ?</summary>

Un paramètre d'URL est toujours du texte : `'2'` n'est pas égal à `2` avec `===`. Le convertir en entier avec `(int)` règle la comparaison, et donne `0` quand le paramètre est absent ou n'est pas un nombre.

<details>
<summary>🆘 Toujours coincé ?</summary>

Au début de `product.php` :

```php
require 'inc/functions.php';

// Période de soldes : à passer à true pour tester l'affichage des prix soldés
$is_sale_period = false;

// L'identifiant demandé dans l'URL, converti en entier : 0 s'il est absent ou invalide
$id = (int) ($_GET['id'] ?? 0);

// Le produit demandé, ou null s'il n'existe pas
$product = findProduct($id);
```

Dans la page :

```php
<h1><?= $product['name'] ?></h1>
<p class="category"><?= $product['category'] ?></p>
<p class="price"><?= $product['price'] ?> €</p>
```

Dans `index.php`, le nom devient un lien :

```php
<h3><a href="product.php?id=<?= $product['id'] ?>"><?= $product['name'] ?></a></h3>
```

</details>
</details>

### Étape 4 : produit introuvable

Tester <http://localhost:8000/product.php?id=99> : un avertissement PHP (`Trying to access array offset on value of type null`) s'affiche, car `$product` vaut `null`.

Corriger `product.php` : quand le produit n'existe pas, afficher le titre `Produit introuvable` et la phrase `Aucun produit ne porte le numéro 99.`, sans les champs du produit, et répondre avec le code 404.

Pour vérifier le code de réponse, ouvrir les outils du navigateur (`F12`), onglet Réseau, puis recharger la page : la colonne État affiche `404`. En ligne de commande : `curl -i "http://localhost:8000/product.php?id=99"`.

<details>
<summary>💡 Où placer le test, et le code 404 ?</summary>

Le code de réponse doit être changé avant le premier caractère de HTML, donc dans la zone PHP du haut. L'affichage, lui, se décide dans la page avec `if ... : ... else : ... endif`.

<details>
<summary>🆘 Toujours coincé ?</summary>

Dans la zone PHP, après `findProduct` :

```php
// Un produit introuvable : le navigateur doit recevoir un code 404, pas un 200
if ($product === null) {
    http_response_code(404);
}
```

Dans la page, à la place de l'affichage du produit :

```php
<?php if ($product === null) : ?>

    <h1>Produit introuvable</h1>

    <p>Aucun produit ne porte le numéro <?= $id ?>.</p>

<?php else : ?>

    <h1><?= $product['name'] ?></h1>
    <!-- catégorie, prix, prix soldé... -->

<?php endif ?>
```

</details>
</details>

### Étape 5 : des adresses n'importe comment

Une adresse peut être écrite par n'importe qui. Tester :

| URL | Résultat attendu |
| --- | --- |
| `/product.php` | `Produit introuvable`, numéro 0, code 404 |
| `/product.php?id=abc` | `Produit introuvable`, numéro 0, code 404 |
| `/product.php?id=<b>2</b>` | `Produit introuvable`, numéro 0, code 404 |

Aucun avertissement PHP ne doit apparaître, et rien de ce qui a été tapé dans l'URL ne s'affiche tel quel.

**Pourquoi le dernier test n'affiche-t-il pas `<b>2</b>` en gras ?** Que contient `$id` à ce moment-là ? Qu'aurait-il fallu ajouter à l'affichage si on avait écrit `$_GET['id']` directement dans la page ? (voir le TP 3 bonus)

### Vérifications

1. `/product.php?id=1` à `/product.php?id=4` : la bonne fiche, avec nom, catégorie et prix.
2. Dans la liste, chaque nom est un lien vers sa fiche.
3. `/product.php?id=99`, `?id=abc` et `/product.php` : `Produit introuvable` et code 404 (outils du navigateur ou `curl -i`).
4. Aucun avertissement PHP (`Warning`, `Notice`, `Undefined`) dans aucune de ces pages.
5. `$is_sale_period = true` dans `product.php` : le prix soldé s'affiche sur la fiche.

### Pour aller plus loin

1. Ajouter sur la fiche des liens « Produit précédent » et « Produit suivant », masqués pour le premier et le dernier.
2. Éviter de parcourir tout le fichier à chaque recherche : charger les produits avec `array_column($products, null, 'id')` pour les indexer par identifiant, puis lire directement `$products[$id] ?? null`.
