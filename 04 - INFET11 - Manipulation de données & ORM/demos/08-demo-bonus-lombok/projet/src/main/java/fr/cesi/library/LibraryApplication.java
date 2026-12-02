package fr.cesi.library;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;

// Application console : Spring démarre, exécute run(), puis s'arrête (pas de serveur web)
@SpringBootApplication
public class LibraryApplication implements CommandLineRunner {

    private final AuthorRepository authors;
    private final BookRepository books;

    // Spring fournit les repositories au constructeur
    public LibraryApplication(AuthorRepository authors, BookRepository books) {
        this.authors = authors;
        this.books = books;
    }

    public static void main(String[] args) {
        SpringApplication.run(LibraryApplication.class, args);
    }

    @Override
    public void run(String... args) {
        seed();

        System.out.println("\n>>> 1. Méthodes fournies : count() et findById()");
        System.out.println("    " + books.count() + " livres");
        System.out.println("    " + books.findById(1).orElseThrow());

        System.out.println("\n>>> 2. Méthode dérivée : findByAuthorName(\"Émile Zola\")");
        books.findByAuthorName("Émile Zola").forEach(b -> System.out.println("    " + b));

        System.out.println("\n>>> 3. Méthode dérivée : findAllByOrderByTitle()");
        books.findAllByOrderByTitle().forEach(b -> System.out.println("    " + b));

        System.out.println("\n>>> 4. @Query : livres parus depuis 1870");
        books.findRecent(LocalDate.of(1870, 1, 1)).forEach(b -> System.out.println("    " + b));

        System.out.println("\n>>> 5. Pagination : page 2, trois livres par page, triés par titre");
        Page<Book> page = books.findAll(PageRequest.of(1, 3, Sort.by("title")));
        page.forEach(b -> System.out.println("    " + b));
        System.out.println("    page " + (page.getNumber() + 1) + " sur " + page.getTotalPages()
                + ", " + page.getTotalElements() + " livres en tout");
        System.out.println();
    }

    // Jeu de données : la cascade enregistre les livres avec leur auteur, une transaction par save()
    private void seed() {
        Author hugo = new Author("Victor Hugo");
        hugo.addBook(new Book("Notre-Dame de Paris", LocalDate.of(1831, 3, 16)));
        hugo.addBook(new Book("Les Misérables", LocalDate.of(1862, 4, 3)));
        Author sand = new Author("George Sand");
        sand.addBook(new Book("Indiana", LocalDate.of(1832, 5, 1)));
        sand.addBook(new Book("La Mare au diable", LocalDate.of(1846, 1, 1)));
        Author zola = new Author("Émile Zola");
        zola.addBook(new Book("L'Assommoir", LocalDate.of(1877, 1, 1)));
        zola.addBook(new Book("Nana", LocalDate.of(1880, 3, 15)));
        zola.addBook(new Book("Germinal", LocalDate.of(1885, 3, 2)));
        authors.save(hugo);
        authors.save(sand);
        authors.save(zola);
    }
}
