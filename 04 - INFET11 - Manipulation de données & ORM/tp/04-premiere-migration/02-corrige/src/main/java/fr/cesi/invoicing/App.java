package fr.cesi.invoicing;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.flywaydb.core.Flyway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class App {

    public static void main(String[] args) {
        // Étape 2 : Flyway joue les scripts de db/migration qui ne l'ont pas encore été, avant tout accès par Hibernate
        Flyway.configure().dataSource("jdbc:sqlite:invoicing.db", null, null).load().migrate();

        // Une fabrique par application : lit persistence.xml (Hibernate valide le schéma, il ne le crée plus)
        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("invoicing")) {
            CustomerRepository customers = new CustomerRepository(emf);
            InvoiceRepository invoices = new InvoiceRepository(emf);

            // La base est conservée d'un lancement à l'autre : on n'enregistre les données qu'une fois
            if (customers.findAll().isEmpty()) {
                seed(customers, invoices);
            }

            System.out.println("\n>>> Factures :");
            invoices.findAll().forEach(i -> System.out.println("    " + i));

            System.out.println("\n>>> Historique des migrations :");
            printMigrationHistory(emf);
            System.out.println();
        }
    }

    // Les données du TP3 : trois clients, quatre factures
    private static void seed(CustomerRepository customers, InvoiceRepository invoices) {
        Customer dupont = new Customer("Atelier Dupont", "contact@atelier-dupont.example");
        Customer mairie = new Customer("Mairie de Saint-Rémy", "mairie@saint-remy.example");
        Customer hotel = new Customer("Hôtel des Tilleuls", "reception@hotel-des-tilleuls.example");
        customers.save(dupont);
        customers.save(mairie);
        customers.save(hotel);

        Invoice first = new Invoice("F-2026-001", LocalDate.of(2026, 3, 2), dupont);
        first.addLine(new InvoiceLine("Table en chêne 180 cm", 1, new BigDecimal("890.00")));
        first.addLine(new InvoiceLine("Chaise empilable", 6, new BigDecimal("65.00")));

        Invoice second = new Invoice("F-2026-002", LocalDate.of(2026, 3, 9), mairie);
        second.addLine(new InvoiceLine("Banc de square", 4, new BigDecimal("420.00")));
        second.addLine(new InvoiceLine("Livraison", 1, new BigDecimal("80.00")));

        Invoice third = new Invoice("F-2026-003", LocalDate.of(2026, 3, 16), hotel);
        third.addLine(new InvoiceLine("Lit 160 cm", 10, new BigDecimal("540.00")));

        Invoice fourth = new Invoice("F-2026-004", LocalDate.of(2026, 3, 23), dupont);
        fourth.addLine(new InvoiceLine("Étagère murale", 3, new BigDecimal("120.00")));
        fourth.addLine(new InvoiceLine("Livraison", 1, new BigDecimal("80.00")));

        invoices.save(first);
        invoices.save(second);
        invoices.save(third);
        invoices.save(fourth);
    }

    // Lit la table que Flyway tient à jour : une requête SQL native, car flyway_schema_history n'est pas une entité
    private static void printMigrationHistory(EntityManagerFactory emf) {
        try (EntityManager em = emf.createEntityManager()) {
            List<Object[]> rows = em
                    .createNativeQuery("SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank", Object[].class)
                    .getResultList();
            rows.forEach(row -> System.out.println("    V" + row[0] + " " + row[1] + " (succès : " + row[2] + ")"));
        } catch (RuntimeException e) {
            System.out.println("    (aucun historique : Flyway n'a pas été lancé)");
        }
    }
}
