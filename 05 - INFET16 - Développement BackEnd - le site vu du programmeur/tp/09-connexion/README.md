# TP9 : Connexion et protection des pages

## Contexte

> **De :** Lola Zerty, lead développeuse · **Objet :** Le back-office est ouvert à tous
>
> Salut,
>
> Aujourd'hui, n'importe qui peut ouvrir la liste et ajouter des produits : il suffit de connaître l'adresse. Il faut réserver l'administration à des utilisateurs connectés.
>
> Le formulaire de connexion est là, et j'ai créé `data/users.php` avec un utilisateur : `admin`, mot de passe `atelier2026`. Tu y verras un hash, pas le mot de passe : c'est voulu.
>
> Lola

Vous allez authentifier un utilisateur avec une **session** et réserver les pages d'administration.

## Objectif

Authentifier l'utilisateur avec une session et réserver les pages d'administration.

![Connexion et session : redirection vers login.php, session côté serveur, cookie PHPSESSID](connexion-session.svg)

Parcours attendu à la fin du TP : le cookie ne contient qu'un identifiant, l'utilisateur est mémorisé côté serveur dans la session.

## Prérequis

* Séquence « Sessions et cookies » ;
* le TP 8, dont le projet est repris.

## Ce qui est fourni

```text
01-depart/
  data/users.php   l'utilisateur admin et le hash de son mot de passe
  login.php        le formulaire de connexion, pas encore branché
  index.php, add.php, inc/functions.php, src/Product.php, data/products.json   le projet du TP 8
  contact.php, cgv.php, legals.php, inc/menu.php
```

## Travail demandé

### Mise en route

1. Dans `01-depart/`, lancer `php -S localhost:8000`.
2. Ouvrir <http://localhost:8000/index.php> : la liste s'affiche sans aucun contrôle.

### Étape 1 : comprendre le hash

1. Ouvrir `data/users.php` : repérer ce qui est stocké à la place du mot de passe.
2. Dans un terminal, exécuter deux fois :

   ```bash
   php -r 'echo password_hash("atelier2026", PASSWORD_DEFAULT), "\n";'
   ```

   Les deux résultats sont-ils identiques ? Pourquoi ?
3. Vérifier qu'un mot de passe correspond à un hash :

   ```bash
   php -r 'var_dump(password_verify("atelier2026", password_hash("atelier2026", PASSWORD_DEFAULT)));'
   ```

### Étape 2 : se connecter

Dans `login.php`, traiter le formulaire :

1. démarrer la session ;
2. charger les utilisateurs depuis `data/users.php` ;
3. si l'identifiant existe et que le mot de passe correspond au hash : mémoriser l'utilisateur dans la session, puis rediriger vers `index.php` ;
4. sinon, afficher `Identifiant ou mot de passe incorrect.` au-dessus du formulaire.

<details>
<summary>💡 Comment mémoriser qui est connecté ?</summary>

La session est un tableau `$_SESSION` conservé côté serveur entre les requêtes ; le navigateur ne garde que son identifiant, dans un cookie. Il faut appeler `session_start()` **avant toute sortie** (avant le moindre HTML), sinon PHP ne peut plus envoyer le cookie. Pour comparer un mot de passe à un hash, on n'utilise pas `==` : la fonction qui connaît l'algorithme est `password_verify`.

Le fichier `users.php` se termine par `return [...]` : l'instruction `require` renvoie cette valeur, on peut donc écrire `$users = require ...`.

<details>
<summary>📖 Que lire dans la documentation ?</summary>

* [`session_start`](https://www.php.net/manual/fr/function.session-start.php) : démarrer ou reprendre une session ;
* [`$_SESSION`](https://www.php.net/manual/fr/reserved.variables.session.php) : les variables de session ;
* [`password_verify`](https://www.php.net/manual/fr/function.password-verify.php) : vérifier un mot de passe par rapport à un hash.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
<?php

// La session doit être démarrée avant toute sortie vers le navigateur
session_start();

require 'inc/functions.php';

// Le fichier retourne un tableau : require peut en renvoyer la valeur
$users = require __DIR__ . '/data/users.php';

$error = '';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $username = trim($_POST['username'] ?? '');
    $password = $_POST['password'] ?? '';

    // Même message si l'identifiant est inconnu ou si le mot de passe est faux
    if (isset($users[$username]) && password_verify($password, $users[$username])) {
        // Nouvel identifiant de session après la connexion (protège de la fixation de session)
        session_regenerate_id(true);
        $_SESSION['user'] = $username;

        header('Location: index.php');
        exit;
    }

    $error = 'Identifiant ou mot de passe incorrect.';
}

?>
```

Dans la page, pour l'erreur :

```php
<?php if ($error !== '') : ?>
    <p><?= $error ?></p>
<?php endif ?>
```

</details>
</details>
</details>

À ce stade, la connexion fonctionne, mais rien n'est encore protégé : `index.php` s'ouvre toujours sans connexion.

### Étape 3 : protéger les pages

1. Dans `inc/functions.php`, écrire une fonction `requireLogin()` : si personne n'est connecté, elle redirige vers `login.php`.
2. L'appeler au début de `index.php` et de `add.php`, après `session_start()`.

<details>
<summary>💡 Comment savoir si quelqu'un est connecté ?</summary>

À l'étape 2, la connexion a rempli `$_SESSION['user']`. Une personne est connectée si cette clé existe dans la session : `isset($_SESSION['user'])`. Une redirection avec `header()` est toujours suivie de `exit`, sinon la page continue de s'exécuter.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
// Réserve une page aux utilisateurs connectés : sinon, redirection vers la connexion
function requireLogin()
{
    if (!isset($_SESSION['user'])) {
        header('Location: login.php');
        exit;
    }
}
```

Au début de `index.php` et `add.php` :

```php
session_start();

require 'inc/functions.php';

// Page réservée aux utilisateurs connectés
requireLogin();
```

</details>
</details>

### Étape 4 : se déconnecter

Créer `logout.php` qui détruit la session puis redirige vers `login.php`, et ajouter un lien `Déconnexion` au menu.

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
<?php

session_start();

// Détruit la session côté serveur : l'utilisateur n'est plus connecté
session_destroy();

header('Location: login.php');
exit;
```

Dans `inc/menu.php` : `<a href="logout.php">Déconnexion</a>`.

</details>

### Vérifications

1. Sans être connecté, ouvrir `index.php` ou `add.php` : redirection vers `login.php`.
2. Se tromper de mot de passe, puis d'identifiant : le même message d'erreur s'affiche (on ne dit pas lequel des deux est faux).
3. Se connecter avec `admin` / `atelier2026` : redirection vers la liste, et `add.php` est accessible.
4. Se déconnecter, puis rouvrir `index.php` : retour à la connexion.
5. Dans les outils du navigateur (`F12`, onglet Stockage ou Application, cookies), repérer le cookie `PHPSESSID` : c'est tout ce que le navigateur conserve de la session.

### Pour aller plus loin

1. Afficher dans le menu `Connecté : admin` quand une session est ouverte.
2. Ouvrir le site dans une fenêtre de navigation privée : êtes-vous connecté ? Pourquoi ?
3. Supprimer le cookie `PHPSESSID` dans les outils du navigateur, puis recharger `index.php` : que se passe-t-il ?
4. `contact.php`, `cgv.php` et `legals.php` doivent-elles être protégées ? Pourquoi les laisse-t-on publiques ?
