# TP3 bonus : Filtrer par catégorie

> Bonus, pour celles et ceux qui ont terminé le TP 3. Il n'est pas nécessaire pour la suite.

## Contexte

> **De :** Lola Zerty, lead développeuse · **Objet :** Le catalogue grossit
>
> Salut,
>
> Le client a beaucoup plus de quatre meubles, et il veut des liens `Bar`, `Salon`, etc. qui n'affichent que les produits de la catégorie choisie.
>
> Pas de formulaire pour l'instant : la catégorie voyage dans l'URL (`/?category=Bar`) et la page s'adapte. Attention à ce que tu affiches venant de l'URL : on en reparle à la fin.
>
> Lola

Jusqu'ici, la page ne dépendait que des données du fichier. Elle va maintenant réagir à une information envoyée par le navigateur.

## Objectif

Lire un paramètre de l'URL avec `$_GET`, filtrer un tableau, et afficher sans risque une valeur qui vient de l'utilisateur.

## Prérequis

* le TP 3, dont la page produits est reprise.

## À savoir : l'URL et `$_GET`

Une URL peut porter des paramètres après un `?`, sous la forme `clé=valeur`, séparés par `&` :

```text
http://localhost:8000/?category=Bar
http://localhost:8000/?category=Bar&sort=price
```

Le navigateur envoie l'URL complète, et PHP range les paramètres dans le tableau associatif `$_GET` : pour `/?category=Bar`, `$_GET['category']` vaut `'Bar'`.

Sans paramètre, la clé n'existe pas : lire `$_GET['category']` provoque un avertissement. L'opérateur `??` donne une valeur par défaut :

```php
// $category vaut 'Bar' pour /?category=Bar, et null pour /
$category = $_GET['category'] ?? null;
```

* [`$_GET`](https://www.php.net/manual/fr/reserved.variables.get.php) ;
* [l'opérateur `??`](https://www.php.net/manual/fr/language.operators.comparison.php#language.operators.comparison.coalesce).

## Ce qui est fourni

```text
01-depart/
  index.php    le corrigé du TP 3, avec des commentaires à l'endroit de chaque étape
```

## Travail demandé

### Mise en route

1. Dans `01-depart/`, lancer :

   ```bash
   php -S localhost:8000
   ```

2. Ouvrir <http://localhost:8000> : quatre produits s'affichent.
3. Ouvrir <http://localhost:8000/?category=Bar> : rien ne change, la page ignore l'URL.

### Étape 1 : lire la catégorie

Dans la zone PHP, stocker dans `$category` la valeur du paramètre `category`, ou `null` s'il est absent. Pour voir ce qui arrive, ajouter temporairement `var_dump($category);` et tester :

| URL | Valeur attendue |
| --- | --- |
| `/` | `NULL` |
| `/?category=Bar` | `string(3) "Bar"` |
| `/?category=Salon&a=1` | `string(5) "Salon"` |

Retirer le `var_dump` ensuite.

<details>
<summary>💡 Comment lire un paramètre qui peut manquer ?</summary>

`$_GET` est un tableau associatif comme les autres. Le paramètre peut être absent : prévoir une valeur par défaut avec `??`.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
// La catégorie demandée dans l'URL, ou null si le paramètre est absent
$category = $_GET['category'] ?? null;
```

</details>
</details>

### Étape 2 : filtrer les produits

Construire `$filtered` : tous les produits si `$category` est `null`, sinon seulement ceux dont la catégorie est égale à `$category`. Faire parcourir `$filtered` par la boucle à la place de `$products`.

Tester : `/` affiche 4 produits, `/?category=Bar` en affiche 2.

<details>
<summary>💡 Comment ne garder que certains éléments d'un tableau ?</summary>

Deux possibilités : parcourir `$products` avec un `foreach` et un `if` qui remplit un nouveau tableau, ou utiliser `array_filter`, qui garde les éléments pour lesquels une fonction retourne `true`.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`array_filter`](https://www.php.net/manual/fr/function.array-filter.php) : filtrer un tableau avec une fonction ;
* [Fonctions fléchées](https://www.php.net/manual/fr/functions.arrow.php) : écrire cette fonction en une ligne.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
// Tous les produits, ou seulement ceux de la catégorie demandée
$filtered = $category === null
    ? $products
    : array_filter($products, fn($product) => $product['category'] === $category);
```

</details>
</details>
</details>

### Étape 3 : les liens de catégories

Au-dessus de la liste, afficher un lien « Toutes » et un lien par catégorie, sans doublon (`Bar` apparaît deux fois dans les produits). Chaque lien mène à `?category=...`.

Attention : `Salle à manger` contient des espaces et un accent, qui ne passent pas tels quels dans une URL.

<details>
<summary>💡 Comment obtenir les catégories sans doublon ?</summary>

Deux fonctions s'enchaînent : l'une extrait une colonne d'un tableau de tableaux, l'autre supprime les doublons. Pour écrire une valeur dans une URL, PHP sait l'encoder.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`array_column`](https://www.php.net/manual/fr/function.array-column.php) : extraire une colonne ;
* [`array_unique`](https://www.php.net/manual/fr/function.array-unique.php) : supprimer les doublons ;
* [`urlencode`](https://www.php.net/manual/fr/function.urlencode.php) : encoder une valeur pour une URL.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
// Dans la zone PHP : les catégories, sans doublon
$categories = array_unique(array_column($products, 'category'));
```

```php
<!-- Dans la page : "./" revient à la page sans paramètre -->
<nav>
    <a href="./">Toutes</a>
    <?php foreach ($categories as $name) : ?>
        <a href="?category=<?= urlencode($name) ?>"><?= $name ?></a>
    <?php endforeach ?>
</nav>
```

</details>
</details>
</details>
</details>

### Étape 4 : un titre qui suit le filtre

Quand un filtre est actif, afficher la catégorie et le nombre de produits **affichés** : `Nos meubles : Bar (2)`. Sans filtre, le titre reste `Nos meubles (4)`. Le message `Aucun produit pour le moment.` doit toujours s'afficher quand la liste affichée est vide, par exemple pour `/?category=Jardin`.

<details>
<summary>💡 Que faut-il changer par rapport au TP 3 ?</summary>

Le titre et le test de liste vide comptent `$products` : ils doivent compter `$filtered`. La catégorie ne s'affiche que si `$category` n'est pas `null`.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
<h2>
    Nos meubles
    <?php if ($category !== null) : ?>
        : <?= $category ?>
    <?php endif ?>
    (<?= count($filtered) ?>)
</h2>

<?php if (count($filtered) === 0) : ?>
```

</details>
</details>

### Étape 5 : ne jamais afficher une valeur d'URL telle quelle

Tester l'URL suivante :

```text
http://localhost:8000/?category=<b>test</b>
```

Le mot `test` apparaît en gras dans le titre : le navigateur a interprété du HTML fourni par l'URL. N'importe qui peut fabriquer un lien qui fait afficher ce qu'il veut sur votre page, y compris du JavaScript (faille **XSS**).

Corriger l'affichage de la catégorie pour qu'il s'affiche comme du texte : `<b>test</b>` doit apparaître tel quel. Vérifier avec `Ctrl + U` que les `<` sont devenus `&lt;`.

<details>
<summary>💡 Comment afficher du texte sans qu'il soit pris pour du HTML ?</summary>

PHP sait remplacer les caractères spéciaux du HTML (`<`, `>`, `&`, `"`) par leurs équivalents inoffensifs. Règle à retenir : tout ce qui vient de l'extérieur (URL, formulaire) est échappé avant d'être affiché.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`htmlspecialchars`](https://www.php.net/manual/fr/function.htmlspecialchars.php) : échapper les caractères spéciaux du HTML.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
<!-- La valeur vient de l'URL : on l'échappe avant de l'afficher -->
: <?= htmlspecialchars($category) ?>
```

</details>
</details>
</details>

### Vérifications

1. `/` : titre `Nos meubles (4)`, quatre cartes, les liens `Toutes`, `Salle à manger`, `Bar`, `Salon` (une seule fois chacun).
2. `/?category=Bar` : titre `Nos meubles : Bar (2)`, deux cartes.
3. Clic sur `Salle à manger` : une carte, sans erreur ni caractère bizarre dans l'URL.
4. `/?category=Jardin` : titre `Nos meubles : Jardin (0)` et message `Aucun produit pour le moment.`
5. `/?category=<b>test</b>` : le texte `<b>test</b>` s'affiche tel quel, pas en gras.
6. Aucun avertissement PHP (`Warning`, `Undefined array key`) dans la page.

### Pour aller plus loin

1. Mettre en évidence le lien de la catégorie active (par exemple en le rendant en `<strong>`).
2. Ajouter un tri : `/?sort=price` trie par prix croissant (`usort`), et se combine avec `category` : `/?category=Bar&sort=price`.
