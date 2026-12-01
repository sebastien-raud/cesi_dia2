package fr.cesi.library;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 200)
    private String title;

    // Colonne ajoutée par la migration V2
    @Column(length = 13)
    private String isbn;

    // Étape 5 de la démo : décommenter, constater l'échec de validate, puis écrire V3__add_page_count_to_books.sql
    @Column(name = "page_count")
    private Integer pageCount;

    protected Book() {
    }

    @Override
    public String toString() {
        return "Book #" + id + " : " + title + " (ISBN " + isbn + ")";
    }
}
