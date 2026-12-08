---
title: Include, require et JSON
---

# Include, require et JSON

Découper son code, lire et écrire des fichiers

---

## Pourquoi découper

- Un menu recopié dans dix pages : il faut le corriger dix fois
- Des fonctions utiles à plusieurs pages
- On range le code partagé dans **un fichier**, que chaque page charge

---

## include et require

```php
include 'menu.php';
require 'functions.php';
```

| Instruction | Fichier absent |
| --- | --- |
| `include` | Avertissement, le script **continue** |
| `require` | Erreur fatale, le script **s'arrête** |

- Pour du code dont la page ne peut pas se passer (fonctions, classes) : `require`
- Pour un morceau de page facultatif : `include`

---

## Charger une seule fois

```php
require_once 'functions.php';
include_once 'menu.php';
```

- Si le fichier a déjà été chargé, il ne l'est pas une seconde fois
- Évite l'erreur « fonction déjà déclarée »

---

## Relatif à quoi ?

```php
require 'inc/functions.php';             // relatif au dossier de lancement
require __DIR__ . '/inc/functions.php';  // relatif au fichier courant
```

- Un chemin relatif dépend d'où le script est **lancé**, pas d'où il est écrit
- `__DIR__` : le dossier du fichier courant, valable partout

---

## Un exemple de découpage

```text
index.php         la page
menu.php          un morceau de page, inclus par toutes les pages
inc/functions.php des fonctions, requises par toutes les pages
```

```php
<?php require __DIR__ . '/inc/functions.php'; ?>
<?php include __DIR__ . '/menu.php'; ?>
```

---

## JSON : un format de données

```json
[
    {"title": "Amoureux de Paname", "year": 1975},
    {"title": "Marche à l'ombre", "year": 1980}
]
```

- Texte, lisible, compris par tous les langages
- Même forme que les tableaux PHP : objets `{...}` et listes `[...]`
- Valeurs : texte, nombre, booléen, `null`, liste, objet

---

## Lire un fichier JSON

```php
$json = file_get_contents(__DIR__ . '/albums.json');
$albums = json_decode($json, true);

foreach ($albums as $album) {
    echo $album['title'];
}
```

- `file_get_contents` : le texte du fichier
- `json_decode($json, true)` : un **tableau associatif** (sans `true` : des objets)
- JSON invalide : `null`, sans erreur. Vérifier avec `json_last_error_msg()`

---

## Écrire un fichier JSON

```php
$albums[] = ['title' => 'Mistral gagnant', 'year' => 1985];

$json = json_encode($albums, JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE);
file_put_contents(__DIR__ . '/albums.json', $json, LOCK_EX);
```

- `json_encode` : tableau vers texte JSON (`JSON_PRETTY_PRINT` pour la lisibilité)
- `file_put_contents` : **remplace** le fichier entier
- `LOCK_EX` : verrou pendant l'écriture

---

## Les limites d'un fichier

- Deux visiteurs qui ajoutent en même temps : le dernier **écrase** l'autre
- Tout le fichier est lu et réécrit à chaque modification
- Pas de recherche, pas de relations
- Utile pour un petit volume ou de la configuration ; pour le reste, une **base de données**

---

## Des questions ?

---

## Sources

- [`include` et `require`](https://www.php.net/manual/fr/function.require.php)
- [`file_get_contents`](https://www.php.net/manual/fr/function.file-get-contents.php), [`file_put_contents`](https://www.php.net/manual/fr/function.file-put-contents.php)
- [`json_decode`](https://www.php.net/manual/fr/function.json-decode.php), [`json_encode`](https://www.php.net/manual/fr/function.json-encode.php)
- [JSON](https://www.json.org/json-fr.html)
