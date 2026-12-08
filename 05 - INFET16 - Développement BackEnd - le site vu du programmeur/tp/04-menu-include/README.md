# TP4 : Menu et pages communes

## Contexte

> **De :** Lola Zerty, lead développeuse · **Objet :** Le menu, partout
>
> Salut,
>
> Le site a maintenant deux pages, l'accueil et le contact, et il en faudra d'autres : les CGV et les mentions légales sont obligatoires. Philippe a copié le menu dans chaque page, mais je ne le sens pas : à chaque nouvelle page, il faudra le retoucher partout.
>
> Ajoute les deux pages, dans l'ordre que tu veux, et dis-moi ce que tu en penses.
>
> Lola

Vous allez constater le problème d'un menu copié dans chaque page, puis le résoudre avec `include`.

## Objectif

Mettre en commun un morceau de page grâce à `include`.

## Prérequis

* Séquence « Include et require » ;
* le TP 3, dont la page `index.php` est reprise.

## Ce qui est fourni

```text
01-depart/
  index.php     la page produits du TP 3
  contact.php   la page de contact : coordonnées et formulaire
```

## Travail demandé

### Mise en route

1. Dans `01-depart/`, lancer :

   ```bash
   php -S localhost:8000
   ```

2. Ouvrir <http://localhost:8000/index.php> puis <http://localhost:8000/contact.php>.
3. Lire le code de `contact.php` : repérer ce qui est du HTML et ce qui est du PHP (il n'y en a pas).

### Étape 1 : un menu dans chaque page

Ajouter en haut de `index.php` et de `contact.php` un menu avec un lien vers chacune des deux pages. Vérifier qu'on peut passer de l'une à l'autre.

<details>
<summary>💡 Quelle balise pour un menu ?</summary>

La balise `<nav>` regroupe les liens de navigation ; chaque lien est un `<a href="...">` vers le nom du fichier.

<details>
<summary>🆘 Toujours coincé ?</summary>

```html
<nav>
    <a href="index.php">Accueil</a> |
    <a href="contact.php">Contact</a>
</nav>
```

</details>
</details>

### Étape 2 : une page de plus

Créer `cgv.php` avec un titre `Conditions générales de vente` et une phrase de texte, et ajouter un lien `CGV` au menu.

**Que constate-t-on ?** Combien de fichiers faut-il modifier pour un seul lien de plus ?

### Étape 3 : un menu défini une seule fois

Mettre le menu dans un fichier `menu.php`, puis l'inclure dans chaque page à la place du menu copié.

<details>
<summary>💡 Comment inclure un fichier ?</summary>

L'instruction `include` insère le contenu d'un autre fichier à l'endroit où elle se trouve. Le fichier inclus peut contenir du HTML pur : il n'a pas besoin de balise PHP.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`include`](https://www.php.net/manual/fr/function.include.php) : inclure et évaluer un fichier.

<details>
<summary>🆘 Toujours coincé ?</summary>

Dans `menu.php`, seulement le menu :

```html
<nav>
    <a href="index.php">Accueil</a> |
    <a href="contact.php">Contact</a> |
    <a href="cgv.php">CGV</a>
</nav>
```

Dans chaque page, à la place du menu copié :

```php
<?php include 'menu.php' ?>
```

</details>
</details>
</details>

### Étape 4 : encore une page

Créer `legals.php` (titre `Mentions légales` et une phrase de texte), l'ajouter au menu et l'inclure. Combien de fichiers faut-il modifier cette fois pour que le lien apparaisse dans toutes les pages ?

### Vérifications

1. Les quatre pages (`index.php`, `contact.php`, `cgv.php`, `legals.php`) affichent le même menu avec quatre liens.
2. Ajouter un lien dans `menu.php` : il apparaît aussitôt dans toutes les pages.
3. Dans le navigateur, « Afficher le code source de la page » (`Ctrl + U`) : le menu y est en HTML, sans trace de `include`.

### Pour aller plus loin

1. Renommer `menu.php` en `menu2.php` sans toucher aux pages : lire le message de PHP. Remplacer `include` par `require` dans une page et recommencer : quelle différence ?
2. Faire de même avec un pied de page (`footer.php`) commun à toutes les pages.
