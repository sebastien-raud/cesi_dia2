package fr.cesi.library;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;

public class App {

    private static final String URL = "jdbc:sqlite:library.db";

    public static void main(String[] args) {
        // 1. Flyway joue les scripts de db/migration qui ne l'ont pas encore été, dans l'ordre des versions
        Flyway flyway = Flyway.configure().dataSource(URL, null, null).load();
        flyway.migrate();

        // 2. Ce que Flyway a enregistré dans la table flyway_schema_history
        System.out.println("\n>>> Historique des migrations :");
        for (MigrationInfo info : flyway.info().all()) {
            System.out.println("    V" + info.getVersion() + " " + info.getDescription() + " : " + info.getState());
        }

        // 3. Hibernate démarre en validate : il refuse de démarrer si une entité ne correspond pas au schéma
        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("library");
             EntityManager em = emf.createEntityManager()) {
            System.out.println("\n>>> Livres en base :");
            em.createQuery("SELECT b FROM Book b ORDER BY b.id", Book.class)
                    .getResultList()
                    .forEach(b -> System.out.println("    " + b));
            System.out.println();
        }
    }
}
