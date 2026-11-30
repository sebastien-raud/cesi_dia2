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
