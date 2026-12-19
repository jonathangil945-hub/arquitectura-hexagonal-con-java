package co.edu.usta.schoolsports.port.in;

import co.edu.usta.schoolsports.core.model.Loan;
import co.edu.usta.schoolsports.core.model.LoanStatus;

import java.time.LocalDate;
import java.util.List;

/** Input port: use cases about loans (create, list and change state). */
public interface LoanUseCase {

    /** Opens a loan today. lentBy is the user (teacher) who hands over the equipment. */
    Loan lend(Long studentId, Long equipmentId, int quantity, LocalDate dueDate, String lentBy, String notes);

    /** Changes the state ACTIVE -> RETURNED. */
    Loan giveBack(Long loanId, String notes);

    /** Changes the state ACTIVE -> LOST. */
    Loan reportLost(Long loanId, String notes);

    Loan getById(Long id);

    List<Loan> listAll();

    List<Loan> listByStatus(LoanStatus status);

    /** Active loans whose due date already passed. */
    List<Loan> listOverdue();

    /** Today's date according to the system clock (used by the views). */
    LocalDate today();
}
