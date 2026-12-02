package fr.cesi.library;

import org.springframework.data.jpa.repository.JpaRepository;

// Aucune méthode à écrire : save, findById, findAll, count, deleteById... sont fournies
public interface AuthorRepository extends JpaRepository<Author, Integer> {
}
