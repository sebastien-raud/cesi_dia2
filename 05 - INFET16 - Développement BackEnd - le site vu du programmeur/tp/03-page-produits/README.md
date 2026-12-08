# TP3 : Page produits

## Contexte

> **De :** Lola Zerty, lead développeuse · **Objet :** Une vraie page, pas un texte brut
>
> Salut,
>
> Merci pour la liste de produits : le principe est bon, mais le client ne verra jamais un texte brut avec des `<br>`. Il lui faut une vraie page HTML, avec un titre, et une carte par produit.
>
> J'ai préparé le gabarit de la page : il reste quelques morceaux à compléter, et deux petites améliorations à ajouter.
>
> Lola

Vous passez du texte brut à une **page HTML** générée par PHP : le HTML est écrit tel quel, et PHP n'intervient que pour y insérer les données. La page reste volontairement nue (sans CSS) : le style viendra plus tard.

## Objectif

Générer une page HTML à partir du tableau de produits, en mêlant HTML et PHP.

## Prérequis

* Séquence « PHP dans HTML » ;
* le TP 2, dont le tableau de produits est repris.

## Ce qui est fourni

```text
01-depart/
  index.php    le tableau de produits du TP 2 et le gabarit de la page, avec quelques morceaux à compléter
```

La fonction `productToString()` n'est plus utilisée : c'est le HTML qui se charge de l'affichage.

Le fichier se lit en deux parties :

| Partie | Rôle |
| --- | --- |
| Entre `<?php` et `?>` | du PHP : la période de soldes et le tableau de produits |
| Après `?>` | du HTML, avec de petits bouts de PHP : `<?= ... ?>` pour afficher une valeur, `foreach (...) :` / `endforeach` et `if (...) :` / `endif` pour répéter ou conditionner un morceau de page |

## Travail demandé

### Mise en route

1. Dans `01-depart/`, lancer :

   ```bash
   php -S localhost:8000
   ```

2. Ouvrir <http://localhost:8000> : un titre et quatre produits s'affichent, avec `XXX €` à la place du prix.
3. Lire le code : repérer ce qui est du PHP, ce qui est du HTML, et comment la boucle répète une carte `<article>` par produit.

### Étape 1 : afficher le prix

Remplacer `XXX` par le prix du produit.

<details>
<summary>💡 Comment afficher une valeur dans le HTML ?</summary>

Les balises `<?= ... ?>` affichent la valeur d'une expression à l'endroit où elles se trouvent. Le nom du produit est déjà affiché de cette façon dans le gabarit : s'en inspirer.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`echo` et la balise `<?=`](https://www.php.net/manual/fr/function.echo.php) : afficher une valeur, avec la forme courte.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
<!-- <?= ?> affiche la valeur de l'expression, ici la clé 'price' du produit courant -->
<p class="price"><?= $product['price'] ?> €</p>
```

</details>
</details>
</details>

### Étape 2 : afficher le prix soldé

Remplacer `YYY` par le prix soldé, calculé à partir du prix et du taux de remise du produit. Il n'apparaît que lorsque `$is_sale_period` est vrai : tester avec `true` puis `false`.

<details>
<summary>💡 Peut-on faire un calcul dans <code>&lt;?= ?&gt;</code> ?</summary>

Oui : les balises affichent le résultat de n'importe quelle expression, y compris un calcul. Le calcul est celui du TP 1 : prix × (1 − taux de remise).

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
<!-- Le calcul est fait directement dans la balise d'affichage -->
<p class="sale-price">Prix soldé : <?= $product['price'] * (1 - $product['sale_rate']) ?> €</p>
```

</details>
</details>

### Étape 3 : afficher le nombre de produits

Dans le titre `Nos meubles`, ajouter le nombre de produits : `Nos meubles (4)`.

<details>
<summary>💡 Comment compter les éléments d'un tableau ?</summary>

La fonction `count()` retourne le nombre d'éléments d'un tableau.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`count`](https://www.php.net/manual/fr/function.count.php) : le nombre d'éléments d'un tableau.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
<!-- count() retourne le nombre de produits du tableau -->
<h2>Nos meubles (<?= count($products) ?>)</h2>
```

</details>
</details>
</details>

### Étape 4 : gérer une liste vide

Quand le tableau est vide, afficher `Aucun produit pour le moment.` à la place de la liste. Pour tester, vider le tableau `$products` (`$products = [];`), recharger, puis le remettre.

<details>
<summary>💡 Comment choisir entre deux morceaux de page ?</summary>

Un `if` ... `else` entoure les deux morceaux, avec la même syntaxe que pour la boucle :

```text
si le tableau est vide :
    afficher le message
sinon :
    afficher la liste (la boucle existante)
fin du si
```

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [Syntaxe alternative des structures de contrôle](https://www.php.net/manual/fr/control-structures.alternative-syntax.php) : `if (...) :`, `else :`, `endif`.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
<!-- Si le tableau est vide, on affiche un message ; sinon, la liste -->
<?php if (count($products) === 0) : ?>

    <p>Aucun produit pour le moment.</p>

<?php else : ?>

    <div>
        <!-- ... la boucle foreach existante ... -->
    </div>

<?php endif ?>
```

</details>
</details>
</details>

### Vérifications

1. Avec `$is_sale_period` à `false` : quatre cartes avec nom, catégorie et prix, sans prix soldé.
2. Avec `$is_sale_period` à `true` : les mêmes, avec `Prix soldé : 801 €` pour la table.
3. Avec un tableau vide : le message `Aucun produit pour le moment.` et le titre `Nos meubles (0)`.
4. Dans le navigateur, « Afficher le code source de la page » (`Ctrl + U`) : on y voit du HTML, jamais de PHP.

### Pour aller plus loin

1. Afficher le prix soldé avec deux décimales et une virgule (`119,20 €`) avec `number_format`.
2. Ajouter une description à chaque produit et l'afficher sous le nom.
