# TP6 : Formulaire d'ajout de produit

## Contexte

> **De :** Lola Zerty, lead développeuse · **Objet :** L'ajout de produit ne marche pas
>
> Salut,
>
> J'ai posé la base du back-office : l'accueil avec la liste des produits, une page de connexion (on la branchera plus tard) et un formulaire pour ajouter un produit. Le problème : quand on valide le formulaire, rien ne se passe. Philippe a dû oublier quelque chose.
>
> Peux-tu faire en sorte qu'un produit saisi apparaisse dans la liste ?
>
> Lola

Vous reprenez le back-office pour faire fonctionner un formulaire : le navigateur envoie les données, PHP les reçoit et les enregistre.

## Objectif

Récupérer les données d'un formulaire en POST et enregistrer le produit dans le fichier JSON.

![Cycle du formulaire d'ajout : GET puis envoi du formulaire, lecture et écriture du fichier JSON](cycle-formulaire.svg)

Parcours attendu à la fin du TP : la page est appelée deux fois, d'abord pour afficher le formulaire, puis pour le recevoir.

## Prérequis

* Séquence « GET, POST et formulaires » ;
* le TP 5, dont le projet est repris.

## Ce qui est fourni

```text
01-depart/
  index.php          la liste des produits (TP 5)
  add.php            le formulaire d'ajout, qui ne fonctionne pas encore
  login.php          le formulaire de connexion, pas encore branché
  contact.php, cgv.php, legals.php
  inc/menu.php       le menu commun
  inc/functions.php  loadProducts() et salePrice()
  data/products.json les produits
```

## Travail demandé

### Mise en route

1. Dans `01-depart/`, lancer `php -S localhost:8000`.
2. Ouvrir <http://localhost:8000/index.php> : la liste des quatre produits s'affiche.
3. Ouvrir la page `Ajouter un produit`, remplir le formulaire et valider : la page se recharge, rien n'est ajouté.

### Étape 1 : observer la requête

Ouvrir les outils du navigateur (`F12`), onglet **Réseau**, puis valider à nouveau le formulaire. Regarder la requête vers `add.php` : quelle méthode HTTP ? Quelles données sont envoyées ?

### Étape 2 : réparer le formulaire

Corriger `add.php` pour que le formulaire envoie les quatre champs en POST. Valider de nouveau et observer la requête dans l'onglet Réseau.

<details>
<summary>💡 Qu'est-ce qui rend un formulaire capable d'envoyer ses champs en POST ?</summary>

Deux éléments : la **méthode** de la balise `<form>`, qui vaut GET par défaut, et l'attribut qui donne à chaque champ le nom sous lequel PHP le retrouvera. Un champ sans cet attribut n'est pas envoyé.

<details>
<summary>🆘 Toujours coincé ?</summary>

```html
<!-- method="post" sur le formulaire, et name sur chaque champ -->
<form action="add.php" method="post">
    <input type="text" id="name" name="name" required>
```

Les champs sont `name`, `category`, `price` et `sale_rate`.

</details>
</details>

### Étape 3 : recevoir les données en PHP

Dans `add.php`, quand la page est appelée en POST, afficher le contenu de `$_POST` avec `var_dump`. Vérifier que les quatre valeurs arrivent.

<details>
<summary>💡 Comment savoir que la page est appelée en POST ?</summary>

La variable `$_SERVER['REQUEST_METHOD']` contient la méthode de la requête (`GET` ou `POST`). La page est appelée en GET quand on l'ouvre, en POST quand le formulaire est envoyé : le code d'enregistrement ne doit s'exécuter que dans le second cas.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`$_POST`](https://www.php.net/manual/fr/reserved.variables.post.php) : les données reçues en POST, sous forme de tableau associatif ;
* [`$_SERVER`](https://www.php.net/manual/fr/reserved.variables.server.php) : informations sur la requête, dont `REQUEST_METHOD`.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
// La page est appelée en POST quand le formulaire est envoyé
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    var_dump($_POST);
}
```

</details>
</details>
</details>

### Étape 4 : enregistrer le produit

1. Dans `inc/functions.php`, compléter le corps de la fonction `saveProducts($products)` (déjà déclarée, vide) pour qu'elle enregistre le tableau dans `data/products.json` (le contraire de `loadProducts()`).
2. Dans `add.php`, à la place du `var_dump`, ajouter le produit reçu à la liste des produits, puis enregistrer la liste avec `saveProducts()`. Afficher le message `Produit ajouté.` au-dessus du formulaire.

<details>
<summary>💡 Comment écrire un tableau dans un fichier JSON ?</summary>

On transforme le tableau en texte JSON, puis on écrit le texte dans le fichier : c'est le chemin inverse de la lecture. Deux points d'attention :

* les valeurs reçues en POST sont toujours du **texte** : le prix et le taux de remise doivent être convertis en nombres avant l'enregistrement ;
* pour que le fichier reste lisible, `JSON_PRETTY_PRINT` ; pour garder les accents, `JSON_UNESCAPED_UNICODE`.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`json_encode`](https://www.php.net/manual/fr/function.json-encode.php) : transformer un tableau en JSON ;
* [`file_put_contents`](https://www.php.net/manual/fr/function.file-put-contents.php) : écrire du texte dans un fichier ;
* [Conversion en nombre](https://www.php.net/manual/fr/language.types.type-juggling.php) : `(float) $valeur`.

<details>
<summary>🆘 Toujours coincé ?</summary>

Dans `inc/functions.php` :

```php
// Enregistre le tableau de produits dans le fichier JSON
function saveProducts($products)
{
    // JSON_PRETTY_PRINT : fichier lisible ; JSON_UNESCAPED_UNICODE : les accents restent des accents
    $json = json_encode($products, JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE);

    file_put_contents(__DIR__ . '/../data/products.json', $json);
}
```

Dans `add.php` :

```php
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $products = loadProducts();

    // Un formulaire envoie tout sous forme de texte : on convertit les nombres
    $products[] = [
        'name' => $_POST['name'],
        'category' => $_POST['category'],
        'price' => (float) $_POST['price'],
        'sale_rate' => (float) $_POST['sale_rate'],
    ];

    saveProducts($products);

    $message = 'Produit ajouté.';
}
```

Pensez à écrire `$message = '';` avant le `if`, et à l'afficher dans la page avec `<?= $message ?>`.

</details>
</details>
</details>

### Vérifications

1. Ajouter un produit : `Produit ajouté.` s'affiche.
2. Ouvrir `index.php` : le nouveau produit est dans la liste, avec son prix et sa catégorie.
3. Ouvrir `data/products.json` : le produit y est, avec un prix sous forme de nombre (sans guillemets) et des accents lisibles.
4. Dans l'onglet Réseau, la requête est en `POST` et le formulaire contient bien les quatre champs.

### Pour aller plus loin

1. Après un ajout réussi, recharger la page (`F5`) : le navigateur propose de renvoyer le formulaire. Que se passe-t-il dans la liste ? C'est le sujet du TP suivant.
2. Contourner les contrôles du navigateur : retirer `required` dans les outils du navigateur et envoyer un formulaire vide. Qu'enregistre-t-on ?
