package org.library.exception;

public class LoanLimitExceededException extends RuntimeException {

    public LoanLimitExceededException(long readerId, int maxBooks) {
        super("Reader with id=" + readerId + " already holds the maximum number of books: " + maxBooks);
    }
}
