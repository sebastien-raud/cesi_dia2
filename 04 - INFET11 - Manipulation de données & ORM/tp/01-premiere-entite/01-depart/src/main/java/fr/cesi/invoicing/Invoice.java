package fr.cesi.invoicing;

import java.time.LocalDate;

// Une facture de L'Atelier du Meuble : pour l'instant, une simple classe Java
public class Invoice {

    private String number;
    private LocalDate date;
    private String client;

    public Invoice(String number, LocalDate date, String client) {
        this.number = number;
        this.date = date;
        this.client = client;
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
