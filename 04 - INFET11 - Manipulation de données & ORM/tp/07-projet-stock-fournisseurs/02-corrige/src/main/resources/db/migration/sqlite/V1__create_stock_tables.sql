-- Schéma du stock, écrit à partir du MCD (version SQLite)
CREATE TABLE categories (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(80) NOT NULL UNIQUE
);

CREATE TABLE products (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    reference VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    unit_price NUMERIC(10,2) NOT NULL,
    category_id INTEGER NOT NULL REFERENCES categories (id)
);

CREATE TABLE suppliers (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE
);

-- Table d'association de la relation N-N entre produits et fournisseurs
CREATE TABLE product_suppliers (
    product_id INTEGER NOT NULL REFERENCES products (id),
    supplier_id INTEGER NOT NULL REFERENCES suppliers (id),
    PRIMARY KEY (product_id, supplier_id)
);

-- quantity : positive pour une entrée de stock, négative pour une sortie
CREATE TABLE stock_movements (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    product_id INTEGER NOT NULL REFERENCES products (id),
    quantity INTEGER NOT NULL,
    moved_on DATE NOT NULL,
    reason VARCHAR(100) NOT NULL
);
