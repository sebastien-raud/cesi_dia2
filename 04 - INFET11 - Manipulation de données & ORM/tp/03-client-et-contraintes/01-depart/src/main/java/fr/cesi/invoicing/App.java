package fr.cesi.invoicing;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.validation.ConstraintViolationException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;

public class App {

    public static void main(String[] args) {
        // Une fabrique par application : lit persistence.xml et crée les tables
        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("invoicing")) {
            CustomerRepository customers = new CustomerRepository(emf);
            InvoiceRepository invoices = new InvoiceRepository(emf);

            // Les clients d'abord : une facture ne peut référencer qu'un client déjà enregistré
            Customer dupont = new Customer("Atelier Dupont", "contact@atelier-dupont.example");
            Customer mairie = new Customer("Mairie de Saint-Rémy", "mairie@saint-remy.example");
            Customer hotel = new Customer("Hôtel des Tilleuls", "reception@hotel-des-tilleuls.example");
            customers.save(dupont);
            customers.save(mairie);
            customers.save(hotel);

            // Quatre factures, dont deux pour le même client : une seule ligne dans customers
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

            System.out.println("\n>>> Clients :");
            customers.findAll().forEach(c -> System.out.println("    " + c));

            System.out.println("\n>>> Factures :");
            invoices.findAll().forEach(i -> System.out.println("    " + i));
            System.out.println();

            // Un client invalide : nom vide, e-mail mal formé
            try {
                customers.save(new Customer("", "pas-un-email"));
                System.out.println("\n>>> Client invalide enregistré : aucune contrainte Java ne l'a arrêté\n");
            } catch (ConstraintViolationException e) {
                System.out.println("\n>>> Client refusé :");
                e.getConstraintViolations().stream()
                        .sorted(Comparator.comparing(v -> v.getPropertyPath().toString()))
                        .forEach(v -> System.out.println("    " + v.getPropertyPath() + " : " + v.getMessage()));
                System.out.println();
            }
        }
    }
}
