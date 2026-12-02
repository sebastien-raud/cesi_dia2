package fr.cesi.invoicing;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;
import java.util.Optional;

// Accès aux factures : chaque méthode ouvre son EntityManager et, si elle écrit, sa transaction
public class InvoiceRepository {

    private final EntityManagerFactory emf;

    public InvoiceRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    // Une seule opération : la cascade enregistre aussi les lignes
    public void save(Invoice invoice) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            em.persist(invoice);
            em.getTransaction().commit();
        }
    }

    public Optional<Invoice> findById(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            Invoice invoice = em.find(Invoice.class, id);
            if (invoice != null) {
                // Les lignes sont chargées à la demande (lazy) : il faut les lire tant que l'EntityManager est ouvert
                invoice.getLines().size();
            }
            return Optional.ofNullable(invoice);
        }
    }

    public List<Invoice> findAll() {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("SELECT i FROM Invoice i ORDER BY i.number", Invoice.class)
                    .getResultList();
        }
    }

    // TODO (étape 1) : les factures d'un client, par son nom, triées par numéro (requête JPQL paramétrée)
    public List<Invoice> findByCustomerName(String name) {
        return List.of();
    }

    // TODO (étape 2) : le chiffre d'affaires par client, du plus élevé au plus faible (un tableau [nom, total] par ligne)
    public List<Object[]> revenueByCustomer() {
        return List.of();
    }

    // TODO (étape 3) : une page de factures triées par numéro (page 1 = les premières)
    public List<Invoice> findPage(int page, int size) {
        return List.of();
    }

    // Étape 4 : toutes les factures avec leurs lignes. Fonctionne, mais envoie trop de requêtes SQL : à corriger
    public List<Invoice> findAllWithLines() {
        try (EntityManager em = emf.createEntityManager()) {
            List<Invoice> invoices = em.createQuery("SELECT i FROM Invoice i ORDER BY i.number", Invoice.class)
                    .getResultList();
            // Lit les lignes de chaque facture avant la fermeture de l'EntityManager
            invoices.forEach(invoice -> invoice.getLines().size());
            return invoices;
        }
    }

    // L'entité doit être gérée : on la relit dans cet EntityManager, la cascade supprime ses lignes
    public void deleteById(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Invoice invoice = em.find(Invoice.class, id);
            if (invoice != null) {
                em.remove(invoice);
            }
            em.getTransaction().commit();
        }
    }
}
