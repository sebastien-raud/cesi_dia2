---
title: Sessions, authentification et upload
---

# Sessions, authentification et upload

Reconnaître un visiteur, protéger des pages, recevoir un fichier

---

## HTTP n'a pas de mémoire

- Chaque requête est **indépendante** : le serveur ne sait pas que deux requêtes viennent du même visiteur
- Pour « se souvenir » (connecté, panier), il faut un moyen de **reconnaître** le visiteur
- Deux outils : les **cookies** et les **sessions**

---

## Les cookies

```php
setcookie('theme', 'sombre', [
    'expires' => time() + 3600,
    'httponly' => true,
    'samesite' => 'Lax',
]);

$theme = $_COOKIE['theme'] ?? 'clair';
```

- Une petite donnée **stockée dans le navigateur**, renvoyée à chaque requête
- **Modifiable** par l'utilisateur : jamais de donnée de confiance dedans
- `setcookie` avant toute sortie (c'est un en-tête HTTP)

---

## Les sessions

```php
session_start();

$_SESSION['user'] = 'renaud';

echo $_SESSION['user'] ?? 'visiteur';
```

- Les données sont **côté serveur**
- Le navigateur ne garde qu'un **identifiant** dans un cookie (`PHPSESSID`)
- `session_start()` en tout début de page, avant toute sortie

---

## Le chemin d'une session

| Étape | Qui | Quoi |
| --- | --- | --- |
| 1 | Navigateur | Première requête, sans cookie |
| 2 | Serveur | `session_start()` crée la session, renvoie `PHPSESSID` |
| 3 | Navigateur | Renvoie `PHPSESSID` à chaque requête |
| 4 | Serveur | Retrouve les données de cette session |

- Voler l'identifiant, c'est prendre la session : d'où `httponly` et HTTPS

---

## Ne jamais stocker un mot de passe en clair

- Une base de données qui fuit expose tous les mots de passe
- On stocke un **hash** : une empreinte à sens unique
- Un **sel** aléatoire rend deux hash différents pour un même mot de passe
---

## password_hash et password_verify

```php
$hash = password_hash($password, PASSWORD_DEFAULT);   // à l'inscription

if (password_verify($password, $hash)) {              // à la connexion
    // identifiants corrects
}
```

- `password_hash` : algorithme, coût et sel sont **inclus** dans le résultat
- `password_verify` retrouve le sel dans le hash et compare
- Jamais de `==` entre un mot de passe et un hash

---

## Se connecter

```php
session_start();

if (isset($users[$name]) && password_verify($password, $users[$name])) {
    session_regenerate_id(true);
    $_SESSION['user'] = $name;
    header('Location: /admin.php');
    exit;
}
$error = 'Identifiants incorrects.';
```

- Même message si le nom n'existe pas ou si le mot de passe est faux
- `session_regenerate_id(true)` : nouvel identifiant après connexion

---

## Protéger une page, se déconnecter

```php
// en tête de chaque page protégée
session_start();
if (!isset($_SESSION['user'])) {
    header('Location: /login.php');
    exit;
}
```

```php
// déconnexion
session_start();
$_SESSION = [];
session_destroy();
```

---

## Upload : le formulaire

```html
<form method="post" enctype="multipart/form-data">
  <input type="file" name="image">
  <button>Envoyer</button>
</form>
```

- **`enctype="multipart/form-data"`** obligatoire, sinon le fichier n'arrive pas
- Les informations sont dans `$_FILES['image']`, pas dans `$_POST`

---

## Upload : ce que PHP reçoit

```php
$_FILES['image'] = [
    'name' => 'photo.png',        // nom d'origine (falsifiable)
    'type' => 'image/png',        // type annoncé (falsifiable)
    'tmp_name' => '/tmp/phpAb12', // fichier temporaire
    'error' => 0,                 // UPLOAD_ERR_OK
    'size' => 20480,              // octets
];
```

- Le fichier est dans un dossier **temporaire**, supprimé à la fin de la requête

---

## Upload : contrôler puis ranger

- Vérifier `error`, puis la **taille**
- Lire le **vrai type** du fichier (`finfo`), pas celui annoncé par le navigateur
- Choisir **soi-même** le nom : aléatoire, extension déduite du type
- `move_uploaded_file($tmp, $destination)` pour l'enregistrer

```php
$name = bin2hex(random_bytes(8)) . '.png';
move_uploaded_file($file['tmp_name'], __DIR__ . '/uploads/' . $name);
```

- Un `.php` déguisé en image dans un dossier exécutable : prise de contrôle du serveur

---

## Des questions ?

---

## Sources

- [Les sessions](https://www.php.net/manual/fr/book.session.php)
- [`setcookie`](https://www.php.net/manual/fr/function.setcookie.php)
- [`password_hash`](https://www.php.net/manual/fr/function.password-hash.php), [`password_verify`](https://www.php.net/manual/fr/function.password-verify.php)
- [Gestion de l'upload](https://www.php.net/manual/fr/features.file-upload.php)
- [Session management (OWASP)](https://cheatsheetseries.owasp.org/cheatsheets/Session_Management_Cheat_Sheet.html)
