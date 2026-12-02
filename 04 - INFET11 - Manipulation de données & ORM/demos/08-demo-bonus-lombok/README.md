# Démo bonus : Lombok

## Objectif

Teaser, hors programme et hors horaire : montrer que, en entreprise, on n'écrit généralement pas les getters et les constructeurs vides à la main. Même application que la démo 07 (Spring Data), seules les entités changent. À jouer s'il reste du temps, ou à laisser en lecture.

## Points clés à faire passer

- Lombok génère du code **à la compilation** (getters, setters, constructeurs) : le programme exécuté est le même que celui de la démo 07 ;
- on garde le contrôle : un setter seulement là où il sert, un constructeur `protected` pour JPA ;
- ce n'est pas un standard : il faut le plugin Lombok dans l'IDE, certaines équipes l'interdisent ;
- **jamais `@Data` sur une entité** (voir « Piège à éviter »).

## Projet

```
projet/
  pom.xml                               # démo 07 + dépendance lombok (optional, version donnée par Spring Boot)
  src/main/resources/application.properties
  src/main/java/fr/cesi/library/
    Author.java                         # @Getter, @NoArgsConstructor(access = PROTECTED)
    Book.java                           # idem + @Setter sur le seul champ author, toString écrit à la main
    AuthorRepository.java, BookRepository.java, LibraryApplication.java   # identiques à la démo 07
```

```bash
cd projet
mvn -q spring-boot:run
```

## Déroulé détaillé

### 1. Comparer avec la démo 07

Ouvrir `Author.java` des démos 07 et 08 côte à côte : les `getName()`, `getBooks()`, `getId()` et le constructeur `protected Author() {}` ont disparu, remplacés par `@Getter` et `@NoArgsConstructor(access = AccessLevel.PROTECTED)`. Les annotations JPA ne changent pas.

Dans `Book.java`, `@Setter` est posé sur le seul champ `author` (utilisé par `Author.addBook`) : pas de setter inutile sur `title` ou `id`.

### 2. Lancer

```bash
mvn -q spring-boot:run
```

→ Même affichage que la démo 07 :

```
>>> 1. Méthodes fournies : count() et findById()
    7 livres
    Notre-Dame de Paris (1831, Victor Hugo)
...
    page 2 sur 3, 7 livres en tout
```

### 3. Voir le code généré (facultatif)

```bash
javap -p target/classes/fr/cesi/library/Book.class
```

→ `getId()`, `getTitle()`, `getPublishedOn()`, `getAuthor()` et `setAuthor(...)` sont dans la classe compilée, alors qu'aucune n'est dans le source.

### 4. Le piège en direct

Dans `Book.java` et `Author.java`, remplacer la méthode `toString` de `Book` par l'annotation `@ToString` (import `lombok.ToString`) et ajouter `@ToString` sur `Author`. Relancer :

```
org.hibernate.LazyInitializationException: Cannot lazily initialize collection of role 'fr.cesi.library.Author.books' with key '1' (no session)
	at ... Author.toString(Author.java:23)
	at ... Book.toString(Book.java:21)
```

Le `toString` généré parcourt **tous** les champs, donc `Book` affiche son auteur, qui affiche sa liste de livres (relation paresseuse, session déjà fermée). Remettre le `toString` écrit à la main après la démonstration.

## Piège à éviter

Ne pas poser `@Data` (ni `@ToString`, ni `@EqualsAndHashCode`) sur une entité avec relations : ces annotations parcourent tous les champs, y compris les relations paresseuses. Une `LazyInitializationException` comme ci-dessus, ou des requêtes SQL déclenchées sans qu'on s'en aperçoive ; avec une relation chargée des deux côtés, le `toString` d'`Author` appelle celui de `Book`, qui rappelle celui d'`Author` (risque de boucle). Sur une entité : `@Getter`, `@Setter` ciblé, `@NoArgsConstructor(access = PROTECTED)`, et `toString` / `equals` / `hashCode` écrits à la main si besoin.

Autre point à connaître : le plugin Lombok de l'IDE est nécessaire (sinon les getters apparaissent en erreur dans l'éditeur, alors que Maven compile correctement).
