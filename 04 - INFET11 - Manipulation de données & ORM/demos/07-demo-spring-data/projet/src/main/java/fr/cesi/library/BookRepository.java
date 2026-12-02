package fr.cesi.library;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

// Spring écrit la classe qui implémente cette interface au démarrage
public interface BookRepository extends JpaRepository<Book, Integer> {

    // Méthodes dérivées : la requête est déduite du nom (author.name, puis tri par title)
    List<Book> findByAuthorName(String name);

    List<Book> findAllByOrderByTitle();

    // Requête écrite à la main, en JPQL, quand le nom deviendrait illisible
    @Query("SELECT b FROM Book b WHERE b.publishedOn >= :date ORDER BY b.publishedOn")
    List<Book> findRecent(@Param("date") LocalDate date);

    // Déjà fournie par JpaRepository, redéclarée ici pour la montrer
    Page<Book> findAll(Pageable pageable);
}
