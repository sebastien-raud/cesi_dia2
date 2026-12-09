# TP10 : Connexion via `User`

## Contexte

> **De :** Lola Zerty, lead développeuse · **Objet :** On passe à la base de données
>
> Salut,
>
> Garder les utilisateurs dans un fichier PHP, ça ne tient pas dès qu'il y en a plus d'un ou qu'on veut en ajouter depuis le back-office. J'ai créé une base SQLite avec une table `users`, une classe `User` pour la lire et un `inc/bootstrap.php` qui prépare tout au début de chaque page.
>
> Il ne reste qu'à brancher la connexion dessus et à supprimer `data/users.php`.
>
> Lola

Les utilisateurs quittent le fichier PHP pour une **base de données**, lue par une classe `User` fournie.

## Objectif

Brancher la connexion sur la classe `User` fournie et supprimer `data/users.php`.

## Prérequis

* Séquence « PDO et SQLite » ;
* le TP 9, dont le projet est repris.

## Ce qui est fourni

```text
01-depart/
  create-db.php   script qui crée la base, ses tables et ses données de départ
  inc/db.php          connectDb() : ouvre la connexion PDO vers data/app.db
  src/User.php        la classe User : setConnection() et findByUsername()
  inc/bootstrap.php   session, fonctions communes, connexion à la base et injection dans User
  login.php       la connexion du TP 9, qui lit encore data/users.php
  index.php, add.php, inc/functions.php, src/Product.php, inc/menu.php, data/   le projet du TP 9
```

`index.php`, `add.php` et `login.php` commencent désormais par `require 'inc/bootstrap.php';`, qui remplace `session_start()` et `require 'inc/functions.php';`.

## Travail demandé

### Mise en route

1. Dans `01-depart/`, créer la base (une seule fois) :

   ```bash
   php create-db.php
   ```

2. Lancer `php -S localhost:8000` et vérifier que la connexion fonctionne toujours (`admin` / `atelier2026`).
3. Facultatif : ouvrir `data/app.db` avec un client SQLite (extension de l'éditeur, DB Browser for SQLite, ou `sqlite3`) et regarder la table `users`.

### Étape 1 : lire le code fourni

Répondre aux questions en lisant `inc/db.php`, `src/User.php` et `inc/bootstrap.php` :

1. Où la connexion à la base est-elle **créée** ? Où est-elle **donnée** à `User` ?
2. Pourquoi la classe `User` ne crée-t-elle pas elle-même sa connexion ?
3. Que renvoie `User::findByUsername()` quand l'identifiant n'existe pas ?
4. Où la valeur de `$username` est-elle placée dans la requête SQL ? Pourquoi ne pas écrire `... WHERE username = '$username'` ?

### Étape 2 : brancher la connexion sur `User`

Dans `login.php`, remplacer la lecture de `data/users.php` par `User::findByUsername()`.

<details>
<summary>💡 Comment utiliser l'objet retourné ?</summary>

`User::findByUsername($username)` retourne un objet `User` ou `null`. Le hash est dans la propriété `password_hash` de l'objet, que l'on passe à `password_verify` comme auparavant. On mémorise dans la session l'identifiant de l'utilisateur (`$user->username`).

<details>
<summary>🆘 Toujours coincé ?</summary>

```php
// L'utilisateur est lu en base : null s'il n'existe pas
$user = User::findByUsername($username);

if ($user !== null && password_verify($password, $user->password_hash)) {
    session_regenerate_id(true);
    $_SESSION['user'] = $user->username;

    header('Location: index.php');
    exit;
}
```

</details>
</details>

### Étape 3 : supprimer `data/users.php`

1. Supprimer la ligne `$users = require ...` de `login.php`, puis le fichier `data/users.php`.
2. Se déconnecter puis se reconnecter : le résultat doit être identique.

### Vérifications

1. `admin` / `atelier2026` : connexion réussie, comme au TP 9.
2. Mauvais mot de passe, identifiant inconnu : le même message d'erreur.
3. `data/users.php` n'existe plus et la connexion fonctionne toujours : l'utilisateur est bien lu en base.
4. Supprimer `data/app.db` puis relancer la page : lire le message d'erreur (il dit quoi faire).

### Pour aller plus loin

1. Ajouter un second utilisateur directement dans la base, avec un hash généré par `password_hash`, et se connecter avec.
2. Écrire `User::create($username, $password)` qui insère un utilisateur avec son hash, en suivant le modèle de `findByUsername()`.
3. Que se passerait-il si on écrivait `"... WHERE username = '$username'"` avec l'identifiant `' OR '1'='1` ? Essayer sur une copie du projet.
