package fr.cesi.library;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "authors")
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Côté Java (Bean Validation) et côté base (@Column)
    @NotBlank(message = "Le nom de l'auteur est obligatoire")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String name;

    protected Author() {
    }

    public Author(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Author #" + id + " : " + name;
    }
}
