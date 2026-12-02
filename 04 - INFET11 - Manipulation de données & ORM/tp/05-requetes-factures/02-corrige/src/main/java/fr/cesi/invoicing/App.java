package fr.cesi.invoicing;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.flywaydb.core.Flyway;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class App {

    public static void main(String[] args) {
        // Flyway joue les scripts de db/migration qui ne l'ont pas encore été, avant tout accès par Hibernate
        Flyway.configure().dataSource("jdbc:sqlite:invoicing.db", null, null).load().migrate();

        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("invoicing")) {
            CustomerRepository customers = new CustomerRepository(emf);
            InvoiceRepository invoices = new InvoiceRepository(emf);

            // La base est conservée d'un lancement à l'autre : on n'enregistre les données qu'une fois
            if (customers.findAll().isEmpty()) {
                seed(customers, invoices);
            }

            System.out.println("\n>>> 1. Factures de Atelier Dupont :");
            invoices.findByCustomerName("Atelier Dupont").forEach(i -> System.out.println("    " + i));

            System.out.println("\n>>> 2. Chiffre d'affaires par client :");
            invoices.revenueByCustomer().forEach(row -> System.out.println("    " + row[0] + " : " + row[1]));

            System.out.println("\n>>> 3. Factures, trois par page :");
            for (int page = 1; page <= 3; page++) {
                System.out.println("    page " + page + " :");
                invoices.findPage(page, 3).forEach(i -> System.out.println("      " + i));
            }

            // Le compteur d'Hibernate donne le nombre de requêtes SQL envoyées entre deux repères
            Statistics statistics = emf.unwrap(SessionFactory.class).getStatistics();
            statistics.clear();
            System.out.println("\n>>> 4. Factures avec leurs lignes :");
            for (Invoice invoice : invoices.findAllWithLines()) {
                System.out.println("    " + invoice + " : " + invoice.getLines().size() + " ligne(s), total " + invoice.getTotal());
            }
            System.out.println("    Requêtes SQL envoyées : " + statistics.getPrepareStatementCount() + "\n");
        }
    }

    // Les données du TP3 (quatre factures), complétées de quatre autres pour la pagination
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

        Invoice fifth = new Invoice("F-2026-005", LocalDate.of(2026, 3, 30), mairie);
        fifth.addLine(new InvoiceLine("Poubelle de rue", 8, new BigDecimal("210.00")));

        Invoice sixth = new Invoice("F-2026-006", LocalDate.of(2026, 4, 6), hotel);
        sixth.addLine(new InvoiceLine("Table de chevet", 10, new BigDecimal("95.00")));
        sixth.addLine(new InvoiceLine("Livraison", 1, new BigDecimal("80.00")));

        Invoice seventh = new Invoice("F-2026-007", LocalDate.of(2026, 4, 13), dupont);
        seventh.addLine(new InvoiceLine("Bureau 140 cm", 2, new BigDecimal("450.00")));

        Invoice eighth = new Invoice("F-2026-008", LocalDate.of(2026, 4, 20), mairie);
        eighth.addLine(new InvoiceLine("Banc de square", 2, new BigDecimal("420.00")));

        for (Invoice invoice : List.of(first, second, third, fourth, fifth, sixth, seventh, eighth)) {
            invoices.save(invoice);
        }
    }
}
