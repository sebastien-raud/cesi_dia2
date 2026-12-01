package fr.cesi.stock;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.flywaydb.core.Flyway;

public class App {

    public static void main(String[] args) {
        // Flyway joue les scripts de db/migration/sqlite avant tout accès par Hibernate
        Flyway.configure().dataSource("jdbc:sqlite:stock.db", null, null)
                .locations("classpath:db/migration/sqlite").load().migrate();

        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("sqlite")) {
            System.out.println("\n>>> Connexion à la base : OK");
            // TODO : enregistrer quelques catégories, fournisseurs, produits et mouvements (une seule fois), puis les relire
            // TODO : écrire les requêtes demandées (stock d'un produit, produits d'une catégorie)
        }
    }
}
