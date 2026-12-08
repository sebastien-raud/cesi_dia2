# TP1 : Fonction et tableau de données

## Contexte

> **De :** Lola Zerty, lead développeuse · **Objet :** On démarre le back-office
>
> Salut,
>
> Bienvenue dans l'équipe ! Le client, L'Atelier du Meuble, veut une page d'administration pour gérer ses produits. Avant de construire quoi que ce soit, je veux m'assurer qu'on sait afficher un produit et son prix soldé en PHP.
>
> Je t'ai préparé un fichier avec un produit déjà déclaré. À toi de l'afficher.
>
> Lola

Le projet de back-office démarre ici. Vous manipulez un produit sous forme de **tableau associatif**, puis vous regroupez l'affichage dans une **fonction** pour pouvoir le réutiliser.

## Objectif

Afficher un produit (nom, catégorie, prix) et son prix soldé en période de soldes, puis regrouper ce code dans une fonction réutilisable pour plusieurs produits.

## Prérequis

* Séquences « Installation de l'environnement », « Variables, opérateurs et conditions » et « Tableaux et fonctions » ;
* PHP et un navigateur (voir le [README des TP](../README.md)).

## Ce qui est fourni

```text
01-depart/
  index.php    un produit (tableau associatif), le booléen $is_sale_period, les étapes en commentaires
```

Le produit :

| Clé | Contenu | Exemple |
| --- | --- | --- |
| `name` | nom du produit | `Table en chêne` |
| `category` | catégorie | `Salle à manger` |
| `price` | prix en euros | `890` |
| `sale_rate` | taux de remise en période de soldes | `0.10` (10 %) |

## Travail demandé

### Mise en route

1. Dans `01-depart/`, lancer :

   ```bash
   php -S localhost:8000
   ```

2. Ouvrir <http://localhost:8000> : la page est vide, c'est normal, rien n'est encore affiché.

### Étape 1 : afficher le nom et la catégorie

Afficher le nom du produit et sa catégorie sous la forme `Table en chêne | Salle à manger`, en une seule instruction `echo`.

Recharger la page : le texte s'affiche.

<details>
<summary>💡 Comment assembler du texte et des variables ?</summary>

Une clé d'un tableau se lit avec des crochets : `$product['name']`.

Le point `.` colle des morceaux de texte entre eux.

Pour passer à la ligne dans la page, ajouter `'<br>'` à la fin du texte.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [Les tableaux](https://www.php.net/manual/fr/language.types.array.php) : lire une valeur à partir de sa clé.
* [Les opérateurs de chaînes](https://www.php.net/manual/fr/language.operators.string.php) : la concaténation avec `.`.
* [Les chaînes entre guillemets doubles](https://www.php.net/manual/fr/language.types.string.php#language.types.string.parsing) : les variables y sont remplacées par leur valeur (interpolation).

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
// Le point colle les morceaux de texte (concaténation) ;
// <br> fait un saut de ligne dans la page HTML
echo $product['name'] . ' | ' . $product['category'] . '<br>';
```

Autre écriture, avec l'interpolation : entre guillemets doubles, les variables sont remplacées par leur valeur.

```php
// Les accolades {} sont obligatoires pour lire une clé de tableau dans une chaîne ;
// sans elles, "$product['name']" provoque une erreur de syntaxe
echo "{$product['name']} | {$product['category']}<br>";
```

</details>
</details>
</details>

### Étape 2 : afficher le prix

Sous la ligne précédente, afficher le prix sous la forme `890 €`.

### Étape 3 : afficher le prix soldé

Afficher le prix soldé sous la forme `prix soldé : 801 €`, **uniquement** quand la variable `$is_sale_period` est vraie. Le prix soldé se calcule : prix × (1 − taux de remise).

Pour tester, passer `$is_sale_period` à `true` en haut du fichier, recharger, puis la remettre à `false`.

<details>
<summary>💡 Comment n'afficher que pendant les soldes ?</summary>

Une condition `if` entoure l'affichage :

```text
si $is_sale_period est vrai :
    calculer le prix soldé
    l'afficher
```

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`if`](https://www.php.net/manual/fr/control-structures.if.php) : la condition.
* [Les opérateurs arithmétiques](https://www.php.net/manual/fr/language.operators.arithmetic.php) : `*`, `-`.
* [Les chaînes entre guillemets doubles](https://www.php.net/manual/fr/language.types.string.php#language.types.string.parsing) : les variables y sont remplacées par leur valeur.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
// Le bloc ne s'exécute que si $is_sale_period vaut true
if ($is_sale_period) {
    // Prix soldé : le prix moins la remise
    $sale_price = $product['price'] * (1 - $product['sale_rate']);

    // Entre guillemets doubles, $sale_price est remplacé par sa valeur
    echo "prix soldé : $sale_price €<br>";
}
```

</details>
</details>
</details>

### Étape 4 : regrouper dans une fonction

Écrire une fonction `productToString()` qui déclare deux **paramètres** (le produit et le booléen `$is_sale`), reprend les étapes 1 à 3 et **retourne** le texte (sans l'afficher). Remplacer les `echo` des étapes précédentes par l'affichage du résultat de la fonction, en lui passant en **arguments** `$product` et `$is_sale_period`.

Recharger la page : l'affichage est identique.

<details>
<summary>💡 Comment écrire la fonction ?</summary>

La fonction construit une variable texte au lieu d'afficher, puis la retourne :

```text
fonction productToString(paramètres : produit, is_sale) :
    texte = nom | catégorie, saut de ligne, prix
    si is_sale : ajouter le prix soldé au texte
    retourner texte
```

Pour ajouter à un texte existant, l'opérateur `.=` est pratique.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [Les fonctions](https://www.php.net/manual/fr/language.functions.php) : déclarer, appeler, `return`.
* [Portée des variables](https://www.php.net/manual/fr/language.variables.scope.php) : une fonction ne voit pas les variables du fichier : il faut les lui passer en arguments lors de l'appel.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
// Retourne la description d'un produit, avec son prix soldé en période de soldes ;
// $product et $is_sale sont les paramètres : ils reçoivent les valeurs passées à l'appel
function productToString($product, $is_sale)
{
    // Début du texte : nom, catégorie et prix
    $text = $product['name'] . ' | ' . $product['category'] . '<br>' .
        $product['price'] . ' €<br>';

    // .= ajoute à la fin du texte existant
    if ($is_sale) {
        $sale_price = $product['price'] * (1 - $product['sale_rate']);
        $text .= 'prix soldé : ' . $sale_price . ' €<br>';
    }

    return $text;
}

// L'appel passe deux arguments : $product et $is_sale_period ;
// la valeur retournée est affichée par echo
echo productToString($product, $is_sale_period);
```

</details>
</details>
</details>

### Étape 5 : un second produit

Déclarer un second produit (`Chaise bistrot`, catégorie `Bar`, prix `149`, taux `0.20`) et l'afficher avec la même fonction, après le premier.

### Vérifications

1. Avec `$is_sale_period` à `false` : deux produits avec leur nom, leur catégorie et leur prix, sans prix soldé.
2. Avec `$is_sale_period` à `true` : les mêmes, avec `prix soldé : 801 €` pour la table et `prix soldé : 119.2 €` pour la chaise.

### Pour aller plus loin

1. Le prix soldé de la chaise s'affiche `119.2 €` : formater les prix avec deux décimales et une virgule (`119,20 €`).
2. Ajouter à chaque produit une clé `description` et l'afficher dans la fonction.
