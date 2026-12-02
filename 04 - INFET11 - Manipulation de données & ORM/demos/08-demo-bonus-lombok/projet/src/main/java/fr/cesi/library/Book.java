package fr.cesi.library;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "books")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "published_on")
    private LocalDate publishedOn;

    // Un setter seulement là où le code en a besoin (Author.addBook), pas sur tous les champs
    @Setter
    @ManyToOne(optional = false)
    @JoinColumn(name = "author_id")
    private Author author;

    public Book(String title, LocalDate publishedOn) {
        this.title = title;
        this.publishedOn = publishedOn;
    }

    // toString écrit à la main : il n'affiche que le nom de l'auteur, pas toute l'entité
    @Override
    public String toString() {
        return title + " (" + publishedOn.getYear() + ", " + author.getName() + ")";
    }

}
