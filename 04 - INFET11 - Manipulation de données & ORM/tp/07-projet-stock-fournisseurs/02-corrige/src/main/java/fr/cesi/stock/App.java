package fr.cesi.stock;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.flywaydb.core.Flyway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Sans argument : SQLite. Avec l'argument « postgresql » : PostgreSQL (jour 3)
public class App {

    public static void main(String[] args) {
        String engine = args.length > 0 ? args[0] : "sqlite";

        // Flyway joue les scripts du dossier du moteur choisi, avant tout accès par Hibernate
        Flyway flyway = engine.equals("postgresql")
                ? Flyway.configure().dataSource("jdbc:postgresql://localhost:5432/stock", "stock", "stock")
                        .locations("classpath:db/migration/postgresql").load()
                : Flyway.configure().dataSource("jdbc:sqlite:stock.db", null, null)
                        .locations("classpath:db/migration/sqlite").load();
        flyway.migrate();

        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory(engine)) {
            // La base est conservée d'un lancement à l'autre : on n'enregistre les données qu'une fois
            if (count(emf, "Product") == 0) {
                seed(emf);
            }

            System.out.println("\n>>> Moteur : " + engine);

            System.out.println("\n>>> 1. Produits de la catégorie Tables :");
            try (EntityManager em = emf.createEntityManager()) {
                em.createQuery("SELECT p FROM Product p WHERE p.category.name = :name ORDER BY p.reference", Product.class)
                        .setParameter("name", "Tables")
                        .getResultList()
                        .forEach(p -> System.out.println("    " + p));
            }

            System.out.println("\n>>> 2. Stock de chaque produit (somme des mouvements) :");
            try (EntityManager em = emf.createEntityManager()) {
                em.createQuery("SELECT p.reference, p.name, COALESCE(SUM(m.quantity), 0) "
                                + "FROM Product p LEFT JOIN p.movements m "
                                + "GROUP BY p.reference, p.name ORDER BY p.reference", Object[].class)
                        .getResultList()
                        .forEach(row -> System.out.println("    " + row[0] + " " + row[1] + " : " + row[2]));
            }

            System.out.println("\n>>> 3. Fournisseurs de chaque produit :");
            try (EntityManager em = emf.createEntityManager()) {
                em.createQuery("SELECT DISTINCT p FROM Product p JOIN FETCH p.suppliers ORDER BY p.reference", Product.class)
                        .getResultList()
                        .forEach(p -> System.out.println("    " + p + " : " + p.getSuppliers().stream().map(Supplier::getName).sorted().toList()));
            }

            System.out.println("\n>>> 4. Mouvements de T-001 :");
            try (EntityManager em = emf.createEntityManager()) {
                em.createQuery("SELECT m FROM StockMovement m WHERE m.product.reference = :ref ORDER BY m.movedOn, m.id",
                                StockMovement.class)
                        .setParameter("ref", "T-001")
                        .getResultList()
                        .forEach(m -> System.out.println("    " + m));
            }
            System.out.println();
        }
    }

    private static long count(EntityManagerFactory emf, String entity) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("SELECT COUNT(e) FROM " + entity + " e", Long.class).getSingleResult();
        }
    }

    // Quatre produits, deux catégories, deux fournisseurs ; la cascade enregistre les mouvements avec leur produit
    private static void seed(EntityManagerFactory emf) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            Category tables = new Category("Tables");
            Category chairs = new Category("Chaises");
            em.persist(tables);
            em.persist(chairs);

            Supplier oak = new Supplier("Scierie du Vercors", "commandes@scierie-vercors.example");
            Supplier steel = new Supplier("Métal & Co", "contact@metal-co.example");
            em.persist(oak);
            em.persist(steel);

            Product oakTable = new Product("T-001", "Table en chêne 180 cm", new BigDecimal("890.00"), tables);
            oakTable.addSupplier(oak);
            oakTable.addMovement(new StockMovement(10, LocalDate.of(2026, 3, 2), "Livraison fournisseur"));
            oakTable.addMovement(new StockMovement(-3, LocalDate.of(2026, 3, 9), "Vente"));
            oakTable.addMovement(new StockMovement(-2, LocalDate.of(2026, 3, 16), "Vente"));

            Product metalTable = new Product("T-002", "Table de bistrot métal", new BigDecimal("210.00"), tables);
            metalTable.addSupplier(steel);
            metalTable.addMovement(new StockMovement(20, LocalDate.of(2026, 3, 2), "Livraison fournisseur"));
            metalTable.addMovement(new StockMovement(-8, LocalDate.of(2026, 3, 23), "Vente"));

            Product stackable = new Product("C-001", "Chaise empilable", new BigDecimal("65.00"), chairs);
            stackable.addSupplier(steel);
            stackable.addSupplier(oak);
            stackable.addMovement(new StockMovement(50, LocalDate.of(2026, 3, 2), "Livraison fournisseur"));
            stackable.addMovement(new StockMovement(-12, LocalDate.of(2026, 3, 30), "Vente"));

            Product stool = new Product("C-002", "Tabouret de bar", new BigDecimal("48.00"), chairs);
            stool.addSupplier(oak);

            for (Product product : List.of(oakTable, metalTable, stackable, stool)) {
                em.persist(product);
            }
            em.getTransaction().commit();
        }
    }
}
