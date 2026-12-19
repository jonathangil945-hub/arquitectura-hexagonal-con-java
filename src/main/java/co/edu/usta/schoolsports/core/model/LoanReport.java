package co.edu.usta.schoolsports.core.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Data of the loans report. The domain prepares the data and the summary;
 * the PDF adapter only draws it.
 */
public record LoanReport(
        LocalDate from,
        LocalDate to,
        LoanStatus statusFilter,
        LocalDateTime generatedAt,
        LocalDate today,
        List<Loan> loans) {

    public LoanReport {
        loans = List.copyOf(loans);
    }

    public long countByStatus(LoanStatus status) {
        return loans.stream().filter(l -> l.getStatus() == status).count();
    }

    public long countOverdue() {
        return loans.stream().filter(l -> l.isOverdue(today)).count();
    }

    public int totalUnits() {
        return loans.stream().mapToInt(Loan::getQuantity).sum();
    }
}
