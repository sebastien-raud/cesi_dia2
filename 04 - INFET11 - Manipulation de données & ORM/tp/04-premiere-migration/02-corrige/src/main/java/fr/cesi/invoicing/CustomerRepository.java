package fr.cesi.invoicing;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

// Accès aux clients : même principe que InvoiceRepository
public class CustomerRepository {

    private final EntityManagerFactory emf;

    public CustomerRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public void save(Customer customer) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            em.persist(customer);
            em.getTransaction().commit();
        }
    }

    public List<Customer> findAll() {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("SELECT c FROM Customer c ORDER BY c.name", Customer.class)
                    .getResultList();
        }
    }
}
