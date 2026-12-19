package co.edu.usta.schoolsports.core.model;

import co.edu.usta.schoolsports.core.exception.DomainException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoanTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 10);

    private Student student;
    private Equipment equipment;

    @BeforeEach
    void setUp() {
        student = new Student(1L, "1052400111", "Valentina Rojas", "6A", null, true);
        equipment = new Equipment(1L, "BAL-001", "Balón de fútbol", EquipmentCategory.BALL, 10, 10);
    }

    private Loan openLoan(int quantity) {
        return Loan.open(student, equipment, quantity, TODAY, TODAY.plusDays(3), "docente", null);
    }

    @Test
    @DisplayName("Abrir un préstamo lo deja ACTIVO y descuenta el inventario")
    void openLoan() {
        Loan loan = openLoan(2);
        assertEquals(LoanStatus.ACTIVE, loan.getStatus());
        assertEquals(8, equipment.getAvailableQuantity());
        assertNull(loan.getReturnDate());
    }

    @Test
    @DisplayName("No se presta a un estudiante inactivo y el inventario no cambia")
    void inactiveStudent() {
        student.update(student.getFullName(), student.getGrade(), null, false);
        assertThrows(DomainException.class, () -> openLoan(1));
        assertEquals(10, equipment.getAvailableQuantity());
    }

    @Test
    @DisplayName("Valida la cantidad por préstamo (1 a 5)")
    void validatesQuantity() {
        assertThrows(DomainException.class, () -> openLoan(0));
        assertThrows(DomainException.class, () -> openLoan(6));
        assertEquals(10, equipment.getAvailableQuantity());
    }

    @Test
    @DisplayName("La fecha límite no puede ser anterior ni superar 15 días")
    void validatesDates() {
        assertThrows(DomainException.class,
                () -> Loan.open(student, equipment, 1, TODAY, TODAY.minusDays(1), "docente", null));
        assertThrows(DomainException.class,
                () -> Loan.open(student, equipment, 1, TODAY, TODAY.plusDays(16), "docente", null));
        assertThrows(DomainException.class,
                () -> Loan.open(student, equipment, 1, TODAY, null, "docente", null));
    }

    @Test
    @DisplayName("Exige registrar quién entrega el implemento")
    void requiresLentBy() {
        assertThrows(DomainException.class,
                () -> Loan.open(student, equipment, 1, TODAY, TODAY.plusDays(1), " ", null));
    }

    @Test
    @DisplayName("Devolver cambia el estado a DEVUELTO y repone el inventario")
    void giveBack() {
        Loan loan = openLoan(2);
        loan.giveBack(TODAY.plusDays(1), "Llegó en buen estado");
        assertEquals(LoanStatus.RETURNED, loan.getStatus());
        assertEquals(TODAY.plusDays(1), loan.getReturnDate());
        assertEquals(10, equipment.getAvailableQuantity());
        assertEquals("Llegó en buen estado", loan.getNotes());
    }

    @Test
    @DisplayName("No se puede devolver dos veces un préstamo")
    void cannotReturnTwice() {
        Loan loan = openLoan(1);
        loan.giveBack(TODAY, null);
        assertThrows(DomainException.class, () -> loan.giveBack(TODAY, null));
        assertThrows(DomainException.class, () -> loan.markAsLost(TODAY, "Se perdió"));
    }

    @Test
    @DisplayName("Reportar pérdida exige descripción y descuenta del total")
    void markAsLost() {
        Loan loan = openLoan(1);
        assertThrows(DomainException.class, () -> loan.markAsLost(TODAY, "  "));
        loan.markAsLost(TODAY.plusDays(2), "Se pinchó");
        assertEquals(LoanStatus.LOST, loan.getStatus());
        assertEquals(9, equipment.getTotalQuantity());
        assertEquals(9, equipment.getAvailableQuantity());
    }

    @Test
    @DisplayName("Un préstamo activo pasada la fecha límite está vencido")
    void overdue() {
        Loan loan = openLoan(1); // due TODAY + 3
        assertFalse(loan.isOverdue(TODAY.plusDays(3)));
        assertTrue(loan.isOverdue(TODAY.plusDays(5)));
        assertEquals(2, loan.daysOverdue(TODAY.plusDays(5)));
        loan.giveBack(TODAY.plusDays(5), null);
        assertFalse(loan.isOverdue(TODAY.plusDays(10)));
        assertEquals(0, loan.daysOverdue(TODAY.plusDays(10)));
    }
}
