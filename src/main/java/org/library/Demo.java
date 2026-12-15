package org.library;

import org.library.config.ApplicationConfig;
import org.library.exception.ConfigurationException;
import org.library.exception.LoanLimitExceededException;
import org.library.model.Book;
import org.library.model.Reader;
import org.library.repository.BookRepositoryImpl;
import org.library.repository.ReaderRepositoryImpl;
import org.library.service.Library;

import java.time.LocalDate;

/** Non-interactive smoke-test scenario used after deployment. */
public final class Demo {

    private Demo() {
    }

    public static void main(String[] args) {
        ApplicationConfig config;
        try {
            config = ApplicationConfig.load();
        } catch (ConfigurationException e) {
            System.err.println("Configuration error: " + e.getMessage());
            System.exit(1);
            return;
        }
        System.exit(verify(config));
    }

    public static int verify(ApplicationConfig config) {
        try {
            Library library = new Library(new BookRepositoryImpl(), new ReaderRepositoryImpl(), config);
            Reader reader = new Reader(1, "T-001", "Ivan Ivanov", "+375-900-111-22-33", "ivanov@mail.ru");
            library.addReader(reader);

            int totalBooks = config.getMaxBooksPerReader() + 1;
            for (int id = 1; id <= totalBooks; id++) {
                library.addBook(new Book(id, "Book " + id, "Author", "978-5-00000-001-1", 2000));
            }

            System.out.println("environment=" + config.getEnvironment());
            System.out.println("max.books.per.reader=" + config.getMaxBooksPerReader());
            System.out.println("loan.period.days=" + config.getLoanPeriodDays());
            System.out.println("available books=" + library.getAvailableBooks().size());

            for (int id = 1; id <= config.getMaxBooksPerReader(); id++) {
                library.borrowBook(id, reader.getId());
            }

            LocalDate expectedDueDate = LocalDate.now().plusDays(config.getLoanPeriodDays());
            Book borrowed = library.getBookById(1);
            if (!expectedDueDate.equals(borrowed.getDueDate())) {
                System.err.println("Unexpected due date: " + borrowed.getDueDate()
                        + ", expected " + expectedDueDate);
                return 1;
            }

            try {
                library.borrowBook(totalBooks, reader.getId());
                System.err.println("Loan limit was not enforced");
                return 1;
            } catch (LoanLimitExceededException e) {
                System.out.println("Loan limit enforced: " + e.getMessage());
            }

            System.out.println("borrowed books=" + library.getBorrowedBooks().size());
            System.out.println("available books after borrowing=" + library.getAvailableBooks().size());
            System.out.println("SMOKE TEST PASSED");
            return 0;
        } catch (RuntimeException e) {
            System.err.println("Smoke test failed: " + e.getMessage());
            return 1;
        }
    }
}
