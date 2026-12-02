package fr.cesi.invoicing;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Application console : Spring démarre, exécute run(), puis s'arrête (pas de serveur web)
@SpringBootApplication
public class InvoicingApplication implements CommandLineRunner {

    private final CustomerRepository customers;
    private final InvoiceRepository invoices;
    private final EntityManagerFactory emf;

    // Spring fournit les repositories et la fabrique au constructeur
    public InvoicingApplication(CustomerRepository customers, InvoiceRepository invoices, EntityManagerFactory emf) {
        this.customers = customers;
        this.invoices = invoices;
        this.emf = emf;
    }

    public static void main(String[] args) {
        SpringApplication.run(InvoicingApplication.class, args);
    }

    @Override
    public void run(String... args) {
        // La base est conservée d'un lancement à l'autre : on n'enregistre les données qu'une fois
        if (customers.count() == 0) {
            seed();
        }

        System.out.println("\n>>> 1. Méthodes fournies : count() et findAll()");
        System.out.println("    " + invoices.count() + " factures");
        invoices.findAll().forEach(i -> System.out.println("    " + i));

        System.out.println("\n>>> 2. Méthode dérivée : factures de Atelier Dupont");
        invoices.findByCustomerNameOrderByNumber("Atelier Dupont").forEach(i -> System.out.println("    " + i));

        System.out.println("\n>>> 3. @Query : chiffre d'affaires par client");
        invoices.revenueByCustomer().forEach(row -> System.out.println("    " + row[0] + " : " + row[1]));

        System.out.println("\n>>> 4. Pagination : page 2, trois factures par page, triées par numéro");
        Page<Invoice> page = invoices.findAll(PageRequest.of(1, 3, Sort.by("number")));
        page.forEach(i -> System.out.println("    " + i));
        System.out.println("    page " + (page.getNumber() + 1) + " sur " + page.getTotalPages()
                + ", " + page.getTotalElements() + " factures en tout");

        // Le compteur d'Hibernate donne le nombre de requêtes SQL envoyées entre deux repères
        Statistics statistics = emf.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
        System.out.println("\n>>> 5. Factures avec leurs lignes (JOIN FETCH)");
        for (Invoice invoice : invoices.findAllWithLines()) {
            System.out.println("    " + invoice + " : " + invoice.getLines().size() + " ligne(s), total " + invoice.getTotal());
        }
        System.out.println("    Requêtes SQL envoyées : " + statistics.getPrepareStatementCount() + "\n");
    }

    // Les mêmes données qu'au TP5 : trois clients, huit factures ; la cascade enregistre les lignes avec la facture
    private void seed() {
        Customer dupont = customers.save(new Customer("Atelier Dupont", "contact@atelier-dupont.example"));
        Customer mairie = customers.save(new Customer("Mairie de Saint-Rémy", "mairie@saint-remy.example"));
        Customer hotel = customers.save(new Customer("Hôtel des Tilleuls", "reception@hotel-des-tilleuls.example"));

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

        invoices.saveAll(List.of(first, second, third, fourth, fifth, sixth, seventh, eighth));
    }
}
