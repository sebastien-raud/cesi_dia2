package fr.cesi.invoicing;

// Cycle de vie d'une facture : brouillon, envoyée au client, payée
public enum InvoiceStatus {
    DRAFT,
    SENT,
    PAID
}
