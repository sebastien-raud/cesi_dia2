package fr.cesi.invoicing;

import org.springframework.data.jpa.repository.JpaRepository;

// Spring écrit la classe qui implémente cette interface : save, findById, findAll, findAll(Pageable)... sont déjà là
public interface InvoiceRepository extends JpaRepository<Invoice, Integer> {

    // TODO (étape 2) : méthode dérivée, les factures d'un client par son nom, triées par numéro

    // TODO (étape 3) : @Query, le chiffre d'affaires par client (JPQL du TP5)

    // TODO (étape 5) : @Query avec JOIN FETCH, toutes les factures avec leur client et leurs lignes
}
