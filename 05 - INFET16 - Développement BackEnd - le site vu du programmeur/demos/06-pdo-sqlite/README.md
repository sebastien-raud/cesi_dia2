# Démo 6 : PDO, SQLite et injection SQL

## Objectif

Se connecter à SQLite avec PDO, utiliser des requêtes préparées, et voir ce qu'une injection SQL provoque quand on colle la saisie dans la requête.

## Points clés

* SQLite : une base = un fichier, pas de serveur ; PDO est l'interface commune à plusieurs bases (changer de pilote change peu de code) ;
* `PDO::ERRMODE_EXCEPTION` : les erreurs SQL lèvent une exception ;
* `prepare` puis `execute([...])` : la valeur est envoyée séparément du SQL, donc jamais interprétée comme du SQL ;
* `fetch` (une ligne), `fetchAll` (toutes), `fetchColumn` (une valeur) ;
* l'injection SQL est déjà connue d'INFET11 : démo courte, pour la voir en PHP.

## Déroulé

```bash
php setup.php                       # crée data/app.db (5 albums dont un non publié)
php search.php "Mistral"            # les deux versions donnent la même chose
php search.php "' OR 1=1 --"        # la version concaténée affiche TOUT, y compris le non publié
php search.php "x' UNION SELECT name, 0 FROM sqlite_master --"   # fuite de la structure de la base
```

1. Lire `setup.php` : connexion, `exec`, `prepare`, `execute`.
2. Rechercher `Mistral` : même résultat dans les deux versions.
3. Rechercher `' OR 1=1 --` : la requête concaténée devient `... title LIKE '%' OR 1=1 --%'` ; la condition `published = 1` est contournée, l'album non publié apparaît. La version préparée ne trouve rien : la saisie est cherchée comme un texte.
4. Rechercher la seconde saisie : la version concaténée révèle les noms de tables.
5. Un point supplémentaire : le fichier `data/app.db` est un fichier ordinaire. Avec `php -S 0.0.0.0:8000`, `http://localhost:8000/data/app.db` le télécharge. C'est le risque repris au jour 3 (dossier hors de `public/`).

## Piège à éviter

* Coller une saisie, même « nettoyée », dans le texte SQL : toujours un paramètre (`?` ou `:nom`).
* Les paramètres ne remplacent que des valeurs, pas un nom de table ou de colonne.
* Oublier `ERRMODE_EXCEPTION` : les erreurs passent inaperçues.
