-- Version 1 : la table des livres
CREATE TABLE books (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title VARCHAR(200) NOT NULL
);

INSERT INTO books (title) VALUES ('Les Misérables');
INSERT INTO books (title) VALUES ('Notre-Dame de Paris');
