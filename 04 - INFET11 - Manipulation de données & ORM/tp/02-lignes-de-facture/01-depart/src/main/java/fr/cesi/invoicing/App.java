package fr.cesi.invoicing;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.math.BigDecimal;
import java.time.LocalDate;

public class App {

    public static void main(String[] args) {
        // Une fabrique par application : lit persistence.xml et crée les tables
        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("invoicing")) {
            InvoiceRepository repository = new InvoiceRepository(emf);

            // Trois factures avec leurs lignes
            Invoice dupont = new Invoice("F-2026-001", LocalDate.of(2026, 3, 2), "Atelier Dupont");
            dupont.addLine(new InvoiceLine("Table en chêne 180 cm", 1, new BigDecimal("890.00")));
            dupont.addLine(new InvoiceLine("Chaise empilable", 6, new BigDecimal("65.00")));

            Invoice mairie = new Invoice("F-2026-002", LocalDate.of(2026, 3, 9), "Mairie de Saint-Rémy");
            mairie.addLine(new InvoiceLine("Banc de square", 4, new BigDecimal("420.00")));
            mairie.addLine(new InvoiceLine("Livraison", 1, new BigDecimal("80.00")));

            Invoice hotel = new Invoice("F-2026-003", LocalDate.of(2026, 3, 16), "Hôtel des Tilleuls");
            hotel.addLine(new InvoiceLine("Lit 160 cm", 10, new BigDecimal("540.00")));

            // Étape 3 : enregistrer chaque facture avec ses lignes (le repository est à compléter)
            repository.save(dupont);
            repository.save(mairie);
            repository.save(hotel);
            System.out.println("\n>>> Enregistré : " + dupont + " (id " + dupont.getId() + ")\n");

            // Relire une facture avec ses lignes
            System.out.println("\n>>> Relu :");
            repository.findById(dupont.getId()).ifPresentOrElse(invoice -> {
                System.out.println("    " + invoice);
                invoice.getLines().forEach(line -> System.out.println("      " + line));
                System.out.println("    Total : " + invoice.getTotal());
            }, () -> System.out.println("    (facture introuvable)"));
            System.out.println();

            // Lister les factures
            System.out.println("\n>>> Toutes les factures :");
            repository.findAll().forEach(invoice -> System.out.println("    " + invoice));
            System.out.println();

            // Supprimer une facture : ses lignes partent avec elle
            repository.deleteById(dupont.getId());
            System.out.println("\n>>> Après suppression : " + repository.findAll().size() + " factures\n");
        }
    }
}
