package fr.cesi.library;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class App {

    public static void main(String[] args) {
        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("library")) {

            // 1. Cascade : un seul persist (l'auteur), les livres suivent
            Integer authorId;
            try (EntityManager em = emf.createEntityManager()) {
                em.getTransaction().begin();
                Author hugo = new Author("Victor Hugo");
                hugo.addBook(new Book("Les Misérables"));
                hugo.addBook(new Book("Notre-Dame de Paris"));
                em.persist(hugo);
                em.getTransaction().commit();
                authorId = hugo.getId();
                System.out.println("\n>>> Enregistré : " + hugo + ", " + hugo.getBooks() + "\n");
            }

            // 2. Navigation : on relit l'auteur, ses livres viennent avec la relation
            try (EntityManager em = emf.createEntityManager()) {
                Author hugo = em.find(Author.class, authorId);
                System.out.println("\n>>> Relu : " + hugo + ", " + hugo.getBooks() + "\n");
            }

            // 3. Piège : un seul côté mis à jour (setAuthor sans passer par addBook)
            try (EntityManager em = emf.createEntityManager()) {
                em.getTransaction().begin();
                Author hugo = em.find(Author.class, authorId);
                System.out.println("\n>>> Livres de l'auteur avant : " + hugo.getBooks() + "\n");
                Book contemplations = new Book("Les Contemplations");
                contemplations.setAuthor(hugo);
                em.persist(contemplations);
                em.getTransaction().commit();
                System.out.println("\n>>> Après setAuthor seul, la liste en mémoire : " + hugo.getBooks());
                System.out.println(">>> Pourtant en base, le livre a bien son author_id\n");
            }

            // 4. orphanRemoval : retirer un livre de la liste le supprime de la base
            try (EntityManager em = emf.createEntityManager()) {
                em.getTransaction().begin();
                Author hugo = em.find(Author.class, authorId);
                hugo.removeBook(hugo.getBooks().getFirst());
                em.getTransaction().commit();
                System.out.println("\n>>> Après removeBook : " + hugo.getBooks() + "\n");
            }

            // 5. Cascade à la suppression : supprimer l'auteur supprime ses livres
            try (EntityManager em = emf.createEntityManager()) {
                em.getTransaction().begin();
                em.remove(em.find(Author.class, authorId));
                em.getTransaction().commit();
                Long remaining = em.createQuery("SELECT COUNT(b) FROM Book b", Long.class).getSingleResult();
                System.out.println("\n>>> Auteur supprimé, livres restants : " + remaining + "\n");
            }
        }
    }
}
