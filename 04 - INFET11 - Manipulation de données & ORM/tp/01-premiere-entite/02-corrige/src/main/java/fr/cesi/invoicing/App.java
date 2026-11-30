package fr.cesi.invoicing;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.time.LocalDate;
import java.util.List;

public class App {

    public static void main(String[] args) {
        // Une fabrique par application : lit persistence.xml et crée les tables
        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("invoicing")) {

            // Étape 2 : créer trois factures
            Integer id;
            try (EntityManager em = emf.createEntityManager()) {
                em.getTransaction().begin();
                Invoice first = new Invoice("F-2026-001", LocalDate.of(2026, 3, 2), "Atelier Dupont");
                em.persist(first);
                em.persist(new Invoice("F-2026-002", LocalDate.of(2026, 3, 9), "Mairie de Saint-Rémy"));
                em.persist(new Invoice("F-2026-003", LocalDate.of(2026, 3, 16), "Hôtel des Tilleuls"));
                em.getTransaction().commit();
                // L'id est renseigné par la base au moment du commit
                id = first.getId();
                System.out.println("\n>>> Enregistré : " + first + " (id " + id + ")\n");
            }

            // Étape 3 : lire une facture par son id
            try (EntityManager em = emf.createEntityManager()) {
                Invoice invoice = em.find(Invoice.class, id);
                System.out.println("\n>>> Relu : " + invoice + "\n");
            }

            // Étape 4 : modifier le client, aucun appel explicite : l'UPDATE part au commit
            try (EntityManager em = emf.createEntityManager()) {
                em.getTransaction().begin();
                Invoice invoice = em.find(Invoice.class, id);
                invoice.setClient("Atelier Dupont SARL");
                em.getTransaction().commit();
            }

            // Étape 5 : lister, une recherche, donc une requête JPQL (sur la classe Invoice, pas sur la table invoices)
            try (EntityManager em = emf.createEntityManager()) {
                List<Invoice> invoices = em
                        .createQuery("SELECT i FROM Invoice i ORDER BY i.number", Invoice.class)
                        .getResultList();
                System.out.println("\n>>> Factures triées par numéro :");
                invoices.forEach(i -> System.out.println("    " + i));
                System.out.println();
            }

            // Étape 6 : supprimer, l'entité doit être gérée, donc relue dans cet EntityManager
            try (EntityManager em = emf.createEntityManager()) {
                em.getTransaction().begin();
                Invoice invoice = em.find(Invoice.class, id);
                em.remove(invoice);
                em.getTransaction().commit();
                System.out.println("\n>>> Supprimé : " + invoice.getNumber() + "\n");
            }
        }
    }
}
