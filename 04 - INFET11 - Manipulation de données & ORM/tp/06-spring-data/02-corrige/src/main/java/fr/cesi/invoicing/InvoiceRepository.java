package fr.cesi.invoicing;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

// Spring écrit la classe qui implémente cette interface : save, findById, findAll, findAll(Pageable)... sont déjà là
public interface InvoiceRepository extends JpaRepository<Invoice, Integer> {

    // Étape 2 : méthode dérivée, Spring lit le nom de la méthode et en déduit la requête
    List<Invoice> findByCustomerNameOrderByNumber(String name);

    // Étape 3 : le JPQL du TP5, quand le nom de la méthode deviendrait illisible
    @Query("SELECT i.customer.name, SUM(l.quantity * l.unitPrice) "
            + "FROM Invoice i JOIN i.lines l "
            + "GROUP BY i.customer.name "
            + "ORDER BY SUM(l.quantity * l.unitPrice) DESC")
    List<Object[]> revenueByCustomer();

    // Étape 5 : toutes les factures avec leur client et leurs lignes, en une seule requête
    @Query("SELECT DISTINCT i FROM Invoice i JOIN FETCH i.customer JOIN FETCH i.lines ORDER BY i.number")
    List<Invoice> findAllWithLines();
}
