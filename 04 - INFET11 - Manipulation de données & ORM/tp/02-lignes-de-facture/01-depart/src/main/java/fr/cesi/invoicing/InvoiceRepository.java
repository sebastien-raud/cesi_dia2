package fr.cesi.invoicing;

import jakarta.persistence.EntityManagerFactory;

import java.util.List;
import java.util.Optional;

// Accès aux factures : chaque méthode ouvre son EntityManager et, si elle écrit, sa transaction
public class InvoiceRepository {

    private final EntityManagerFactory emf;

    public InvoiceRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    // TODO (étape 3) : enregistrer la facture (et ses lignes) en une seule opération
    public void save(Invoice invoice) {
    }

    // TODO (étape 3) : relire la facture, avec ses lignes
    public Optional<Invoice> findById(Integer id) {
        return Optional.empty();
    }

    // TODO (étape 3) : lister les factures, triées par numéro
    public List<Invoice> findAll() {
        return List.of();
    }

    // TODO (étape 3) : supprimer la facture (et ses lignes)
    public void deleteById(Integer id) {
    }
}
