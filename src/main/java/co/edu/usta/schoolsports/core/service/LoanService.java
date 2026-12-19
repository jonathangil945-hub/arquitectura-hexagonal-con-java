package co.edu.usta.schoolsports.core.service;

import co.edu.usta.schoolsports.core.exception.DomainException;
import co.edu.usta.schoolsports.core.exception.NotFoundException;
import co.edu.usta.schoolsports.core.model.Equipment;
import co.edu.usta.schoolsports.core.model.Loan;
import co.edu.usta.schoolsports.core.model.LoanStatus;
import co.edu.usta.schoolsports.core.model.Student;
import co.edu.usta.schoolsports.port.in.LoanUseCase;
import co.edu.usta.schoolsports.port.out.EquipmentRepositoryPort;
import co.edu.usta.schoolsports.port.out.LoanRepositoryPort;
import co.edu.usta.schoolsports.port.out.StudentRepositoryPort;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Implements the loan use cases.
 * Rules handled here (they need data from the repositories):
 *  - a student cannot have more than MAX_ACTIVE_LOANS active loans;
 *  - a student with an overdue loan cannot borrow again until returning it.
 * Rules inside the entities: stock, dates, quantities and states.
 */
public class

LoanService implements LoanUseCase {

    public static final int MAX_ACTIVE_LOANS = 3;

    private final LoanRepositoryPort loanRepository;
    private final StudentRepositoryPort studentRepository;
    private final EquipmentRepositoryPort equipmentRepository;
    private final Clock clock;

    public LoanService(LoanRepositoryPort loanRepository, StudentRepositoryPort studentRepository,
                       EquipmentRepositoryPort equipmentRepository, Clock clock) {
        this.loanRepository = loanRepository;
        this.studentRepository = studentRepository;
        this.equipmentRepository = equipmentRepository;
        this.clock = clock;
    }

    @Override
    public Loan lend(Long studentId, Long equipmentId, int quantity, LocalDate dueDate, String lentBy, String notes) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("No existe el estudiante con id " + studentId));
        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new NotFoundException("No existe el implemento con id " + equipmentId));

        if (loanRepository.countActiveByStudent(studentId) >= MAX_ACTIVE_LOANS) {
            throw new DomainException(student.getFullName() + " ya tiene " + MAX_ACTIVE_LOANS
                    + " préstamos activos. Debe devolver algo antes de pedir otro implemento");
        }
        boolean hasOverdue = loanRepository.findByStatus(LoanStatus.ACTIVE).stream()
                .anyMatch(l -> l.getStudent().getId().equals(studentId) && l.isOverdue(today()));
        if (hasOverdue) {
            throw new DomainException(student.getFullName()
                    + " tiene un préstamo vencido. Debe devolverlo antes de pedir otro implemento");
        }

        Loan loan = Loan.open(student, equipment, quantity, today(), dueDate, lentBy, notes);
        return loanRepository.save(loan);
    }

    @Override
    public Loan giveBack(Long loanId, String notes) {
        Loan loan = getById(loanId);
        loan.giveBack(today(), notes);
        loanRepository.update(loan);
        return loan;
    }

    @Override
    public Loan reportLost(Long loanId, String notes) {
        Loan loan = getById(loanId);
        loan.markAsLost(today(), notes);
        loanRepository.update(loan);
        return loan;
    }

    @Override
    public Loan getById(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("No existe el préstamo con id " + id));
    }

    @Override
    public List<Loan> listAll() {
        return loanRepository.findAll();
    }

    @Override
    public List<Loan> listByStatus(LoanStatus status) {
        return loanRepository.findByStatus(status);
    }

    @Override
    public List<Loan> listOverdue() {
        LocalDate today = today();
        return loanRepository.findByStatus(LoanStatus.ACTIVE).stream()
                .filter(l -> l.isOverdue(today))
                .toList();
    }

    @Override
    public LocalDate today() {
        return LocalDate.now(clock);
    }
}
