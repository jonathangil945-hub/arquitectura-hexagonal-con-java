package co.edu.usta.schoolsports.core.service;

import co.edu.usta.schoolsports.core.exception.DomainException;
import co.edu.usta.schoolsports.core.exception.NotFoundException;
import co.edu.usta.schoolsports.core.model.Loan;
import co.edu.usta.schoolsports.core.model.LoanReport;
import co.edu.usta.schoolsports.core.model.LoanStatus;
import co.edu.usta.schoolsports.port.in.ReportUseCase;
import co.edu.usta.schoolsports.port.out.LoanRepositoryPort;
import co.edu.usta.schoolsports.port.out.ReportGeneratorPort;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

/** Implements the report use cases: gathers the data and delegates the drawing to the output port. */
public class ReportService implements ReportUseCase {

    private static final int MAX_RANGE_DAYS = 366;

    private final LoanRepositoryPort loanRepository;
    private final ReportGeneratorPort reportGenerator;
    private final Clock clock;

    public ReportService(LoanRepositoryPort loanRepository, ReportGeneratorPort reportGenerator, Clock clock) {
        this.loanRepository = loanRepository;
        this.reportGenerator = reportGenerator;
        this.clock = clock;
    }

    @Override
    public byte[] loansReport(LocalDate from, LocalDate to, LoanStatus status) {
        if (from == null || to == null) {
            throw new DomainException("Debe indicar la fecha inicial y la final del reporte");
        }
        if (to.isBefore(from)) {
            throw new DomainException("La fecha final no puede ser anterior a la inicial");
        }
        if (ChronoUnit.DAYS.between(from, to) > MAX_RANGE_DAYS) {
            throw new DomainException("El rango del reporte no puede superar un año");
        }
        List<Loan> loans = loanRepository.findByLoanDateBetween(from, to).stream()
                .filter(l -> status == null || l.getStatus() == status)
                .sorted(Comparator.comparing(Loan::getLoanDate).thenComparing(Loan::getId))
                .toList();
        LoanReport report = new LoanReport(from, to, status,
                LocalDateTime.now(clock), LocalDate.now(clock), loans);
        return reportGenerator.generateLoansReport(report);
    }

    @Override
    public byte[] loanReceipt(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new NotFoundException("No existe el préstamo con id " + loanId));
        return reportGenerator.generateLoanReceipt(loan, LocalDate.now(clock));
    }
}
