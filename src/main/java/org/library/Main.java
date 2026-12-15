package org.library;

import org.library.config.ApplicationConfig;
import org.library.exception.AccessDeniedException;
import org.library.exception.ConfigurationException;
import org.library.exception.InvalidLoanPeriodException;
import org.library.exception.LoanLimitExceededException;
import org.library.model.Book;
import org.library.model.Reader;
import org.library.monitoring.MetricsServer;
import org.library.repository.BookRepository;
import org.library.repository.BookRepositoryImpl;
import org.library.repository.ReaderRepository;
import org.library.repository.ReaderRepositoryImpl;
import org.library.service.Library;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class Main {

    public static void main(String[] args) throws IOException {
        ApplicationConfig config;
        try {
            config = ApplicationConfig.load();
        } catch (ConfigurationException e) {
            System.err.println("Configuration error: " + e.getMessage());
            System.exit(1);
            return;
        }
        if (Boolean.getBoolean("app.demo")) {
            System.exit(Demo.verify(config));
            return;
        }
        BookRepository bookRepository = new BookRepositoryImpl();
        ReaderRepository readerRepository = new ReaderRepositoryImpl();
        Library library = new Library(bookRepository, readerRepository, config);

        MetricsServer.start();
        System.out.println("Metrics endpoint: http://localhost:" + MetricsServer.PORT + "/metrics\n");
        System.out.println("Configuration: environment=" + config.getEnvironment()
                + ", max.books.per.reader=" + config.getMaxBooksPerReader()
                + ", loan.period.days=" + config.getLoanPeriodDays() + "\n");

        System.out.println("=== Library scenario ===\n");

        Reader ivanov = new Reader(1, "T-001", "Ivan Ivanov", "+375-900-111-22-33", "ivanov@mail.ru");
        Reader petrova = new Reader(2, "T-002", "Maria Petrova", "+375-900-444-55-66", null);
        library.addReader(ivanov);
        library.addReader(petrova);
        System.out.println("1. Registered readers:");
        System.out.println("   " + ivanov);
        System.out.println("   " + petrova);

        Book book1 = new Book(1, "War and Peace", "Leo Tolstoy", "978-5-00000-001-1", 1869);
        Book book2 = new Book(2, "Crime and Punishment", "Fyodor Dostoevsky", "978-5-00000-002-8", 1866);
        Book book3 = new Book(3, "The Master and Margarita", "Mikhail Bulgakov", "978-5-00000-003-5", 1967);
        library.addBook(book1);
        library.addBook(book2);
        library.addBook(book3);
        System.out.println("2. Books added to the collection: " + library.getAllBooks().size());
        library.getAllBooks().forEach(b -> System.out.println("   " + b));

        System.out.println();

        long bookId = 1;
        long firstReaderId = 1;
        library.borrowBook(bookId, firstReaderId);
        Book borrowed = library.getBookById(bookId);
        System.out.println("3. Book borrowed by the first reader (success):");
        System.out.println("   " + borrowed);

        try {
            library.borrowBook(bookId, 2);
            System.out.println("4. UNEXPECTED: book borrowed by the second reader");
        } catch (Exception e) {
            System.out.println("4. Failure (a borrowed book cannot be lent to another reader):");
            System.out.println("   " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }

        try {
            library.borrowBook(bookId, firstReaderId);
            System.out.println("5. UNEXPECTED: book borrowed again by the first reader");
        } catch (Exception e) {
            System.out.println("5. Failure (the book is already held by the first reader):");
            System.out.println("   " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }

        library.returnBook(bookId);
        System.out.println("6. Book returned to the collection:");
        System.out.println("   " + library.getBookById(bookId));

        try {
            library.borrowBook(bookId, 999);
            System.out.println("7. UNEXPECTED: book borrowed by an unknown reader");
        } catch (Exception e) {
            System.out.println("7. Failure (unknown reader):");
            System.out.println("   " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }

        library.borrowBook(bookId, 2);
        System.out.println("8. Available book borrowed by the second reader (success):");
        System.out.println("   " + library.getBookById(bookId));

        System.out.println();

        System.out.println("9. Collection (all books):");
        library.getAllBooks().forEach(b -> System.out.println("   " + b));
        System.out.println("   Borrowed books:");
        library.getBorrowedBooks().forEach(b -> System.out.println("   " + b));

        System.out.println();

        System.out.println("10. ISBN validation:");
        library.getAllBooks().forEach(b ->
                System.out.println("   \"" + b.getTitle() + "\" (" + b.getIsbn() + "): "
                        + (library.isIsbnValid(b) ? "valid" : "INVALID")));

        System.out.println("11. Reader email validation:");
        System.out.println("   " + ivanov.getFullName() + ": "
                + (library.isEmailValid(ivanov) ? "valid" : "invalid"));
        System.out.println("   " + petrova.getFullName() + ": "
                + (library.isEmailValid(petrova) ? "valid" : "invalid"));

        System.out.println();

        Reader limitReader = new Reader(3, "T-003", "Petr Sidorov", "+375-900-777-88-99", null);
        library.addReader(limitReader);
        library.addBook(new Book(4, "Anna Karenina", "Leo Tolstoy", "978-5-00000-004-2", 1877));
        library.addBook(new Book(5, "The Idiot", "Fyodor Dostoevsky", "978-5-00000-005-9", 1869));
        System.out.println("12. Lending limit=" + config.getMaxBooksPerReader() + ":");
        for (long id = 2; id <= 5; id++) {
            try {
                library.borrowBook(id, limitReader.getId());
                System.out.println("   borrowed " + id + ", due " + library.getBookById(id).getDueDate());
            } catch (LoanLimitExceededException e) {
                System.out.println("   stopped: " + e.getMessage());
                break;
            }
        }
        try {
            library.extendLoan(2, 0, null);
        } catch (InvalidLoanPeriodException e) {
            System.out.println("13. Invalid period rejected: " + e.getMessage());
        }
        try {
            library.extendLoan(2, 7, "wrong-key");
        } catch (AccessDeniedException e) {
            System.out.println("14. Wrong key denied: " + e.getMessage());
        }
        String secret = config.getExtensionSecret();
        if (secret == null || secret.isBlank()) {
            System.out.println("   Secret is not set; extension skipped");
        } else {
            System.out.println("   Extended, due " + library.extendLoan(2, 7, secret));
        }

        System.out.println();
        System.out.println("Metrics are served at http://localhost:" + MetricsServer.PORT + "/metrics");
        System.out.println("Commands: borrow <bookId> <readerId> | return <bookId> | quit");
        commandLoop(library);
        MetricsServer.stop();
        System.out.println("The application is stopped.");
    }

    private static void commandLoop(Library library) throws IOException {
        BufferedReader input = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        String line = input.readLine();

        while (line != null) {
            if (!line.isBlank() && !handleCommand(library, line)) {
                return;
            }
            line = input.readLine();
        }
    }

    /** @return false when the application should stop */
    private static boolean handleCommand(Library library, String line) {
        String[] parts = line.trim().split("\\s+");

        try {
            if ("borrow".equals(parts[0]) && parts.length == 3) {
                library.borrowBook(Long.parseLong(parts[1]), Long.parseLong(parts[2]));
            } else if ("return".equals(parts[0]) && parts.length == 2) {
                library.returnBook(Long.parseLong(parts[1]));
            } else if ("quit".equals(parts[0])) {
                return false;
            } else {
                System.out.println("Commands: borrow <bookId> <readerId> | return <bookId> | quit");
                return true;
            }
            System.out.println("OK");
        } catch (RuntimeException e) {
            System.out.println("Operation failed: " + e.getMessage());
        }
        return true;
    }
}
