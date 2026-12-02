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

    // Étape 1 : les factures d'un client, par son nom. Un paramètre nommé, jamais de concaténation
    public List<Invoice> findByCustomerName(String name) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery(
                            "SELECT i FROM Invoice i WHERE i.customer.name = :name ORDER BY i.number", Invoice.class)
                    .setParameter("name", name)
                    .getResultList();
        }
    }

    // Étape 2 : le chiffre d'affaires par client. Le résultat n'est plus une entité : un tableau [nom, total] par ligne
    public List<Object[]> revenueByCustomer() {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery(
                            "SELECT i.customer.name, SUM(l.quantity * l.unitPrice) "
                                    + "FROM Invoice i JOIN i.lines l "
                                    + "GROUP BY i.customer.name "
                                    + "ORDER BY SUM(l.quantity * l.unitPrice) DESC", Object[].class)
                    .getResultList();
        }
    }

    // Étape 3 : une page de factures (page 1 = les premières), triées par numéro
    public List<Invoice> findPage(int page, int size) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("SELECT i FROM Invoice i ORDER BY i.number", Invoice.class)
                    .setFirstResult((page - 1) * size)
                    .setMaxResults(size)
                    .getResultList();
        }
    }

    // Étape 4 : toutes les factures avec leur client et leurs lignes, en une seule requête
    public List<Invoice> findAllWithLines() {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery(
                            "SELECT DISTINCT i FROM Invoice i JOIN FETCH i.customer JOIN FETCH i.lines ORDER BY i.number",
                            Invoice.class)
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
