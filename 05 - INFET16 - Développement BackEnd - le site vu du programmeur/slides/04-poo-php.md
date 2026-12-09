---
title: La programmation objet en PHP
---

# La programmation objet en PHP

Les notions sont connues, voici la syntaxe

---

## Une classe

```php
class Album
{
    public string $title;
    public int $year;

    public function describe(): string
    {
        return $this->title . ' (' . $this->year . ')';
    }
}

$album = new Album();
$album->title = 'Mistral gagnant';
echo $album->describe();
```

- `new` crée un objet, `->` accède à une propriété ou une méthode
- `$this` : l'objet courant (jamais oublié, contrairement à Java)

---

## Le constructeur

```php
class Album
{
    public function __construct(
        public string $title,
        public int $year,
    ) {
    }
}

$album = new Album('Mistral gagnant', 1985);
```

- `__construct` est appelé par `new`
- **Promotion de propriétés** : déclarer `public` ou `private` dans les paramètres crée les propriétés et les remplit

---

## Visibilité

| Mot-clé | Accessible depuis |
| --- | --- |
| `public` | Partout |
| `protected` | La classe et ses classes filles |
| `private` | La classe seule |

```php
class Album
{
    private int $year;

    public function getYear(): int
    {
        return $this->year;
    }
}
```

---

## Héritage

```php
class Product
{
    public function __construct(protected float $price) {}

    public function getPrice(): float { return $this->price; }
}

class SaleProduct extends Product
{
    public function getPrice(): float { return parent::getPrice() * 0.9; }
}
```

- `extends` : hérite ; `parent::` appelle la méthode du parent
- Une seule classe parente, comme en Java

---

## Membres statiques

```php
class Product
{
    private static int $count = 0;

    public static function create(string $name): Product
    {
        self::$count++;
        return new Product($name);
    }
}

$product = Product::create('Table');
```

- Appartiennent à la **classe**, pas à un objet
- Appel avec `::` : `Product::create()` de l'extérieur, `self::` depuis la classe

---

## Le typage

```php
function price(int $quantity, ?string $coupon = null): float
{
    return $coupon === null ? $quantity * 10 : $quantity * 8;
}
```

- Types de paramètres et de retour : `int`, `string`, `float`, `bool`, `array`, une classe
- `?string` : une chaîne **ou** `null`
- `void` : ne renvoie rien

<!-- Le typage est facultatif en PHP mais très recommandé : il attrape des erreurs tôt et documente le code. -->

---

## Objet ou tableau associatif

| Tableau associatif | Objet |
| --- | --- |
| `$album['title']` | `$album->title` |
| Aucune règle sur les clés | Propriétés déclarées et typées |
| Pas de comportement | Méthodes attachées (`describe()`) |
| Une faute de frappe passe | Une propriété inconnue est signalée |

- Un objet regroupe **données et traitements** : le calcul d'un prix soldé a sa place dans la classe

---

## Des questions ?

---

## Sources

- [Classes et objets](https://www.php.net/manual/fr/language.oop5.php)
- [Promotion de propriétés dans le constructeur](https://www.php.net/manual/fr/language.oop5.decon.php#language.oop5.decon.constructor.promotion)
- [Visibilité](https://www.php.net/manual/fr/language.oop5.visibility.php)
- [Membres statiques](https://www.php.net/manual/fr/language.oop5.static.php)
