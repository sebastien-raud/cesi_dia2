# Démo 1 : les bases de PHP

## Objectif

Un support complémentaire pour les apprenants : toutes les bases du langage dans un seul fichier commenté, sur un exemple concret (le chanteur Renaud et sa discographie). Il n'est pas forcément utilisé en direct : on le lit et on l'exécute à son rythme, en particulier avant les TP 1 à 3.

## Lancer

```bash
php bases.php
```

Chaque section affiche son résultat sous un titre numéroté : lire le code, puis la sortie.

Pour la page HTML (`html.php`) :

```bash
php -S 0.0.0.0:8000
```

Puis ouvrir `http://localhost:8000/html.php`. `0.0.0.0` est nécessaire dans le conteneur Docker (voir `DOCKER.md`) ; sur un poste avec PHP installé, `localhost:8000` suffit.

## Contenu de `bases.php`

| Section | Notions |
| --- | --- |
| 1. Commentaires et affichage | `//`, `#`, `/* */`, `echo`, `PHP_EOL` |
| 2. Variables et types | `$`, `string`, `int`, `float`, `bool`, `var_dump`, guillemets simples et doubles, `{$variable}` |
| 3. Opérateurs | concaténation `.` et `.=`, arithmétique, `++`, `==` et `===`, `&&`, `\|\|`, `!` |
| 4. Conditions : `if` | `if`, `elseif`, `else`, ternaire, `??` |
| 5. Conditions : `switch` | cas, `break` (et son oubli), `default`, cas groupés |
| 6. Conditions : `match` | expression, comparaison stricte, `match (true)` |
| 7. Tableaux | indexé, associatif, tableau de tableaux, `count`, `isset`, `in_array`, `array_column`, `array_slice`, `implode` |
| 8. Boucles | `foreach` (avec clé), `for`, `while`, `continue`, `break`, cumul dans une variable |
| 9. Fonctions | paramètres typés, valeur par défaut, retour, `array_filter` et `array_map` avec `fn` |

## Contenu de `html.php`

PHP dans une page HTML : balise courte d'affichage, `if` et `foreach` en syntaxe alternative (`endif`, `endforeach`), `htmlspecialchars` pour échapper le texte affiché. C'est ce qu'on met en pratique au TP 3.

## Piège à éviter

* `switch` sans `break` : PHP continue dans le cas suivant.
* `==` compare en convertissant les types : préférer `===`.
* Une chaîne à guillemets simples n'interprète pas les variables.
