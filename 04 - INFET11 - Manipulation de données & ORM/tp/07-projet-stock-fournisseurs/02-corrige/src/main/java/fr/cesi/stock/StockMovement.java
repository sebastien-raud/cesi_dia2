package fr.cesi.stock;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

// Une entrée (quantité positive) ou une sortie (quantité négative) de stock d'un produit
@Entity
@Table(name = "stock_movements")
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id")
    private Product product;

    @NotNull(message = "La quantité est obligatoire")
    @Column(nullable = false)
    private Integer quantity;

    @NotNull(message = "La date est obligatoire")
    @Column(name = "moved_on", nullable = false)
    private LocalDate movedOn;

    @NotBlank(message = "Le motif est obligatoire")
    @Size(max = 100, message = "Le motif ne doit pas dépasser 100 caractères")
    @Column(nullable = false, length = 100)
    private String reason;

    protected StockMovement() {
    }

    public StockMovement(int quantity, LocalDate movedOn, String reason) {
        this.quantity = quantity;
        this.movedOn = movedOn;
        this.reason = reason;
    }

    void setProduct(Product product) {
        this.product = product;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public LocalDate getMovedOn() {
        return movedOn;
    }

    public String getReason() {
        return reason;
    }

    @Override
    public String toString() {
        return movedOn + " " + (quantity > 0 ? "+" : "") + quantity + " (" + reason + ")";
    }
}
