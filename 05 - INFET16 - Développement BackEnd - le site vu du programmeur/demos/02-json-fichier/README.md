# Démo 2 : lire et écrire du JSON

## Objectif

Lire un fichier JSON en tableau PHP, le modifier, puis le réécrire. La lecture est reprise au TP 5 ; l'écriture est montrée seulement ici (elle sert au TP 6).

## Points clés

* `file_get_contents` renvoie le texte du fichier ; `json_decode($json, true)` en fait un tableau associatif ;
* `json_encode($tableau, JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE)` fait le chemin inverse, lisible et sans `é` ;
* `file_put_contents($fichier, $texte, LOCK_EX)` écrit (et remplace) le fichier ;
* un JSON invalide donne `null` sans erreur : vérifier avec `json_last_error_msg()`.

## Déroulé

```bash
php read.php    # lire, afficher, provoquer une erreur de JSON
php write.php   # ajouter un album et écrire copie.json
```

1. Lancer `read.php`, lire le texte puis le tableau.
2. Lancer `write.php`, ouvrir `copie.json` : l'album ajouté est à la fin.
3. Relancer `write.php` : le résultat est le même (le fichier source n'a pas changé), sinon il grossirait à chaque fois.

## Piège à éviter

Le fichier est réécrit en entier à chaque enregistrement : si deux visiteurs ajoutent un élément en même temps, le dernier écrase l'autre. `LOCK_EX` atténue le problème sans le résoudre : c'est une des raisons du passage à SQLite au jour 2.
