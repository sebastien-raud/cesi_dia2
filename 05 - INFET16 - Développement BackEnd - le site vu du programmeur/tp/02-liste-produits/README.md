# TP2 : Liste de produits

## Contexte

> **De :** Philippe Parrot, développeur · **Objet :** Un tableau pour tous les produits
>
> Salut,
>
> J'ai regardé ton code d'hier : ça marche, mais pour chaque produit il faut une variable de plus et un `echo` de plus. Le site vitrine en a six, et le client en ajoutera d'autres. On ne va pas écrire cent variables !
>
> Si on rangeait tous les produits dans un seul tableau, et qu'on les affichait avec une boucle ?
>
> Ph. P

Vous reprenez le code du TP 1 et vous regroupez les produits dans une **liste** (un tableau de tableaux), que vous parcourez avec une **boucle**.

## Objectif

Ranger plusieurs produits dans un tableau, les afficher en une fois avec une boucle `foreach` et en ajouter par le code.

## Prérequis

* Séquences « Tableaux et fonctions » et « Boucles et tableaux de tableaux » ;
* le TP 1, dont `01-depart/` reprend le corrigé.

## Ce qui est fourni

```text
01-depart/
  index.php    le corrigé du TP 1 : deux produits dans deux variables, la fonction productToString(), les étapes en commentaires
```

## Travail demandé

### Mise en route

1. Dans `01-depart/`, lancer :

   ```bash
   php -S localhost:8000
   ```

2. Ouvrir <http://localhost:8000> : les deux produits s'affichent, comme à la fin du TP 1.

### Étape 1 : regrouper les produits dans un tableau

Remplacer les variables `$product` et `$other_product` par un seul tableau `$products` qui contient les deux produits (un tableau de tableaux).

À cette étape, la page ne s'affiche plus : les `echo` utilisent des variables supprimées. C'est normal, l'étape 2 les corrige.

<details>
<summary>💡 Comment ranger des tableaux dans un tableau ?</summary>

Un tableau peut contenir des tableaux, séparés par des virgules :

```text
$products = [
    [ ...le premier produit... ],
    [ ...le second produit... ],
];
```

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [Les tableaux](https://www.php.net/manual/fr/language.types.array.php) : tableaux imbriqués, accès par indice.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
// Un tableau qui contient deux tableaux associatifs : un par produit
$products = [
    [
        'name' => 'Table en chêne',
        'category' => 'Salle à manger',
        'price' => 890,
        'sale_rate' => 0.10,
    ],
    [
        'name' => 'Chaise bistrot',
        'category' => 'Bar',
        'price' => 149,
        'sale_rate' => 0.20,
    ],
];
```

</details>
</details>
</details>

### Étape 2 : afficher un produit à partir du tableau

Afficher le premier produit, puis le second, en utilisant `productToString()` avec les éléments du tableau `$products`.

<details>
<summary>💡 Comment lire un élément du tableau ?</summary>

Les éléments d'un tableau de produits sont numérotés à partir de **0** :

```text
$products[0]  le premier produit
$products[1]  le second produit
```

Un élément se passe en argument à la fonction comme n'importe quel produit.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
// Les indices commencent à 0 : [0] est le premier produit
echo productToString($products[0], $is_sale_period);
echo '<br>';
echo productToString($products[1], $is_sale_period);
```

</details>
</details>

### Étape 3 : afficher tous les produits avec une boucle

Remplacer l'affichage de l'étape 2 par une boucle qui affiche tous les produits du tableau, séparés par une ligne vide.

<details>
<summary>💡 Comment répéter l'affichage ?</summary>

Une boucle `foreach` prend chaque élément du tableau l'un après l'autre :

```text
pour chaque produit de $products :
    afficher le produit
    afficher un saut de ligne
```

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`foreach`](https://www.php.net/manual/fr/control-structures.foreach.php) : parcourir un tableau élément par élément.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
// Pour chaque élément de $products, la variable $product contient le produit courant
foreach ($products as $product) {
    echo productToString($product, $is_sale_period);
    echo '<br>';
}
```

</details>
</details>
</details>

### Étape 4 : ajouter des produits

Ajouter deux produits au tableau, **après** sa déclaration et avant la boucle :

| Nom | Catégorie | Prix | Taux |
| --- | --- | --- | --- |
| Tabouret d'atelier | Bar | 95 | 0.15 |
| Bibliothèque en noyer | Salon | 620 | 0.10 |

Ajouter le premier avec la notation `[]`, le second avec la fonction `array_push()`. La boucle de l'étape 3 doit afficher les quatre produits, sans modification.

<details>
<summary>💡 Comment ajouter un élément à un tableau existant ?</summary>

Deux écritures donnent le même résultat :

```text
$tableau[] = nouvel élément;
array_push($tableau, nouvel élément);
```

Dans une chaîne entre apostrophes, une apostrophe se protège avec un antislash : `'Tabouret d\'atelier'`.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`array_push`](https://www.php.net/manual/fr/function.array-push.php) : ajouter un ou plusieurs éléments en fin de tableau.
* [Créer et modifier un tableau](https://www.php.net/manual/fr/language.types.array.php#language.types.array.syntax.modifying) : la notation `[]`.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
// Ajout à la fin du tableau avec []
$products[] = [
    'name' => 'Tabouret d\'atelier',
    'category' => 'Bar',
    'price' => 95,
    'sale_rate' => 0.15,
];

// Ajout avec array_push : le tableau, puis l'élément à ajouter
array_push($products, [
    'name' => 'Bibliothèque en noyer',
    'category' => 'Salon',
    'price' => 620,
    'sale_rate' => 0.10,
]);
```

</details>
</details>
</details>

### Vérifications

1. Avec `$is_sale_period` à `false` : quatre produits, avec leur nom, leur catégorie et leur prix, sans prix soldé.
2. Avec `$is_sale_period` à `true` : les mêmes, avec les prix soldés (801 € pour la table, 119.2 € pour la chaise, 80.75 € pour le tabouret, 558 € pour la bibliothèque).

### Pour aller plus loin

1. Afficher le nombre de produits au-dessus de la liste (fonction `count()`).
2. Numéroter les produits (`Produit 1`, `Produit 2`...) : `foreach` peut fournir la clé de chaque élément (`foreach ($products as $index => $product)`).
