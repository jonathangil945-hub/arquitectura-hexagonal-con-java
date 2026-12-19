package co.edu.usta.schoolsports.port.in;

import co.edu.usta.schoolsports.core.model.LoanStatus;

import java.time.LocalDate;

/** Input port: PDF reports. */
public interface ReportUseCase {

    /** Loans made between two dates, optionally filtered by status (null = all). */
    byte[] loansReport(LocalDate from, LocalDate to, LoanStatus status);

    /** Receipt of one loan, to print and sign. */
    byte[] loanReceipt(Long loanId);
}
