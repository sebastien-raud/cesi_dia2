package fr.cesi.invoicing;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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

    // Enregistré sous forme de texte (DRAFT, SENT, PAID) : lisible en base et sans risque si l'ordre de l'enum change
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InvoiceStatus status = InvoiceStatus.DRAFT;

    // Le client n'est plus un texte libre : une facture référence un client, la clé étrangère customer_id est ici
    // Pas de cascade : un client existe indépendamment de ses factures, il doit être enregistré avant
    @ManyToOne(optional = false)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // Côté inverse : pas de colonne ici, la clé étrangère est dans invoice_lines (champ invoice de InvoiceLine)
    // Cascade : enregistrer ou supprimer la facture fait de même pour ses lignes ; orphanRemoval : une ligne retirée de la liste est supprimée
    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InvoiceLine> lines = new ArrayList<>();

    // Constructeur sans argument obligatoire pour JPA
    protected Invoice() {
    }

    public Invoice(String number, LocalDate date, Customer customer) {
        this.number = number;
        this.date = date;
        this.customer = customer;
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

    public InvoiceStatus getStatus() {
        return status;
    }

    public void setStatus(InvoiceStatus status) {
        this.status = status;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public List<InvoiceLine> getLines() {
        return lines;
    }

    // Met à jour les deux côtés de la relation : la liste de la facture et la facture de la ligne
    public void addLine(InvoiceLine line) {
        lines.add(line);
        line.setInvoice(this);
    }

    // Total de la facture : somme des totaux de ses lignes
    public BigDecimal getTotal() {
        return lines.stream()
                .map(InvoiceLine::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public String toString() {
        return number + " du " + date + " : " + customer.getName() + " [" + status + "]";
    }
}
