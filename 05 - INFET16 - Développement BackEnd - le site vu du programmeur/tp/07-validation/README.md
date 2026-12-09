# TP7 : Valider et échapper

## Contexte

> **De :** Lola Zerty, lead développeuse · **Objet :** La liste est cassée
>
> Salut,
>
> J'ai testé ton formulaire avec un nom de produit un peu spécial, et la liste s'est mise à faire n'importe quoi. Et si on recharge la page après un ajout, le produit est ajouté une deuxième fois.
>
> Il faut sécuriser tout ça avant de montrer le back-office au client : contrôler ce que l'utilisateur envoie, protéger l'affichage, et éviter les doublons.
>
> Lola

Vous allez rendre le formulaire d'ajout robuste : un utilisateur peut saisir n'importe quoi, et le serveur ne doit jamais lui faire confiance.

## Objectif

Valider les saisies côté serveur, afficher des messages d'erreur, échapper les données à l'affichage et rediriger après un enregistrement réussi.

## Prérequis

* Séquence « Validation des saisies et XSS » ;
* le TP 6, dont le projet est repris.

## Ce qui est fourni

```text
01-depart/
  index.php, add.php, inc/functions.php, data/products.json   le projet du TP 6
  login.php, contact.php, cgv.php, legals.php, inc/menu.php
```

Les étapes sont marquées en commentaires dans `index.php`, `add.php` et `inc/functions.php`.

## Travail demandé

### Mise en route

1. Dans `01-depart/`, lancer `php -S localhost:8000`.
2. Vérifier que l'ajout d'un produit fonctionne comme au TP 6.

### Étape 1 : constater le problème

1. Ajouter un produit dont le nom est `<script>alert('XSS')</script>`. Ouvrir `index.php` : que se passe-t-il ?
2. Ouvrir `data/products.json` : que contient le nom du produit ?
3. Supprimer ce produit à la main dans `data/products.json` avant de continuer.

### Étape 2 : échapper à l'affichage

1. Dans `inc/functions.php`, écrire une fonction `e($value)` qui échappe une valeur pour l'afficher dans une page HTML.
2. L'utiliser dans `index.php` pour le nom et la catégorie.
3. Refaire le test de l'étape 1 : le nom doit s'afficher tel quel, comme du texte. Regarder le code source de la page (`Ctrl + U`).

<details>
<summary>💡 Comment empêcher le navigateur d'interpréter du HTML dans une donnée ?</summary>

Les caractères spéciaux du HTML (`<`, `>`, `&`, `"`, `'`) sont remplacés par des codes (`&lt;`, `&gt;`...) que le navigateur affiche comme du texte. On échappe **à l'affichage**, pas à l'enregistrement : la donnée reste intacte dans le fichier.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`htmlspecialchars`](https://www.php.net/manual/fr/function.htmlspecialchars.php) : convertit les caractères spéciaux en entités HTML.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
// Échappe une valeur avant de l'afficher dans la page
function e($value)
{
    return htmlspecialchars($value, ENT_QUOTES, 'UTF-8');
}
```

Dans la page : `<h3><?= e($product['name']) ?></h3>`

</details>
</details>
</details>

### Étape 3 : valider côté serveur

Dans `add.php`, contrôler les valeurs reçues avant tout enregistrement, avec un message par erreur :

| Champ | Règle |
| --- | --- |
| Nom | obligatoire, 100 caractères maximum |
| Catégorie | obligatoire |
| Prix | un nombre, positif ou nul |
| Taux de remise | un nombre compris entre 0 et 1 |

Le produit n'est enregistré que s'il n'y a aucune erreur. Les erreurs s'affichent en liste au-dessus du formulaire.

<details>
<summary>💡 Comment organiser les contrôles ?</summary>

* un tableau `$errors`, vide au départ, auquel on ajoute un message par règle non respectée (`$errors[] = '...'`) ;
* l'enregistrement n'a lieu que si `count($errors) === 0` ;
* `trim()` retire les espaces autour d'un texte (un nom fait de espaces n'est pas un nom) ;
* `?? ''` donne une chaîne vide si le champ n'a pas été envoyé : le HTML est contournable, un champ peut manquer.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`trim`](https://www.php.net/manual/fr/function.trim.php) : retirer les espaces en début et fin de texte ;
* [`strlen`](https://www.php.net/manual/fr/function.strlen.php) : longueur d'un texte, en octets (un accent compte pour 2) ;
* [`is_numeric`](https://www.php.net/manual/fr/function.is-numeric.php) : vérifier qu'une valeur est un nombre ;
* [Opérateur de coalescence nulle `??`](https://www.php.net/manual/fr/language.operators.comparison.php#language.operators.comparison.coalesce).

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
$errors = [];

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    // ?? '' : valeur vide si le champ n'est pas envoyé
    $name = trim($_POST['name'] ?? '');
    $price = $_POST['price'] ?? '';

    if ($name === '') {
        $errors[] = 'Le nom est obligatoire.';
    } elseif (strlen($name) > 100) {
        $errors[] = 'Le nom ne doit pas dépasser 100 caractères.';
    }

    if (!is_numeric($price) || $price < 0) {
        $errors[] = 'Le prix doit être un nombre positif ou nul.';
    }

    // ... même principe pour la catégorie et le taux de remise

    if (count($errors) === 0) {
        // enregistrement du produit
    }
}
```

Affichage des erreurs :

```php
<?php if (count($errors) > 0) : ?>
    <ul>
        <?php foreach ($errors as $error) : ?>
            <li><?= $error ?></li>
        <?php endforeach ?>
    </ul>
<?php endif ?>
```

</details>
</details>
</details>

Pour tester sans être arrêté par le navigateur : dans les outils (`F12`), supprimer l'attribut `required` d'un champ, puis envoyer le formulaire vide.

### Étape 4 : conserver les valeurs saisies

Quand le formulaire est refusé, remettre dans chaque champ la valeur que l'utilisateur avait saisie, pour qu'il n'ait pas à tout retaper.

<details>
<summary>💡 Comment préremplir un champ ?</summary>

L'attribut `value` d'un `<input>` donne sa valeur de départ. La valeur vient de l'utilisateur : il faut donc l'**échapper** avec `e()`. Prévoir des valeurs vides au départ, pour que la page fonctionne aussi à la première visite (`$name = '';`...).

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
// Valeurs affichées dans le formulaire : vides à la première visite
$name = '';

// ... puis dans le POST : $name = trim($_POST['name'] ?? '');
```

```html
<input type="text" id="name" name="name" value="<?= e($name) ?>" required>
```

</details>
</details>

### Étape 5 : rediriger après l'enregistrement

Après un ajout réussi, rediriger vers `index.php` (la liste) à la place du message `Produit ajouté.`.

<details>
<summary>💡 Pourquoi rediriger ?</summary>

Sans redirection, la page affichée est la réponse à un POST : recharger la page renvoie le formulaire et crée un doublon. Avec une redirection, le navigateur affiche une page obtenue en GET : on peut la recharger sans danger. Après `header()`, il faut arrêter le script avec `exit`.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`header`](https://www.php.net/manual/fr/function.header.php) : envoyer un en-tête HTTP, par exemple `Location`.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
// Redirection : recharger la page ne renvoie plus le formulaire
header('Location: index.php');
exit;
```

</details>
</details>
</details>

### Vérifications

1. Un nom `<script>alert('XSS')</script>` s'affiche comme du texte dans la liste, sans alerte.
2. Un formulaire vide (attribut `required` supprimé) est refusé avec les messages d'erreur, et rien n'est enregistré.
3. Un prix `-5` est refusé ; en cas de refus, les valeurs saisies restent dans le formulaire.
4. Un ajout valide ramène à la liste ; recharger la liste (`F5`) n'ajoute rien.

### Pour aller plus loin

1. Transformer la fonction `e()` pour accepter un nombre (essayer `e(450)`) : que se passe-t-il ?
2. Interdire les doublons : refuser un produit dont le nom existe déjà.
3. Remplacer `strlen` par `mb_strlen` (extension `mbstring`, à installer parfois à part) : qu'est-ce qui change avec les accents ?
4. Envoyer le formulaire avec `curl` pour contourner complètement le navigateur :

   ```bash
   curl -i -X POST -d "name=" -d "category=" -d "price=abc" -d "sale_rate=5" http://localhost:8000/add.php
   ```
