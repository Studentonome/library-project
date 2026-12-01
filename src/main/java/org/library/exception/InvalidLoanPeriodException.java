package org.library.exception;

public class InvalidLoanPeriodException extends RuntimeException {

    public InvalidLoanPeriodException(int days) {
        super("Loan period must be positive, but was " + days + " days");
    }
}
