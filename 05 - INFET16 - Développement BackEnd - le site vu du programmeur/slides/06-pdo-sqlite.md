---
title: PDO et SQLite
---

# PDO et SQLite

Parler à une base de données depuis PHP

---

## SQLite

- Une base de données dans **un fichier** : pas de serveur à installer
- Idéale pour apprendre et pour de petites applications
- Le SQL est le même que pour les autres bases de données
- Laravel l'utilise par défaut en développement

---

## PDO

- **PHP Data Objects** : une interface commune à plusieurs bases (SQLite, MySQL, PostgreSQL...)
- Changer de base change surtout la chaîne de connexion, peu le code
- Le pilote doit être activé : extension `pdo_sqlite`

---

## Se connecter

```php
$pdo = new PDO('sqlite:' . __DIR__ . '/data/app.db');
$pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
$pdo->setAttribute(PDO::ATTR_DEFAULT_FETCH_MODE, PDO::FETCH_ASSOC);
```

- `ERRMODE_EXCEPTION` : une erreur SQL lève une exception (sinon, échec silencieux)
- `FETCH_ASSOC` : les lignes arrivent en tableaux associatifs

---

## Lire des données

```php
$rows = $pdo->query('SELECT title, year FROM albums ORDER BY year')->fetchAll();

foreach ($rows as $row) {
    echo $row['year'] . ' : ' . $row['title'];
}
```

| Méthode | Résultat |
| --- | --- |
| `fetchAll()` | Toutes les lignes |
| `fetch()` | La ligne suivante, ou `false` |
| `fetchColumn()` | Une seule valeur |

---

## L'injection SQL

```php
$sql = "SELECT * FROM users WHERE name = '$name'";
```

Avec la saisie `' OR '1'='1`, la requête devient :

```sql
SELECT * FROM users WHERE name = '' OR '1'='1'
```

- La saisie **modifie la requête** : connexion contournée, données lues ou détruites
- L'une des failles les plus fréquentes et les plus graves
---

## Les requêtes préparées

```php
$statement = $pdo->prepare('SELECT * FROM users WHERE name = ?');
$statement->execute([$name]);
$user = $statement->fetch();
```

- La requête et les **valeurs** voyagent séparément
- Une valeur n'est **jamais** interprétée comme du SQL
- Paramètres nommés possibles : `WHERE name = :name` et `execute(['name' => $name])`
- Un paramètre remplace une **valeur**, pas un nom de table ou de colonne

---

## Écrire des données

```php
$statement = $pdo->prepare('INSERT INTO albums (title, year) VALUES (?, ?)');
$statement->execute(['Mistral gagnant', 1985]);

$id = $pdo->lastInsertId();
```

- `UPDATE` et `DELETE` s'écrivent de la même façon
- `lastInsertId()` : l'identifiant généré

---

## Ranger l'accès aux données dans une classe

```php
class User
{
    private static PDO $pdo;

    public static function setConnection(PDO $pdo): void
    {
        self::$pdo = $pdo;
    }

    public static function findByName(string $name): ?array
    {
        $statement = self::$pdo->prepare('SELECT * FROM users WHERE name = ?');
        $statement->execute([$name]);
        return $statement->fetch() ?: null;
    }
}
```

- La connexion est **injectée** (créée à un seul endroit, donnée à la classe), pas créée par la classe
- Le reste du code ne contient plus de SQL

---

## Un fichier SQLite est un fichier

- Placé dans un dossier accessible par le web, il est **téléchargeable** par son URL
- La parade : le ranger **hors** du dossier public (jour 3)
- Et ne jamais le commiter avec des données réelles

---

## Des questions ?

---

## Sources

- [PDO](https://www.php.net/manual/fr/book.pdo.php)
- [Requêtes préparées](https://www.php.net/manual/fr/pdo.prepared-statements.php)
- [Pilote SQLite](https://www.php.net/manual/fr/ref.pdo-sqlite.php)
- [SQL injection (OWASP)](https://owasp.org/www-community/attacks/SQL_Injection)
