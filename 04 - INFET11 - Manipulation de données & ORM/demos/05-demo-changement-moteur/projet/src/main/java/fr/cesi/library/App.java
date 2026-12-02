package fr.cesi.library;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.flywaydb.core.Flyway;

import java.time.LocalDate;
import java.util.Map;

public class App {

    // Usage : App [sqlite|postgresql] [dossier des scripts]   ou   App generate
    public static void main(String[] args) {
        String engine = args.length > 0 ? args[0] : "sqlite";
        if (engine.equals("generate")) {
            generatePostgresqlScript();
            return;
        }
        String scripts = args.length > 1 ? args[1] : engine;

        // 1. Migrations : un dossier de scripts par moteur, car le SQL écrit à la main n'est pas portable
        Flyway.configure()
                .dataSource(url(engine), user(engine), user(engine))
                .locations("classpath:db/migration/" + scripts)
                .load()
                .migrate();

        // 2. Code Java identique quel que soit le moteur : seul le nom de l'unité de persistance change
        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory(engine);
             EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Author hugo = new Author("Victor Hugo");
            hugo.addBook(new Book("Les Misérables", LocalDate.of(1862, 4, 3)));
            hugo.addBook(new Book("Notre-Dame de Paris", LocalDate.of(1831, 3, 16)));
            em.persist(hugo);
            em.getTransaction().commit();

            System.out.println("\n>>> Livres en base (" + engine + ") :");
            em.createQuery("SELECT b FROM Book b ORDER BY b.publishedOn", Book.class)
                    .getResultList()
                    .forEach(b -> System.out.println("    " + b));
            System.out.println();
        }
    }

    // Hibernate écrit dans un fichier le DDL des entités pour PostgreSQL, sans toucher à la base
    private static void generatePostgresqlScript() {
        Persistence.generateSchema("postgresql", Map.of(
                "jakarta.persistence.schema-generation.database.action", "none",
                "jakarta.persistence.schema-generation.scripts.action", "create",
                "jakarta.persistence.schema-generation.scripts.create-target", "target/postgresql-create.sql",
                "hibernate.format_sql", "true"));
        System.out.println("\n>>> Script écrit dans target/postgresql-create.sql\n");
    }

    private static String url(String engine) {
        return engine.equals("postgresql") ? "jdbc:postgresql://postgres:5432/library" : "jdbc:sqlite:library.db";
    }

    // Même valeur pour l'utilisateur et le mot de passe (demo / demo) ; aucun pour SQLite
    private static String user(String engine) {
        return engine.equals("postgresql") ? "demo" : null;
    }
}
