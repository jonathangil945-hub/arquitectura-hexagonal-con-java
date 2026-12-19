package co.edu.usta.schoolsports.core.model;

import co.edu.usta.schoolsports.core.exception.DomainException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Loan of sports equipment to a student.
 * The loan moves the stock of the equipment and controls its own state:
 * ACTIVE -> RETURNED or ACTIVE -> LOST.
 */
public class Loan {

    public static final int MAX_UNITS_PER_LOAN = 5;
    public static final int MAX_LOAN_DAYS = 15;

    private Long id;
    private final Student student;
    private final Equipment equipment;
    private final int quantity;
    private final LocalDate loanDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private LoanStatus status;
    private final String lentBy;
    private String notes;

    /** Full constructor, used to rebuild a loan that already exists (persistence). */
    public Loan(Long id, Student student, Equipment equipment, int quantity, LocalDate loanDate,
                LocalDate dueDate, LocalDate returnDate, LoanStatus status, String lentBy, String notes) {
        if (student == null) throw new DomainException("El préstamo debe tener un estudiante");
        if (equipment == null) throw new DomainException("El préstamo debe tener un implemento");
        if (status == null) throw new DomainException("El préstamo debe tener un estado");
        validateQuantity(quantity);
        validateDates(loanDate, dueDate);
        if (returnDate != null && returnDate.isBefore(loanDate)) {
            throw new DomainException("La fecha de devolución no puede ser anterior a la del préstamo");
        }
        if (lentBy == null || lentBy.isBlank()) {
            throw new DomainException("Debe registrarse quién entrega el implemento");
        }
        this.id = id;
        this.student = student;
        this.equipment = equipment;
        this.quantity = quantity;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
        this.lentBy = lentBy.trim();
        this.notes = cleanNotes(notes);
    }

    /**
     * Opens a new loan. Applies the rules of the student (must be active)
     * and takes the units out of the equipment stock.
     */
    public static Loan open(Student student, Equipment equipment, int quantity,
                            LocalDate loanDate, LocalDate dueDate, String lentBy, String notes) {
        if (student == null) throw new DomainException("El préstamo debe tener un estudiante");
        if (equipment == null) throw new DomainException("El préstamo debe tener un implemento");
        validateQuantity(quantity);
        validateDates(loanDate, dueDate);
        if (lentBy == null || lentBy.isBlank()) {
            throw new DomainException("Debe registrarse quién entrega el implemento");
        }
        cleanNotes(notes);
        // all validations passed: now the rules that change other entities
        student.ensureCanBorrow();
        equipment.lend(quantity);
        return new Loan(null, student, equipment, quantity, loanDate, dueDate,
                null, LoanStatus.ACTIVE, lentBy, notes);
    }

    /** The student gives the equipment back. */
    public void giveBack(LocalDate date, String notes) {
        ensureActive();
        if (date == null || date.isBefore(loanDate)) {
            throw new DomainException("La fecha de devolución no puede ser anterior a la del préstamo");
        }
        equipment.receiveBack(quantity);
        this.returnDate = date;
        this.status = LoanStatus.RETURNED;
        appendNotes(notes);
    }

    /** The equipment was lost or damaged: it leaves the inventory. */
    public void markAsLost(LocalDate date, String notes) {
        ensureActive();
        if (notes == null || notes.isBlank()) {
            throw new DomainException("Debe describir qué pasó con el implemento perdido o dañado");
        }
        if (date == null || date.isBefore(loanDate)) {
            throw new DomainException("La fecha del reporte no puede ser anterior a la del préstamo");
        }
        equipment.writeOff(quantity);
        this.returnDate = date;
        this.status = LoanStatus.LOST;
        appendNotes(notes);
    }

    public boolean isOverdue(LocalDate today) {
        return status == LoanStatus.ACTIVE && today.isAfter(dueDate);
    }

    public long daysOverdue(LocalDate today) {
        return isOverdue(today) ? ChronoUnit.DAYS.between(dueDate, today) : 0;
    }

    // ---------- validations ----------

    private void ensureActive() {
        if (status != LoanStatus.ACTIVE) {
            throw new DomainException("El préstamo ya está cerrado (" + status.getLabel() + ")");
        }
    }

    private static void validateQuantity(int quantity) {
        if (quantity < 1 || quantity > MAX_UNITS_PER_LOAN) {
            throw new DomainException("La cantidad por préstamo debe estar entre 1 y " + MAX_UNITS_PER_LOAN);
        }
    }

    private static void validateDates(LocalDate loanDate, LocalDate dueDate) {
        if (loanDate == null || dueDate == null) {
            throw new DomainException("Las fechas de préstamo y de entrega son obligatorias");
        }
        if (dueDate.isBefore(loanDate)) {
            throw new DomainException("La fecha límite de entrega no puede ser anterior a la del préstamo");
        }
        if (ChronoUnit.DAYS.between(loanDate, dueDate) > MAX_LOAN_DAYS) {
            throw new DomainException("Un préstamo no puede durar más de " + MAX_LOAN_DAYS + " días");
        }
    }

    private static String cleanNotes(String notes) {
        if (notes == null || notes.isBlank()) return null;
        String clean = notes.trim();
        if (clean.length() > 255) {
            throw new DomainException("Las observaciones no pueden superar 255 caracteres");
        }
        return clean;
    }

    private void appendNotes(String extra) {
        if (extra == null || extra.isBlank()) return;
        this.notes = cleanNotes(this.notes == null ? extra : this.notes + " | " + extra);
    }

    // ---------- getters ----------

    public Long getId() { return id; }
    public Student getStudent() { return student; }
    public Equipment getEquipment() { return equipment; }
    public int getQuantity() { return quantity; }
    public LocalDate getLoanDate() { return loanDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public LoanStatus getStatus() { return status; }
    public String getLentBy() { return lentBy; }
    public String getNotes() { return notes; }

    public void assignId(Long id) {
        if (this.id != null) {
            throw new DomainException("El préstamo ya tiene un identificador");
        }
        this.id = id;
    }
}
