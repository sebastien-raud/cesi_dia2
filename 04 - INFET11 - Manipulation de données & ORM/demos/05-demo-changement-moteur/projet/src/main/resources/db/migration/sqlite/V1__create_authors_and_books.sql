-- Version 1, écrite pour SQLite
CREATE TABLE authors (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE books (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title VARCHAR(200) NOT NULL,
    published_on DATE,
    author_id INTEGER NOT NULL REFERENCES authors (id)
);
