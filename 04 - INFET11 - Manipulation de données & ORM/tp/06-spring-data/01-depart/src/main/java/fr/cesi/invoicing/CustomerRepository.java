package fr.cesi.invoicing;

import org.springframework.data.jpa.repository.JpaRepository;

// Une interface vide suffit : save, findById, findAll, count, deleteById... sont fournis par JpaRepository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {
}
