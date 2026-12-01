package fr.cesi.stock;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Un fournisseur : la relation avec les produits est déclarée côté Product, ici on ne la connaît pas
@Entity
@Table(name = "suppliers")
public class Supplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "Le nom du fournisseur est obligatoire")
    @Size(max = 120, message = "Le nom ne doit pas dépasser 120 caractères")
    @Column(nullable = false, length = 120)
    private String name;

    @NotBlank(message = "L'e-mail est obligatoire")
    @Email(message = "L'e-mail est invalide")
    @Size(max = 150, message = "L'e-mail ne doit pas dépasser 150 caractères")
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    protected Supplier() {
    }

    public Supplier(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String toString() {
        return name;
    }
}
