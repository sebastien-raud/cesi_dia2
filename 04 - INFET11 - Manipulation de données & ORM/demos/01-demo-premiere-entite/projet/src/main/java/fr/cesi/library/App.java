package fr.cesi.library;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.time.LocalDate;
import java.util.List;

public class App {

    public static void main(String[] args) {
        // Une fabrique par application : lit persistence.xml et crée les tables
        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("library")) {

            // 1. Créer : persist dans une transaction
            Integer id;
            try (EntityManager em = emf.createEntityManager()) {
                em.getTransaction().begin();
                Book miserables = new Book("Les Misérables", LocalDate.of(1862, 4, 3));
                em.persist(miserables);
                em.persist(new Book("Notre-Dame de Paris", LocalDate.of(1831, 3, 16)));
                em.persist(new Book("Les Contemplations", LocalDate.of(1856, 4, 23)));
                em.getTransaction().commit();
                id = miserables.getId();
                System.out.println("\n>>> Enregistré : " + miserables + "\n");
            }

            // 2. Lire par id, 3. modifier une entité gérée : aucun appel explicite, l'UPDATE part au commit
            try (EntityManager em = emf.createEntityManager()) {
                em.getTransaction().begin();
                Book book = em.find(Book.class, id);
                System.out.println("\n>>> Relu : " + book + "\n");
                book.setTitle("Les Misérables (édition intégrale)");
                em.getTransaction().commit();
            }

            // 4. Lister : une recherche, donc une requête JPQL (sur la classe Book, pas sur la table books)
            try (EntityManager em = emf.createEntityManager()) {
                List<Book> books = em
                        .createQuery("SELECT b FROM Book b ORDER BY b.title", Book.class)
                        .getResultList();
                System.out.println("\n>>> Livres triés par titre :");
                books.forEach(b -> System.out.println("    " + b));
                System.out.println();
            }

            // 5. Supprimer : l'entité doit être gérée, donc relue dans cet EntityManager
            try (EntityManager em = emf.createEntityManager()) {
                em.getTransaction().begin();
                em.remove(em.find(Book.class, id));
                em.getTransaction().commit();
                System.out.println("\n>>> Supprimé : livre #" + id + "\n");
            }
        }
    }
}
