package fr.cesi.library;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.hibernate.LazyInitializationException;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

public class App {

    private static EntityManagerFactory emf;

    // Usage : App [chargement|requetes] ; sans argument, les deux parties
    public static void main(String[] args) {
        String part = args.length > 0 ? args[0] : "tout";
        emf = Persistence.createEntityManagerFactory("library");
        try {
            seed();
            if (!part.equals("requetes")) {
                loading();
            }
            if (!part.equals("chargement")) {
                queries();
            }
        } finally {
            emf.close();
        }
    }

    // Partie chargement : lazy, LazyInitializationException, N+1, JOIN FETCH
    private static void loading() {
        step("1. N+1 : les auteurs, puis les livres de chacun", em -> {
            List<Author> authors = em.createQuery("SELECT a FROM Author a ORDER BY a.name", Author.class)
                    .getResultList();
            for (Author a : authors) {
                // Chaque premier accès à getBooks() déclenche une requête
                System.out.println("    " + a.getName() + " : " + a.getBooks().size() + " livre(s)");
            }
        });

        step("2. Accès à une relation lazy après fermeture de l'EntityManager", em -> {
            Author hugo = em.find(Author.class, 1);
            em.close();
            try {
                hugo.getBooks().size();
            } catch (LazyInitializationException e) {
                System.out.println("    " + e.getClass().getSimpleName() + " : " + e.getMessage());
            }
        });

        step("3. JOIN FETCH : auteurs et livres en une seule requête", em -> {
            List<Author> authors = em.createQuery(
                            "SELECT DISTINCT a FROM Author a JOIN FETCH a.books ORDER BY a.name", Author.class)
                    .getResultList();
            for (Author a : authors) {
                System.out.println("    " + a.getName() + " : " + a.getBooks().size() + " livre(s)");
            }
        });
    }

    // Partie requêtes : paramètre, agrégat, pagination, requête native
    private static void queries() {
        step("4. Recherche par auteur, avec un paramètre nommé", em ->
                em.createQuery("SELECT b FROM Book b WHERE b.author.name = :name ORDER BY b.publishedOn", Book.class)
                        .setParameter("name", "Victor Hugo")
                        .getResultList()
                        .forEach(b -> System.out.println("    " + b)));

        step("5. Nombre de livres par auteur (le résultat n'est plus une entité)", em ->
                em.createQuery(
                                "SELECT b.author.name, COUNT(b) FROM Book b GROUP BY b.author.name ORDER BY b.author.name",
                                Object[].class)
                        .getResultList()
                        .forEach(row -> System.out.println("    " + row[0] + " : " + row[1])));

        step("6. Pagination : page 2, trois livres par page", em ->
                em.createQuery("SELECT b FROM Book b ORDER BY b.title", Book.class)
                        .setFirstResult(3)
                        .setMaxResults(3)
                        .getResultList()
                        .forEach(b -> System.out.println("    " + b)));

        // sqlite_master n'existe que dans SQLite : cette requête ne passerait pas sur PostgreSQL
        //step("7. Requête native : les tables de la base, lues dans le catalogue de SQLite", em ->
        //        em.createNativeQuery("SELECT name FROM sqlite_master WHERE type = 'table' ORDER BY name", String.class)
        //                .getResultList()
        //                .forEach(name -> System.out.println("    " + name)));
    }

    // Une étape : un EntityManager neuf, puis le nombre de requêtes SQL qu'elle a envoyées
    private static void step(String title, Consumer<EntityManager> action) {
        Statistics stats = emf.unwrap(SessionFactory.class).getStatistics();
        stats.clear();
        System.out.println("\n>>> " + title);
        EntityManager em = emf.createEntityManager();
        try {
            action.accept(em);
        } finally {
            if (em.isOpen()) {
                em.close();
            }
        }
        System.out.println("    → " + stats.getPrepareStatementCount() + " requête(s) SQL");
    }

    // Jeu de données : trois auteurs, huit livres
    private static void seed() {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        Author hugo = new Author("Victor Hugo");
        hugo.addBook(new Book("Notre-Dame de Paris", LocalDate.of(1831, 3, 16)));
        hugo.addBook(new Book("Les Contemplations", LocalDate.of(1856, 4, 23)));
        hugo.addBook(new Book("Les Misérables", LocalDate.of(1862, 4, 3)));
        Author sand = new Author("George Sand");
        sand.addBook(new Book("Indiana", LocalDate.of(1832, 5, 1)));
        sand.addBook(new Book("La Mare au diable", LocalDate.of(1846, 1, 1)));
        Author zola = new Author("Émile Zola");
        zola.addBook(new Book("L'Assommoir", LocalDate.of(1877, 1, 1)));
        zola.addBook(new Book("Nana", LocalDate.of(1880, 3, 15)));
        zola.addBook(new Book("Germinal", LocalDate.of(1885, 3, 2)));
        em.persist(hugo);
        em.persist(sand);
        em.persist(zola);
        em.getTransaction().commit();
        em.close();
    }
}
