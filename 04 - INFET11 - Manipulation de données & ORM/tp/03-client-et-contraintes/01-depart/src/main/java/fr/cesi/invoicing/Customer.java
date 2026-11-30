package fr.cesi.invoicing;

// Un client de L'Atelier du Meuble : saisi une seule fois, référencé par ses factures
public class Customer {

    private Integer id;

    private String name;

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
