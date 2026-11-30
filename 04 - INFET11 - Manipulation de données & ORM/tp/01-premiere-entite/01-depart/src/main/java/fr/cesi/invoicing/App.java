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
            Integer id = null;
            try (EntityManager em = emf.createEntityManager()) {
                em.getTransaction().begin();
                // TODO : enregistrer trois factures, dont F-2026-001, puis noter l'id de la première
                em.getTransaction().commit();
                System.out.println("\n>>> Enregistré : ...\n");
            }

            // Étape 3 : lire une facture par son id
            try (EntityManager em = emf.createEntityManager()) {
                // TODO : relire la première facture
                System.out.println("\n>>> Relu : ...\n");
            }

            // Étape 4 : modifier le client de la facture
            try (EntityManager em = emf.createEntityManager()) {
                em.getTransaction().begin();
                // TODO : relire la première facture et changer son client
                em.getTransaction().commit();
            }

            // Étape 5 : lister les factures, triées par numéro
            try (EntityManager em = emf.createEntityManager()) {
                List<Invoice> invoices = List.of(); // TODO : remplacer par une requête JPQL
                System.out.println("\n>>> Factures triées par numéro :");
                invoices.forEach(i -> System.out.println("    " + i));
                System.out.println();
            }

            // Étape 6 : supprimer la première facture
            try (EntityManager em = emf.createEntityManager()) {
                em.getTransaction().begin();
                // TODO : supprimer la première facture
                em.getTransaction().commit();
                System.out.println("\n>>> Supprimé : ...\n");
            }
        }
    }
}
