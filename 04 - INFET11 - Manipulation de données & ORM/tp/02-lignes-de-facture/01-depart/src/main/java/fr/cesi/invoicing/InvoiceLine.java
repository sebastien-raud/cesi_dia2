package fr.cesi.invoicing;

import java.math.BigDecimal;

// Une ligne de facture : n'existe pas sans sa facture
public class InvoiceLine {

    private Integer id;

    private Invoice invoice;

    private String description;

    private int quantity;

    // BigDecimal pour l'argent : jamais de double
    private BigDecimal unitPrice;

    // Constructeur sans argument obligatoire pour JPA
    protected InvoiceLine() {
    }

    public InvoiceLine(String description, int quantity, BigDecimal unitPrice) {
        this.description = description;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public Integer getId() {
        return id;
    }

    public Invoice getInvoice() {
        return invoice;
    }

    // Appelé par Invoice.addLine() pour garder les deux côtés cohérents
    void setInvoice(Invoice invoice) {
        this.invoice = invoice;
    }

    public String getDescription() {
        return description;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    @Override
    public String toString() {
        return quantity + " x " + description + " à " + unitPrice + " = " + getTotal();
    }
}
