package fr.cesi.stock;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Une catégorie de produits (Tables, Chaises...) : le côté « 1 » de la relation avec Product
@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "Le nom de la catégorie est obligatoire")
    @Size(max = 80, message = "Le nom ne doit pas dépasser 80 caractères")
    @Column(nullable = false, unique = true, length = 80)
    private String name;

    // Constructeur sans argument obligatoire pour JPA
    protected Category() {
    }

    public Category(String name) {
        this.name = name;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
