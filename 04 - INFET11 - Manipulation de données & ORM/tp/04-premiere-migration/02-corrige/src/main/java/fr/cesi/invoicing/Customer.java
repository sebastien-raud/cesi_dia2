package fr.cesi.invoicing;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Un client de L'Atelier du Meuble : saisi une seule fois, référencé par ses factures
@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Contraintes Java (vérifiées avant l'envoi du SQL) et contraintes de la base (@Column) se complètent
    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
    @Column(nullable = false, length = 100)
    private String name;

    @NotBlank(message = "L'e-mail est obligatoire")
    @Email(message = "L'e-mail est invalide")
    @Size(max = 150, message = "L'e-mail ne doit pas dépasser 150 caractères")
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    // Constructeur sans argument obligatoire pour JPA
    protected Customer() {
    }

    public Customer(String name, String email) {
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
        return name + " <" + email + ">";
    }
}
