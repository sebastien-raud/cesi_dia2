# TP5 bonus : Un moteur de recherche

> Bonus de synthèse, pour celles et ceux qui ont terminé le TP 5. Il n'est pas nécessaire pour la suite.

## Contexte

> **De :** Lola Zerty, lead développeuse · **Objet :** Retrouver un meuble
>
> Salut,
>
> Avec des produits qui viennent d'un fichier, on peut enfin proposer une recherche. Un champ dans le menu, visible sur toutes les pages : le visiteur tape `chaise` ou `bar`, et une page lui liste les produits dont le nom ou la catégorie contient ce mot.
>
> Pas de base de données, tu cherches directement dans les produits du fichier. Et regarde bien ce que tu réaffiches : le visiteur tape ce qu'il veut dans ce champ.
>
> Lola

Cette recherche rassemble ce que vous venez de voir : un formulaire, un paramètre d'URL, une fonction rangée dans `functions.php`, un filtre sur le tableau de produits et un affichage sans risque.

## Objectif

Combiner formulaire GET, `$_GET`, `require`, filtrage d'un tableau et `htmlspecialchars` dans une fonctionnalité complète.

## Prérequis

* le TP 5, dont le site est repris ;
* la notion de `$_GET` et de `array_filter` (voir le TP 3 bonus).

## À savoir : un formulaire en GET

Un formulaire avec `method="get"` envoie les valeurs de ses champs dans l'URL, à l'adresse donnée par `action` :

```html
<form method="get" action="search.php">
    <input type="search" name="q">
    <button type="submit">Rechercher</button>
</form>
```

Si le visiteur tape `chaise` et valide, le navigateur ouvre `search.php?q=chaise`. L'attribut `name` du champ devient la clé de `$_GET`. Comme tout est dans l'URL, la recherche peut être copiée, partagée ou mise en favori : c'est ce qui distingue GET de POST (les données du formulaire n'apparaissent pas dans l'URL).

## À savoir : chercher un mot sans tenir compte des majuscules

PHP a deux fonctions pour cela. Elles retournent la position du mot, ou `false` s'il est absent. Attention, `0` (le mot est au début) et `false` sont différents : comparer avec `!== false`.

* [`stripos`](https://www.php.net/manual/fr/function.stripos.php) ne connaît que les lettres sans accent : elle sait que `A` est la majuscule de `a`, mais pas que `Ê` est celle de `ê`. Elle compare des octets, et `Ê` et `ê` n'ont pas les mêmes ;
* [`mb_stripos`](https://www.php.net/manual/fr/function.mb-stripos.php) (extension `mbstring`) comprend les caractères accentués : c'est elle qu'il faut pour du texte français.

```php
stripos('Chaise bistrot', 'CHAISE');       // 0, donc trouvé
stripos('Table en chêne', 'CHÊNE');        // false : stripos ne fait pas le lien entre Ê et ê
mb_stripos('Table en chêne', 'CHÊNE');     // 9, donc trouvé
mb_stripos('Table en chêne', 'jardin');    // false, donc absent
```

L'extension `mbstring` est activée par défaut dans la plupart des installations de PHP. Si PHP répond `Call to undefined function mb_stripos()`, elle est désactivée : décommenter la ligne `extension=mbstring` dans `php.ini`.

## Ce qui est fourni

```text
01-depart/
  index.php, contact.php, cgv.php, legals.php   les pages du TP 5
  inc/menu.php                                  le menu commun
  inc/functions.php                             loadProducts() et salePrice()
  data/products.json                            les quatre produits
```

## Travail demandé

### Mise en route

1. Dans `01-depart/`, lancer :

   ```bash
   php -S localhost:8000
   ```

2. Ouvrir <http://localhost:8000/index.php> : quatre produits s'affichent.

### Étape 1 : le champ de recherche

Dans `inc/menu.php`, ajouter dans le menu un formulaire GET : un champ de recherche nommé `q` et un bouton, qui envoie vers `search.php`.

Tester : taper `chaise` et valider. La page n'existe pas encore (erreur 404), mais l'URL du navigateur doit être `search.php?q=chaise`.

<details>
<summary>🆘 Toujours coincé ?</summary>

```html
<nav>
    <a href="index.php">Accueil</a> |
    <!-- ... les autres liens ... -->

    <form method="get" action="search.php">
        <input type="search" name="q" placeholder="Rechercher un meuble">
        <button type="submit">Rechercher</button>
    </form>
</nav>
```

</details>

### Étape 2 : la page de résultats

Créer `search.php`, sur le modèle de `index.php` : `require` de `inc/functions.php`, menu commun, titre `Recherche`.

Dans la zone PHP, stocker dans `$term` le terme cherché : la valeur du paramètre `q`, sans espaces autour, ou une chaîne vide s'il est absent.

Dans la page, afficher :

* si `$term` est vide : `Saisissez un terme dans le champ de recherche.` ;
* sinon : `Résultats pour « ... »` avec le terme.

Tester : `/search.php` affiche l'invitation, `/search.php?q=chaise` affiche `Résultats pour « chaise »`, et `/search.php?q=%20%20` (que des espaces) affiche l'invitation.

<details>
<summary>💡 Comment lire le terme, et l'avoir sans espaces ?</summary>

`$_GET['q'] ?? ''` donne une chaîne vide si le paramètre est absent. La fonction [`trim`](https://www.php.net/manual/fr/function.trim.php) retire les espaces au début et à la fin.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
<?php

require 'inc/functions.php';

// Le terme cherché, sans espaces autour, ou une chaîne vide si le paramètre est absent
$term = trim($_GET['q'] ?? '');

?>

<?php include 'inc/menu.php' ?>

<h1>Recherche</h1>

<?php if ($term === '') : ?>

    <p>Saisissez un terme dans le champ de recherche.</p>

<?php else : ?>

    <h2>Résultats pour « <?= $term ?> »</h2>

<?php endif ?>
```

</details>
</details>

### Étape 3 : chercher dans les produits

Dans `inc/functions.php`, écrire `searchProducts($term)` : elle retourne les produits dont le nom **ou** la catégorie contient `$term`, sans tenir compte des majuscules.

Dans `search.php`, appeler cette fonction quand `$term` n'est pas vide, et afficher :

* le nombre de résultats dans le titre : `Résultats pour « chaise » (1)` ;
* les produits trouvés, présentés comme dans `index.php` (nom, catégorie, prix, et prix soldé en période de soldes) ;
* `Aucun produit ne correspond à votre recherche.` quand il n'y en a aucun.

Tester :

| URL | Résultat attendu |
| --- | --- |
| `/search.php?q=chaise` | 1 produit : Chaise bistrot |
| `/search.php?q=BAR` | 2 produits (catégorie `Bar`) |
| `/search.php?q=chêne` | 1 produit : Table en chêne |
| `/search.php?q=CHÊNE` | 1 produit : Table en chêne (avec `stripos`, 0 produit) |
| `/search.php?q=o` | plusieurs produits, ceux dont le nom ou la catégorie contient la lettre |
| `/search.php?q=jardin` | 0 produit et le message d'absence |

<details>
<summary>💡 Comment ne garder que les produits qui contiennent le terme ?</summary>

C'est le même principe que le filtre par catégorie du TP 3 bonus : `array_filter` avec une fonction qui retourne `true` pour les produits à garder. Ici, la fonction teste deux champs (`name` ou `category`) avec `mb_stripos`. Essayer aussi `stripos` pour constater la différence avec `CHÊNE`.

<details>
<summary>🆘 Toujours coincé ?</summary>

Dans `inc/functions.php` :

```php
// Retourne les produits dont le nom ou la catégorie contient $term, sans tenir compte de la casse
function searchProducts($term)
{
    return array_filter(
        loadProducts(),
        fn($product) => mb_stripos($product['name'], $term) !== false
            || mb_stripos($product['category'], $term) !== false
    );
}
```

Dans la zone PHP de `search.php` :

```php
// Pas de recherche sans terme
$results = $term === '' ? [] : searchProducts($term);
```

Dans la page, l'affichage reprend la boucle de `index.php`, appliquée à `$results` à la place de `$products`, avec `count($results)` pour le nombre.

</details>
</details>

### Étape 4 : ne jamais afficher une valeur d'URL telle quelle

Tester l'URL suivante :

```text
http://localhost:8000/search.php?q=<b>test</b>
```

Le mot `test` apparaît en gras dans le titre : le terme tapé par le visiteur est interprété comme du HTML (faille **XSS**, voir le TP 3 bonus). N'importe qui peut fabriquer un lien qui fait afficher ce qu'il veut sur votre page.

Corriger l'affichage du terme pour qu'il s'affiche comme du texte : `<b>test</b>` doit apparaître tel quel. Le terme est affiché à un seul endroit ici, mais la règle est la même partout : tout ce qui vient de l'extérieur est échappé avant d'être affiché.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
<!-- Le terme vient de l'URL : on l'échappe avant de l'afficher -->
<h2>Résultats pour « <?= htmlspecialchars($term) ?> » (<?= count($results) ?>)</h2>
```

</details>

### Vérifications

1. Le champ de recherche est présent dans le menu de toutes les pages.
2. `chaise`, `BAR`, `chêne` et `jardin` donnent les résultats du tableau de l'étape 3.
3. `/search.php` et `/search.php?q=%20%20` affichent l'invitation à saisir un terme, sans produit.
4. `/search.php?q=<b>test</b>` : le texte `<b>test</b>` s'affiche tel quel, pas en gras. `Ctrl + U` montre des `&lt;`.
5. Aucun avertissement PHP (`Warning`, `Undefined`) dans la page.

### Pour aller plus loin

1. **Plusieurs mots.** Chercher `chaise bar` : couper le terme en mots (`explode`) et ne garder que les produits qui contiennent tous les mots.
2. **Un paramètre inattendu.** Ouvrir `/search.php?q[]=chaise` : la page plante, car `q` est un tableau et non un texte. Comment s'en protéger (`is_string`) ?
3. **Éviter le doublon.** La carte produit est écrite deux fois (`index.php` et `search.php`) : l'extraire dans `inc/product-card.php` et l'inclure dans les deux.
