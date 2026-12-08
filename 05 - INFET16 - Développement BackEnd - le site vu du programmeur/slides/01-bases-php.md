---
title: Les bases de PHP
---

# Les bases de PHP

Du script isolé à la page HTML dynamique

---

## Un peu d'histoire

<img class="schema" src="./public/php-historique.svg" alt="Frise : PHP Tools 1994, PHP/FI 1995, PHP 3 1998, PHP 4 2000, PHP 5 2004, PHP 7 2015, PHP 8 2020">

<!--
- 1994 : Rasmus Lerdorf écrit des outils pour sa page personnelle (« Personal Home Page Tools »).
- 1995 : diffusion publique (PHP/FI) : formulaires et bases de données.
- 1998 : PHP 3, réécrit par Zeev Suraski et Andi Gutmans ; le nom devient « PHP: Hypertext Preprocessor ».
- 2000 : PHP 4, moteur Zend.
- 2004 : PHP 5, vraie programmation objet.
- 2015 : PHP 7, performances nettement meilleures.
- 2020 : PHP 8, `match`, types union, compilation JIT.

Né comme un outil de bricolage, devenu un langage complet. Une version sort chaque année.
-->

---

## PHP sur le web aujourd'hui

- Le langage côté serveur **le plus répandu** : environ 3 sites sur 4 dont on connaît le langage serveur (W3Techs)
- Le moteur de **WordPress** (plus d'un site sur 3 dans le monde), de MediaWiki (Wikipédia), de Drupal, PrestaShop
- Des frameworks modernes : **Laravel**, Symfony
- Hébergement partout, souvent peu cher
- Concurrents : JavaScript (Node.js), Python, Java, C#

<!-- Chiffres W3Techs : à revérifier avant la séance, ils évoluent. -->

---

## PHP, côté serveur

- Un programme **exécuté par le serveur**, qui produit du HTML
- Le navigateur ne reçoit **jamais** le code PHP, seulement le résultat
- Pas de compilation : on modifie le fichier, on recharge la page
- Mêmes notions que Java et JavaScript, syntaxe différente

<!-- « Afficher le code source » dans le navigateur ne montre que du HTML : c'est la preuve que le PHP a déjà été exécuté. -->

---

## Un premier script

```php
<?php

echo 'Bonjour';
```

- `<?php` ouvre le code PHP, une instruction se termine par `;`
- En ligne de commande : `php script.php`
- Pour le web : `php -S localhost:8000` dans le dossier du site

---

## Commentaires

```php
// une ligne
# une ligne aussi

/* plusieurs
   lignes */
```

---

## Variables

```php
$firstName = 'Renaud';
$age = 74;
$height = 1.78;
$isSinger = true;
```

- Un nom précédé de **`$`**, puis lettre ou `_`, puis lettres, chiffres, `_`
- **Sensible à la casse** : `$age` et `$Age` sont deux variables
- Pas de type à déclarer : il est déduit de la valeur (typage dynamique)
- `var_dump($age)` affiche le type et la valeur

---

## Les types de base

| Type | Exemple | Contenu |
| --- | --- | --- |
| `string` | `'Renaud'` | Texte |
| `int` | `74` | Entier |
| `float` | `1.78` | Nombre à virgule |
| `bool` | `true` | Vrai ou faux |
| `array` | `[1, 2, 3]` | Liste ou table de valeurs |
| `null` | `null` | Aucune valeur |

---

## Guillemets simples ou doubles

```php
$firstName = 'Renaud';

echo "Bonjour $firstName";    // Bonjour Renaud
echo 'Bonjour $firstName';    // Bonjour $firstName
echo "Bonjour {$firstName}";  // idem, sans ambiguïté
```

- Doubles : les variables sont **remplacées**
- Simples : texte brut
- L'apostrophe dans du texte à simples guillemets s'échappe : `'C\'est'`

---

## Concaténation

```php
echo $firstName . ' ' . $lastName;

$text = 'Bonjour';
$text .= ' tout le monde';
```

- Le point colle des chaînes (le `+` ne le fait pas, comme en JavaScript)
- `.=` ajoute à la fin d'une variable

---

## Opérateurs arithmétiques

| Opérateur | Rôle | Exemple |
| --- | --- | --- |
| `+` `-` `*` | Opérations de base | `5 * 2` donne `10` |
| `/` | Division décimale | `5 / 2` donne `2.5` |
| `%` | Reste de la division | `5 % 2` donne `1` |
| `**` | Puissance | `5 ** 2` donne `25` |
| `++` `--` | Ajouter ou retirer 1 | `$i++` |
| `+=` `-=` | Modifier la variable | `$total += 5` |

---

## Comparer

| Opérateur | Rôle |
| --- | --- |
| `==` | Même valeur |
| **`===`** | Même valeur **et** même type |
| `!=` | Valeur différente |
| `!==` | Valeur ou type différent |
| `<` `<=` `>` `>=` | Inférieur, supérieur |

```php
var_dump(74 == '74');   // true
var_dump(74 === '74');  // false
```

<!-- Préférer === : == convertit les types et réserve des surprises. -->

---

## Combiner des conditions

| Opérateur | Rôle |
| --- | --- |
| `&&` | Et |
| `\|\|` | Ou |
| `!` | Non |
| `??` | Valeur par défaut si absent ou `null` |

```php
if ($isSinger && $age >= 65) { ... }

$nickname = $nickname ?? 'aucun';
```

---

## Condition : if

```php
if ($age < 18) {
    echo 'Mineur';
} elseif ($age < 65) {
    echo 'Actif';
} else {
    echo 'Retraité';
}
```

Une condition en une ligne (ternaire) :

```php
echo $isSinger ? 'Chante' : 'Ne chante pas';
```

---

## Condition : switch

```php
switch ($year) {
    case 1975:
        echo 'Premier album';
        break;
    case 1980:
        echo 'Marche à l\'ombre';
        break;
    default:
        echo 'Autre année';
}
```

- Compare avec `==`
- Sans `break`, PHP **continue dans le cas suivant**

---

## Condition : match

```php
$label = match ($year) {
    1975 => 'Premier album',
    1980 => 'Marche à l\'ombre',
    default => 'Autre année',
};
```

- Une **expression** : elle renvoie une valeur
- Pas de `break`, comparaison **stricte** (`===`)
- Erreur si aucun cas ne correspond et pas de `default`

---

## Tableaux indexés

```php
$albums = ['Amoureux de Paname', 'Laisse Béton', 'Mistral gagnant'];

echo $albums[0];             // Amoureux de Paname
$albums[] = 'Putain de camion';   // ajoute à la fin
echo count($albums);         // 4
```

- Les cases sont numérotées à partir de **0**

---

## Tableaux associatifs

```php
$album = [
    'title' => 'Marche à l\'ombre',
    'year' => 1980,
];

echo $album['title'];
$album['label'] = 'Polydor';
isset($album['producer']);   // false
```

- Des cases **nommées** : clé, puis valeur
- Plus parlant qu'un numéro

---

## Tableaux de tableaux

```php
$discography = [
    ['title' => 'Amoureux de Paname', 'year' => 1975],
    ['title' => 'Marche à l\'ombre', 'year' => 1980],
];

echo $discography[1]['title'];   // Marche à l'ombre
```

- Une **liste d'enregistrements** : la forme d'une table de base de données
- Première clé : la ligne, seconde : la colonne

---

## Boucles

```php
foreach ($albums as $title) {
    echo $title;
}

foreach ($discography as $album) {
    echo $album['year'] . ' : ' . $album['title'];
}

for ($i = 0; $i < 3; $i++) { ... }

while ($condition) { ... }
```

- `foreach` : la boucle la plus utilisée en PHP
- `continue` passe au tour suivant, `break` sort de la boucle

---

## Fonctions

```php
function ageAtRelease(int $releaseYear, int $birthYear = 1952): int
{
    return $releaseYear - $birthYear;
}

echo ageAtRelease(1975);   // 23
```

- Paramètres et retour **typés** (facultatif, recommandé), valeur par défaut possible
- Une fonction **ne voit pas** les variables du dehors : on les passe en paramètre

---

## Les fonctions de PHP

```php
strlen('Renaud');                    // 6
strtoupper('Renaud');                // RENAUD
str_contains('Mistral gagnant', 'gagnant');   // true
number_format(1290, 2, ',', ' ');    // 1 290,00
count($albums);
```

- Des centaines de fonctions fournies : on **cherche dans la documentation** avant d'écrire la sienne
- [php.net/manual/fr](https://www.php.net/manual/fr/)

---

## PHP dans une page HTML

```php
<?php $albums = ['Marche à l\'ombre', 'Mistral gagnant']; ?>
<h1>Discographie</h1>
<ul>
  <?php foreach ($albums as $title): ?>
    <li><?= $title ?></li>
  <?php endforeach; ?>
</ul>
```

- Tout ce qui est hors des balises PHP part tel quel vers le navigateur
- `<?= $x ?>` : raccourci pour afficher une valeur
- **Syntaxe alternative** (`if:` ... `endif;`, `foreach:` ... `endforeach;`) : pas d'accolades au milieu du HTML

<!-- Les données ne sont pas encore échappées : c'est le sujet du jour 2 (XSS). -->

---

## Des questions ?

---

## Sources

- [Manuel PHP](https://www.php.net/manual/fr/) : variables, opérateurs, tableaux, fonctions
- [Syntaxe alternative des structures de contrôle](https://www.php.net/manual/fr/control-structures.alternative-syntax.php)
- [`match`](https://www.php.net/manual/fr/control-structures.match.php)
