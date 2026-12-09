# Démo 3 : une attaque XSS et sa correction

## Objectif

Montrer qu'une saisie affichée sans échappement permet d'exécuter du JavaScript chez les autres visiteurs, puis corriger avec `htmlspecialchars`.

## Points clés

* XSS (Cross-Site Scripting) : le navigateur exécute du code injecté par un visiteur dans une page vue par d'autres ;
* correction : `htmlspecialchars($valeur, ENT_QUOTES, 'UTF-8')` à l'affichage ;
* règle : échapper à l'affichage, pas à l'enregistrement (la donnée reste intacte, on l'échappe selon l'endroit où on l'affiche) ;
* le `required` ou le `type` HTML ne protège de rien : n'importe qui peut envoyer ce qu'il veut avec `curl`.

## Déroulé

```bash
php -S 0.0.0.0:8000
```

1. Ouvrir `http://localhost:8000/guestbook.php` (version vulnérable) et envoyer un message normal.
2. Envoyer comme message : `<script>alert('XSS')</script>`. Une boîte d'alerte s'ouvre à chaque affichage de la page : pour tous les visiteurs, y compris ceux qui n'ont rien saisi.
3. Regarder le code source de la page : le `<script>` y est tel quel.
4. Passer en « Version corrigée » : le message s'affiche comme du texte, aucun script ne s'exécute. Le code source contient `&lt;script&gt;`.
5. Montrer qu'un script voleur de session suffirait (`document.cookie`), sans l'écrire : c'est la raison de la gravité.
6. Pour repartir de zéro : supprimer `messages.json`.

## Piège à éviter

* Échapper à l'enregistrement : on perd la donnée d'origine, et on échappe parfois deux fois.
* Oublier un seul endroit d'affichage : il faut échapper partout où une saisie est écrite dans du HTML. Laravel (`{{ }}`) et les moteurs de gabarit le font par défaut, ce qui est un de leurs apports.
