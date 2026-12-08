# TP4 bonus : En-tête, pied de page et menu actif

> Bonus, pour celles et ceux qui ont terminé le TP 4. Il n'est pas nécessaire pour la suite.

## Contexte

> **De :** Lola Zerty, lead développeuse · **Objet :** Le menu, c'est bien, le reste aussi
>
> Salut,
>
> Merci pour le menu commun. Il reste deux choses qui me gênent : le début et la fin du HTML sont encore à écrire dans chaque page, et l'onglet du navigateur affiche le même titre partout. Je voudrais aussi qu'on voie dans le menu sur quelle page on est.
>
> Et le client veut une page FAQ : je voudrais que ça te prenne deux minutes.
>
> Lola

Vous allez sortir de chaque page tout ce qui est commun (début du HTML, pied de page, menu), et faire varier ce qui change d'une page à l'autre.

## Objectif

Découper une page en `header.php` et `footer.php`, passer une variable de la page au fichier inclus, et repérer la page courante.

## Prérequis

* le TP 4, dont le site (quatre pages et `menu.php`) est repris.

## À savoir : une variable est visible dans le fichier inclus

Un fichier inclus avec `include` voit les variables définies avant l'`include` : c'est comme si son contenu était écrit à cet endroit.

```php
<?php $title = 'Contact'; include 'header.php' ?>
```

Dans `header.php`, `$title` vaut `'Contact'`.

PHP sait aussi quelle page le navigateur a demandée : `$_SERVER['SCRIPT_NAME']` contient par exemple `/contact.php`, et [`basename`](https://www.php.net/manual/fr/function.basename.php) en garde le nom de fichier, `contact.php`.

## Ce qui est fourni

```text
01-depart/
  index.php, contact.php, cgv.php, legals.php   les quatre pages du TP 4
  menu.php                                      le menu commun
```

## Travail demandé

### Mise en route

1. Dans `01-depart/`, lancer :

   ```bash
   php -S localhost:8000
   ```

2. Ouvrir <http://localhost:8000/index.php> puis les autres pages.
3. Avec `Ctrl + U`, constater que le HTML renvoyé n'a ni `<html>`, ni `<head>`, ni `<title>` : le navigateur les ajoute lui-même.

### Étape 1 : le pied de page

Créer `footer.php` avec un pied de page : `© ` suivi de l'année courante, `L'Atelier du Meuble`, et les liens vers les CGV et les mentions légales. L'inclure à la fin de chacune des quatre pages.

Vérifier avec `Ctrl + U` qu'il apparaît partout, et que l'année est bien celle d'aujourd'hui, sans l'avoir écrite en dur.

<details>
<summary>💡 Comment obtenir l'année courante ?</summary>

PHP sait formater la date du jour.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`date`](https://www.php.net/manual/fr/function.date.php) : formater la date et l'heure ; `'Y'` donne l'année sur quatre chiffres.

<details>
<summary>🆘 Toujours coincé ?</summary>

Dans `footer.php` :

```php
<footer>
    <p>
        © <?= date('Y') ?> L'Atelier du Meuble ·
        <a href="cgv.php">CGV</a> |
        <a href="legals.php">Mentions légales</a>
    </p>
</footer>
```

À la fin de chaque page :

```php
<?php include 'footer.php' ?>
```

</details>
</details>
</details>

### Étape 2 : l'en-tête et le titre de chaque page

Créer `header.php` avec le début du document HTML : `<!DOCTYPE html>`, `<html lang="fr">`, un `<head>` avec `<meta charset="utf-8">` et un `<title>`, puis l'ouverture de `<body>` et l'inclusion du menu. Le titre doit être de la forme `Contact | L'Atelier du Meuble`, avec la première partie propre à chaque page.

Dans chaque page, remplacer l'inclusion de `menu.php` par celle de `header.php`, après avoir défini le titre de la page dans une variable `$title`.

Comme `header.php` ouvre `<body>` et `<html>`, `footer.php` doit les fermer : ajouter `</body>` et `</html>` à la fin de `footer.php`.

Vérifier : chaque page a son titre dans l'onglet du navigateur, et le code source (`Ctrl + U`) est un document HTML complet.

**Que constate-t-on ?** Que se passe-t-il si on retire `include 'footer.php'` d'une page ?

<details>
<summary>💡 Comment la page donne-t-elle son titre à l'en-tête ?</summary>

Une variable définie dans la page, avant l'`include`, est visible dans le fichier inclus.

<details>
<summary>🆘 Toujours coincé ?</summary>

Dans `header.php` :

```php
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="utf-8">
    <title><?= $title ?> | L'Atelier du Meuble</title>
</head>
<body>
<?php include 'menu.php' ?>
```

Au début de `contact.php`, à la place de l'inclusion du menu :

```php
<?php $title = 'Contact'; include 'header.php' ?>
```

Et à la fin de `footer.php`, après le pied de page :

```html
</body>
</html>
```

</details>
</details>

### Étape 3 : le lien de la page courante

Dans `menu.php`, rendre le lien de la page affichée non cliquable et en gras (`<strong>` à la place de `<a>`).

Pour que le menu ne répète pas le même code quatre fois, le décrire par un tableau associatif `fichier => libellé` et le parcourir avec `foreach`. Comparer le fichier de chaque entrée au fichier de la page courante.

<details>
<summary>💡 Comment connaître la page courante, et comment parcourir un tableau associatif ?</summary>

`basename($_SERVER['SCRIPT_NAME'])` donne le nom du fichier demandé. Un `foreach` peut récupérer la clé et la valeur : `foreach ($links as $file => $label)`.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
<?php

// Les pages du site : fichier => libellé du lien
$links = [
    'index.php' => 'Accueil',
    'contact.php' => 'Contact',
    'cgv.php' => 'CGV',
    'legals.php' => 'Mentions légales',
];

// Le fichier de la page demandée par le navigateur
$current = basename($_SERVER['SCRIPT_NAME']);

?>
<nav>
    <?php foreach ($links as $file => $label) : ?>
        <?php if ($file === $current) : ?>
            <strong><?= $label ?></strong>
        <?php else : ?>
            <a href="<?= $file ?>"><?= $label ?></a>
        <?php endif ?>
    <?php endforeach ?>
</nav>
```

</details>
</details>
</details>

### Étape 4 : la page FAQ

Créer `faq.php` (titre `Questions fréquentes` et une phrase de texte) sur le même modèle que les autres pages, et l'ajouter au menu.

Combien de lignes faut-il modifier dans les fichiers existants pour que la FAQ apparaisse dans le menu de toutes les pages ?

### Vérifications

1. Les cinq pages ont chacune leur titre dans l'onglet du navigateur (`Accueil | L'Atelier du Meuble`, etc.).
2. Sur chaque page, le lien de la page courante est en gras et non cliquable, les autres sont des liens.
3. Le pied de page apparaît sur les cinq pages, avec l'année courante.
4. `Ctrl + U` : un document HTML complet, avec une seule balise `<html>`, `<head>` et `<body>`.
5. Aucun avertissement PHP (`Warning`, `Undefined variable`) dans la page.

### Pour aller plus loin

1. Retirer la définition de `$title` d'une page : lire le message de PHP. Comment prévoir un titre par défaut dans `header.php` (indice : `??`) ?
2. Le titre vient ici du code de la page. S'il venait de l'URL, qu'aurait-il fallu faire avant de l'afficher (voir le TP 3 bonus) ?
