package fr.cesi.library;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

// Un livre : la classe correspond à la table books
@Entity
@Table(name = "books")
public class Book {

    // Clé primaire, valeur produite par la base
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 200)
    private String title;

    // Sans @Column : colonne nommée comme le champ, type déduit de LocalDate
    private LocalDate publishedOn;

    // Constructeur sans argument obligatoire pour JPA
    protected Book() {
    }

    public Book(String title, LocalDate publishedOn) {
        this.title = title;
        this.publishedOn = publishedOn;
    }

    public Integer getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDate getPublishedOn() {
        return publishedOn;
    }

    @Override
    public String toString() {
        return "Book #" + id + " : " + title + " (" + publishedOn + ")";
    }
}
