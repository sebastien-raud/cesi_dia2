---
title: Formulaires et sécurité des saisies
---

# Formulaires et sécurité des saisies

GET, POST, validation, XSS

---

## Un formulaire HTML

```html
<form action="add.php" method="post">
  <input name="title">
  <input name="year" type="number">
  <button>Envoyer</button>
</form>
```

- `action` : la page qui reçoit, `method` : GET ou POST
- Chaque champ a besoin d'un attribut **`name`** : sans lui, il n'est pas envoyé

---

## GET ou POST

| | GET | POST |
| --- | --- | --- |
| Données | Dans l'URL (`?q=mistral`) | Dans le corps |
| Usage | **Lire** : recherche | **Modifier** : ajout |
| Marque-page | Oui | Non |
| Rechargement | Sans danger | Confirmation |

- Un mot de passe ne passe jamais dans une URL

---

## Recevoir les données

```php
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $title = $_POST['title'] ?? '';
    $year = $_POST['year'] ?? '';
}

$search = $_GET['q'] ?? '';
```

- `$_GET` et `$_POST` : des tableaux associatifs remplis par PHP
- `??` : valeur par défaut si le champ est absent
- Tout ce qui arrive est du **texte**, même un nombre

<!-- Onglet Réseau (F12) : on voit la requête, ses paramètres et la réponse. -->

---

## Ne jamais faire confiance à une saisie

- `required`, `type="number"`, `maxlength` : confort pour l'utilisateur, **pas une protection**
- N'importe qui peut envoyer ce qu'il veut avec un outil, sans passer par la page
- Le serveur **contrôle toujours** : champ présent, non vide, nombre valide, longueur, plage

---

## Valider côté serveur

```php
$errors = [];

if (trim($title) === '') {
    $errors['title'] = 'Le titre est obligatoire.';
}
if (!ctype_digit($year) || (int) $year < 1900) {
    $errors['year'] = 'L\'année est invalide.';
}

if ($errors === []) {
    // enregistrer
}
```

- Accumuler les erreurs par champ, puis les afficher à côté du champ
- Réafficher les valeurs saisies : l'utilisateur ne retape pas tout

---

## Le XSS

**Cross-Site Scripting** : un visiteur saisit du HTML ou du JavaScript, le site l'affiche tel quel, le navigateur des autres visiteurs l'**exécute**.

```html
<script>alert('XSS')</script>
```

- Vol de session, faux formulaires, redirections
- Touche tous les endroits où une saisie est écrite dans une page

---

## Se protéger : échapper à l'affichage

```php
function e(string $value): string
{
    return htmlspecialchars($value, ENT_QUOTES, 'UTF-8');
}
?>
<p><?= e($album['title']) ?></p>
```

- `<`, `>`, `&`, `"`, `'` deviennent des entités (`&lt;`...) : affichées comme **texte**
- Échapper **à l'affichage**, pas à l'enregistrement : la donnée reste intacte
- Échapper **partout**, même ce qui « vient de la base »

---

## Rediriger après un POST

Sans redirection, recharger la page **renvoie le formulaire** : l'élément est ajouté deux fois.

```php
// ... enregistrement réussi
header('Location: /products.php');
exit;
```

- Le POST enregistre, puis le navigateur est renvoyé vers une page en GET
- `exit` : sans lui, le reste du script s'exécute quand même

---

## En résumé

| Risque | Parade |
| --- | --- |
| Saisie invalide | Valider côté serveur |
| XSS | `htmlspecialchars` à l'affichage |
| Double envoi | Redirection après POST |
| Champ absent | `??` et `isset` |

---

## Des questions ?

---

## Sources

- [Variables externes](https://www.php.net/manual/fr/language.variables.external.php), [`$_POST`](https://www.php.net/manual/fr/reserved.variables.post.php)
- [`htmlspecialchars`](https://www.php.net/manual/fr/function.htmlspecialchars.php), [`filter_var`](https://www.php.net/manual/fr/function.filter-var.php)
- [Cross-site scripting (OWASP)](https://owasp.org/www-community/attacks/xss/)
- [Post/Redirect/Get](https://en.wikipedia.org/wiki/Post/Redirect/Get)
