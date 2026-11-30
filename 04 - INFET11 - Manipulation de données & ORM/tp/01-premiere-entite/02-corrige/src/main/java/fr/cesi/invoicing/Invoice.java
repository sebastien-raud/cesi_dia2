package fr.cesi.invoicing;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

// Une facture de L'Atelier du Meuble : la classe correspond à la table invoices
@Entity
@Table(name = "invoices")
public class Invoice {

    // Clé primaire technique, valeur produite par la base ; le numéro de facture reste une clé métier
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 20)
    private String number;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false, length = 100)
    private String client;

    // Constructeur sans argument obligatoire pour JPA
    protected Invoice() {
    }

    public Invoice(String number, LocalDate date, String client) {
        this.number = number;
        this.date = date;
        this.client = client;
    }

    public Integer getId() {
        return id;
    }

    public String getNumber() {
        return number;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getClient() {
        return client;
    }

    public void setClient(String client) {
        this.client = client;
    }

    @Override
    public String toString() {
        return number + " du " + date + " : " + client;
    }
}
