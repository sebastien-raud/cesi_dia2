package fr.cesi.stock;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Un produit du stock : au centre du MCD, relié à sa catégorie, à ses fournisseurs et à ses mouvements
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "La référence est obligatoire")
    @Size(max = 20, message = "La référence ne doit pas dépasser 20 caractères")
    @Column(nullable = false, unique = true, length = 20)
    private String reference;

    @NotBlank(message = "Le nom du produit est obligatoire")
    @Size(max = 120, message = "Le nom ne doit pas dépasser 120 caractères")
    @Column(nullable = false, length = 120)
    private String name;

    @DecimalMin(value = "0.00", message = "Le prix ne peut pas être négatif")
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    // Plusieurs produits pour une catégorie : la clé étrangère category_id est ici, sans cascade (la catégorie existe avant)
    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id")
    private Category category;

    // N-N : Product possède la relation, la table d'association est décrite par @JoinTable
    @ManyToMany
    @JoinTable(name = "product_suppliers",
            joinColumns = @JoinColumn(name = "product_id"),
            inverseJoinColumns = @JoinColumn(name = "supplier_id"))
    private Set<Supplier> suppliers = new HashSet<>();

    // Les mouvements n'ont de sens que pour leur produit : ils sont enregistrés avec lui
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StockMovement> movements = new ArrayList<>();

    protected Product() {
    }

    public Product(String reference, String name, BigDecimal unitPrice, Category category) {
        this.reference = reference;
        this.name = name;
        this.unitPrice = unitPrice;
        this.category = category;
    }

    // Garde les deux côtés cohérents : le mouvement connaît son produit, le produit connaît ses mouvements
    public void addMovement(StockMovement movement) {
        movements.add(movement);
        movement.setProduct(this);
    }

    public void addSupplier(Supplier supplier) {
        suppliers.add(supplier);
    }

    public Integer getId() {
        return id;
    }

    public String getReference() {
        return reference;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public Category getCategory() {
        return category;
    }

    public Set<Supplier> getSuppliers() {
        return suppliers;
    }

    public List<StockMovement> getMovements() {
        return movements;
    }

    @Override
    public String toString() {
        return reference + " " + name;
    }
}
