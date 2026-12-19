package co.edu.usta.schoolsports.core.service;

import co.edu.usta.schoolsports.core.exception.DomainException;
import co.edu.usta.schoolsports.core.exception.NotFoundException;
import co.edu.usta.schoolsports.core.model.Equipment;
import co.edu.usta.schoolsports.core.model.EquipmentCategory;
import co.edu.usta.schoolsports.core.model.Loan;
import co.edu.usta.schoolsports.core.model.LoanStatus;
import co.edu.usta.schoolsports.core.model.Student;
import co.edu.usta.schoolsports.port.out.EquipmentRepositoryPort;
import co.edu.usta.schoolsports.port.out.LoanRepositoryPort;
import co.edu.usta.schoolsports.port.out.StudentRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests the loan use cases WITHOUT a database: the output ports are
 * implemented in memory. This is possible thanks to the hexagonal architecture.
 */
class LoanServiceTest {

    private static final ZoneId ZONE = ZoneId.of("America/Bogota");
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 10);

    private InMemoryStudents students;
    private InMemoryEquipment equipment;
    private InMemoryLoans loans;
    private LoanService service;

    @BeforeEach
    void setUp() {
        students = new InMemoryStudents();
        equipment = new InMemoryEquipment();
        loans = new InMemoryLoans();
        Clock clock = Clock.fixed(TODAY.atStartOfDay(ZONE).toInstant(), ZONE);
        service = new LoanService(loans, students, equipment, clock);

        students.save(Student.create("1052400111", "Valentina Rojas", "6A", null));      // id 1
        equipment.save(Equipment.create("BAL-001", "Balón de fútbol", EquipmentCategory.BALL, 10)); // id 1
    }

    @Test
    @DisplayName("Registra un préstamo con la fecha de hoy y descuenta el inventario")
    void lend() {
        Loan loan = service.lend(1L, 1L, 2, TODAY.plusDays(2), "docente", null);
        assertNotNull(loan.getId());
        assertEquals(TODAY, loan.getLoanDate());
        assertEquals(8, equipment.findById(1L).orElseThrow().getAvailableQuantity());
    }

    @Test
    @DisplayName("Falla si el estudiante o el implemento no existen")
    void notFound() {
        assertThrows(NotFoundException.class, () -> service.lend(99L, 1L, 1, TODAY.plusDays(1), "docente", null));
        assertThrows(NotFoundException.class, () -> service.lend(1L, 99L, 1, TODAY.plusDays(1), "docente", null));
    }

    @Test
    @DisplayName("Un estudiante no puede tener más de 3 préstamos activos")
    void maxActiveLoans() {
        for (int i = 0; i < LoanService.MAX_ACTIVE_LOANS; i++) {
            service.lend(1L, 1L, 1, TODAY.plusDays(1), "docente", null);
        }
        assertThrows(DomainException.class, () -> service.lend(1L, 1L, 1, TODAY.plusDays(1), "docente", null));
    }

    @Test
    @DisplayName("No se presta a quien tiene un préstamo vencido")
    void blockedByOverdueLoan() {
        Student s = students.findById(1L).orElseThrow();
        Equipment e = equipment.findById(1L).orElseThrow();
        loans.save(Loan.open(s, e, 1, TODAY.minusDays(5), TODAY.minusDays(1), "docente", null));
        assertThrows(DomainException.class, () -> service.lend(1L, 1L, 1, TODAY.plusDays(1), "docente", null));
    }

    @Test
    @DisplayName("Devolver y reportar pérdida cambian el estado del préstamo")
    void stateChanges() {
        Loan first = service.lend(1L, 1L, 1, TODAY.plusDays(1), "docente", null);
        Loan second = service.lend(1L, 1L, 1, TODAY.plusDays(1), "docente", null);

        assertEquals(LoanStatus.RETURNED, service.giveBack(first.getId(), null).getStatus());
        assertEquals(LoanStatus.LOST, service.reportLost(second.getId(), "Se rompió").getStatus());
        assertEquals(1, service.listByStatus(LoanStatus.RETURNED).size());
        assertEquals(9, equipment.findById(1L).orElseThrow().getTotalQuantity());
    }

    @Test
    @DisplayName("Lista solo los préstamos vencidos")
    void listOverdue() {
        Student s = students.findById(1L).orElseThrow();
        Equipment e = equipment.findById(1L).orElseThrow();
        loans.save(Loan.open(s, e, 1, TODAY.minusDays(5), TODAY.minusDays(1), "docente", null));
        loans.save(Loan.open(s, e, 1, TODAY, TODAY.plusDays(3), "docente", null));
        assertEquals(1, service.listOverdue().size());
    }

    // ---------------- in-memory adapters (only for tests) ----------------

    static class InMemoryStudents implements StudentRepositoryPort {
        private final Map<Long, Student> data = new HashMap<>();

        public Student save(Student s) { s.assignId((long) data.size() + 1); data.put(s.getId(), s); return s; }
        public void update(Student s) { data.put(s.getId(), s); }
        public Optional<Student> findById(Long id) { return Optional.ofNullable(data.get(id)); }
        public Optional<Student> findByDocumentNumber(String doc) {
            return data.values().stream().filter(s -> s.getDocumentNumber().equals(doc)).findFirst();
        }
        public List<Student> findAll() { return new ArrayList<>(data.values()); }
    }

    static class InMemoryEquipment implements EquipmentRepositoryPort {
        private final Map<Long, Equipment> data = new HashMap<>();

        public Equipment save(Equipment e) { e.assignId((long) data.size() + 1); data.put(e.getId(), e); return e; }
        public void update(Equipment e) { data.put(e.getId(), e); }
        public Optional<Equipment> findById(Long id) { return Optional.ofNullable(data.get(id)); }
        public Optional<Equipment> findByCode(String code) {
            return data.values().stream().filter(e -> e.getCode().equals(code)).findFirst();
        }
        public List<Equipment> findAll() { return new ArrayList<>(data.values()); }
    }

    static class InMemoryLoans implements LoanRepositoryPort {
        private final Map<Long, Loan> data = new HashMap<>();

        public Loan save(Loan l) { l.assignId((long) data.size() + 1); data.put(l.getId(), l); return l; }
        public void update(Loan l) { data.put(l.getId(), l); }
        public Optional<Loan> findById(Long id) { return Optional.ofNullable(data.get(id)); }
        public List<Loan> findAll() { return new ArrayList<>(data.values()); }
        public List<Loan> findByStatus(LoanStatus status) {
            return data.values().stream().filter(l -> l.getStatus() == status).toList();
        }
        public List<Loan> findByLoanDateBetween(LocalDate from, LocalDate to) {
            return data.values().stream()
                    .filter(l -> !l.getLoanDate().isBefore(from) && !l.getLoanDate().isAfter(to)).toList();
        }
        public int countActiveByStudent(Long studentId) {
            return (int) data.values().stream()
                    .filter(l -> l.getStatus() == LoanStatus.ACTIVE && l.getStudent().getId().equals(studentId)).count();
        }
    }
}
