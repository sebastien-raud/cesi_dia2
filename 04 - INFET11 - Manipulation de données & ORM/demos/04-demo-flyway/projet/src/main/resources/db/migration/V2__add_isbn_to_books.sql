-- Version 2 : ajout de l'ISBN, les livres déjà enregistrés sont conservés
ALTER TABLE books ADD COLUMN isbn VARCHAR(13);

-- Une migration peut aussi modifier les données existantes
UPDATE books SET isbn = '9782253096344' WHERE title = 'Les Misérables';
