# Démo : Relations entre entités

## Objectif

Montrer une relation un-à-plusieurs entre deux entités (`Author` et `Book`) : la clé étrangère produite, la navigation d'un objet à l'autre, la cascade, la suppression des orphelins, et le piège du côté inverse non mis à jour. Exemple générique, sans lien avec la facturation. Le TP 2 applique la même relation à `Invoice` et `InvoiceLine`.

## Points clés à faire passer

- `@ManyToOne` est le **côté propriétaire** : c'est lui qui porte la colonne `author_id` dans la table `books` ;
- `@OneToMany(mappedBy = "author")` est le **côté inverse** : pas de colonne, `mappedBy` renvoie au champ de l'autre classe ;
- **cascade** : un seul `persist` sur l'auteur enregistre ses livres, un seul `remove` les supprime ;
- **orphanRemoval** : retirer un livre de la liste le supprime de la base ;
- Hibernate n'enregistre que le côté propriétaire : si on oublie de mettre à jour la liste en Java, la base est juste mais l'objet en mémoire ne l'est pas. D'où une méthode `addBook` qui met à jour les deux côtés ;
- la cascade convient à une composition (une ligne de facture n'existe pas sans sa facture) ; elle serait dangereuse entre objets indépendants.

## Projet

```
projet/
  pom.xml                       # mêmes dépendances que la démo 01
  src/main/resources/           # persistence.xml (Author et Book déclarés), journal réduit
  src/main/java/fr/cesi/library/
    Author.java                 # @OneToMany(mappedBy, cascade, orphanRemoval), addBook / removeBook
    Book.java                   # @ManyToOne + @JoinColumn(name = "author_id")
    App.java                    # les 5 étapes
```

```bash
cd projet
mvn -q compile exec:java
```

## Déroulé détaillé

### 1. Lire `Book.java` puis `Author.java`

Commencer par le côté propriétaire (`Book`, la clé étrangère), puis le côté inverse (`Author`) : `mappedBy`, cascade, et les deux méthodes `addBook` / `removeBook`.

### 2. Lancer et lire la création des tables

```
create table books (
    id integer,
    title varchar(200) not null,
    author_id integer not null,
    primary key (id)
)
```

La colonne `author_id` est déduite de `@JoinColumn` ; `not null` vient de `optional = false`.

Avec SQLite, Hibernate crée la colonne mais **pas la contrainte de clé étrangère** (`foreign key ... references authors`) : rien n'empêcherait en base un `author_id` qui ne correspond à aucun auteur. Avec PostgreSQL (jour 2), la contrainte apparaît.

### 3. Étape 1 : cascade à l'enregistrement

Un seul `em.persist(hugo)` dans le code, trois `insert` dans la console : l'auteur, puis ses deux livres avec son id.

```
>>> Enregistré : Author #1 : Victor Hugo, [Book #1 : Les Misérables, Book #2 : Notre-Dame de Paris]
```

### 4. Étape 2 : navigation

`em.find(Author.class, ...)` fait un premier `select` sur `authors` ; l'appel à `getBooks()` en déclenche un second sur `books ... where author_id=?`. Le chargement au moment de l'accès (lazy) sera détaillé au jour 3.

### 5. Étape 3 : le piège du côté inverse

Le livre « Les Contemplations » est créé avec `setAuthor(hugo)` seulement, sans `addBook`. Le `insert` part bien avec l'`author_id`, mais la liste de l'auteur, déjà chargée, ne le contient pas :

```
>>> Après setAuthor seul, la liste en mémoire : [Book #1 : Les Misérables, Book #2 : Notre-Dame de Paris]
>>> Pourtant en base, le livre a bien son author_id
```

Question au groupe : pourquoi ? (Hibernate n'écrit que le côté propriétaire et ne recharge pas une liste déjà en mémoire. Dans l'étape suivante, l'auteur relu dans un nouvel `EntityManager` a bien les trois livres.)

### 6. Étape 4 : orphanRemoval

`removeBook` retire le premier livre de la liste : Hibernate le supprime (`delete from books where id=?`), sans appel à `em.remove`.

```
>>> Après removeBook : [Book #2 : Notre-Dame de Paris, Book #3 : Les Contemplations]
```

### 7. Étape 5 : cascade à la suppression

Un seul `em.remove(auteur)`, trois `delete` : les deux livres d'abord, puis l'auteur.

```
>>> Auteur supprimé, livres restants : 0
```

## Piège à éviter

Ne pas commencer par `@ManyToMany` ni `@OneToOne` : les citer seulement, la relation un-à-plusieurs suffit à tout montrer. Ne pas entrer dans le lazy loading ici (seulement le constater à l'étape 2) : c'est l'objet du jour 3.
