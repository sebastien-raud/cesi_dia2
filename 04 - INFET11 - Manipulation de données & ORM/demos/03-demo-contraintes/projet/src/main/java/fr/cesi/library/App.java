package fr.cesi.library;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

import java.util.Map;

public class App {

    public static void main(String[] args) {
        // 1. Sans Bean Validation : seule la base vérifie (validation et contrôle des nullable désactivés pour la démonstration)
        System.out.println("\n========== Sans Bean Validation ==========");
        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("library", Map.of(
                "jakarta.persistence.validation.mode", "none",
                "hibernate.check_nullability", "false"))) {
            save(emf, new Book(null, "9782253096344"));
            save(emf, new Book("Les Misérables", "978-2-253"));
        }

        // 2. Avec Bean Validation (comportement par défaut) : l'objet est vérifié avant tout SQL
        System.out.println("\n========== Avec Bean Validation ==========");
        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("library")) {
            save(emf, new Book(null, "9782253096344"));
            save(emf, new Book("Les Misérables", "978-2-253"));
            save(emf, new Author(""));
            save(emf, new Book("Les Misérables", "9782253096344"));
            // ISBN déjà utilisé : Bean Validation ne connaît pas la base, seule la contrainte unique le refuse
            save(emf, new Book("Notre-Dame de Paris", "9782253096344"));
        }
    }

    // Enregistre une entité et affiche le résultat ou l'erreur
    private static void save(EntityManagerFactory emf, Object entity) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            try {
                em.persist(entity);
                em.getTransaction().commit();
                System.out.println(">>> Enregistré : " + entity);
            } catch (ConstraintViolationException e) {
                // Refus de Bean Validation : un message par champ en erreur
                System.out.println(">>> Refusé par Bean Validation :");
                for (ConstraintViolation<?> violation : e.getConstraintViolations()) {
                    System.out.println("    " + violation.getPropertyPath() + " : " + violation.getMessage());
                }
                em.getTransaction().rollback();
            } catch (RuntimeException e) {
                // Refus de la base : erreur SQL
                System.out.println(">>> Refusé par la base : " + e.getClass().getSimpleName() + " : " + e.getMessage());
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
            }
        }
    }
}
