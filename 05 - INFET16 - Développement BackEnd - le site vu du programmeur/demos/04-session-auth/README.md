# Démo 4 : cookie, session et authentification

## Objectif

Montrer comment un site reconnaît un visiteur d'une requête à l'autre (cookie, session), puis comment s'en sert pour une connexion avec mot de passe haché.

## Points clés

* HTTP n'a pas de mémoire : chaque requête est indépendante ;
* un cookie est stocké dans le navigateur et renvoyé à chaque requête (modifiable par l'utilisateur) ;
* une session stocke les données côté serveur ; le navigateur ne garde que l'identifiant (cookie `PHPSESSID`) ;
* `password_hash` produit un hash avec sel ; `password_verify` compare ; jamais de mot de passe en clair ;
* protéger une page : tester `$_SESSION['user']`, rediriger puis `exit` ;
* `session_regenerate_id(true)` à la connexion.

## Déroulé

```bash
php hash.php              # hash, sel aléatoire, password_verify
php -S 0.0.0.0:8000
```

1. `hash.php` : lancer deux fois, les hashs diffèrent ; `password_verify` répond quand même `true`.
2. `http://localhost:8000/cookie.php` : recharger plusieurs fois, observer le compteur ; ouvrir les outils de développement (onglet Application ou Stockage, Cookies) et modifier la valeur.
3. `http://localhost:8000/private.php` sans connexion : redirection vers la connexion.
4. Se connecter (`renaud` / `mistral`), puis regarder le cookie `PHPSESSID` : une simple chaîne, pas le nom d'utilisateur.
5. Se déconnecter, retourner sur `private.php` : redirection de nouveau.
6. Supprimer à la main le cookie `PHPSESSID` : on est déconnecté.

## Piège à éviter

* `session_start()` oublié ou précédé d'une sortie (même une ligne vide avant `<?php`) : les en-têtes sont déjà partis.
* `header('Location: ...')` sans `exit` : le code après la redirection s'exécute quand même.
* Le message d'erreur de connexion ne doit pas dire si c'est le nom ou le mot de passe qui est faux.
