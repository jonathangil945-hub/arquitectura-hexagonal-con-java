package co.edu.usta.schoolsports.core.model;

import co.edu.usta.schoolsports.core.exception.DomainException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentTest {

    private Student validStudent() {
        return Student.create("1052400111", "Valentina Rojas", "6A", "valentina@colegio.edu.co");
    }

    @Test
    @DisplayName("Crea un estudiante válido, activo y con los datos normalizados")
    void createsValidStudent() {
        Student s = Student.create(" 1052400111 ", "  Valentina   Rojas ", "6a", "VALENTINA@Colegio.edu.co");
        assertEquals("1052400111", s.getDocumentNumber());
        assertEquals("Valentina Rojas", s.getFullName());
        assertEquals("6A", s.getGrade());
        assertEquals("valentina@colegio.edu.co", s.getEmail());
        assertTrue(s.isActive());
        assertNull(s.getId());
    }

    @Test
    @DisplayName("El correo es opcional")
    void emailIsOptional() {
        Student s = Student.create("1052400111", "Valentina Rojas", "6A", "  ");
        assertNull(s.getEmail());
    }

    @Test
    @DisplayName("Rechaza documentos con letras o con longitud inválida")
    void rejectsInvalidDocument() {
        assertThrows(DomainException.class, () -> Student.create("ABC123", "Valentina Rojas", "6A", null));
        assertThrows(DomainException.class, () -> Student.create("12345", "Valentina Rojas", "6A", null));
        assertThrows(DomainException.class, () -> Student.create("1234567890123", "Valentina Rojas", "6A", null));
        assertThrows(DomainException.class, () -> Student.create(null, "Valentina Rojas", "6A", null));
    }

    @Test
    @DisplayName("Rechaza nombres vacíos o demasiado cortos")
    void rejectsInvalidName() {
        assertThrows(DomainException.class, () -> Student.create("1052400111", "", "6A", null));
        assertThrows(DomainException.class, () -> Student.create("1052400111", "Al", "6A", null));
        assertThrows(DomainException.class, () -> Student.create("1052400111", null, "6A", null));
    }

    @Test
    @DisplayName("El grado debe ir de 1 a 11 con letra de grupo")
    void validatesGrade() {
        assertDoesNotThrow(() -> Student.create("1052400111", "Valentina Rojas", "1A", null));
        assertDoesNotThrow(() -> Student.create("1052400111", "Valentina Rojas", "11C", null));
        assertThrows(DomainException.class, () -> Student.create("1052400111", "Valentina Rojas", "12A", null));
        assertThrows(DomainException.class, () -> Student.create("1052400111", "Valentina Rojas", "0A", null));
        assertThrows(DomainException.class, () -> Student.create("1052400111", "Valentina Rojas", "6", null));
        assertThrows(DomainException.class, () -> Student.create("1052400111", "Valentina Rojas", "sexto", null));
    }

    @Test
    @DisplayName("Rechaza correos mal escritos")
    void rejectsInvalidEmail() {
        assertThrows(DomainException.class, () -> Student.create("1052400111", "Valentina Rojas", "6A", "valentina@"));
        assertThrows(DomainException.class, () -> Student.create("1052400111", "Valentina Rojas", "6A", "valentina.colegio.edu"));
    }

    @Test
    @DisplayName("Actualiza los datos y aplica las mismas validaciones")
    void updatesData() {
        Student s = validStudent();
        s.update("Valentina Rojas Pérez", "7B", null, false);
        assertEquals("Valentina Rojas Pérez", s.getFullName());
        assertEquals("7B", s.getGrade());
        assertFalse(s.isActive());
        assertThrows(DomainException.class, () -> s.update("Valentina", "20Z", null, true));
    }

    @Test
    @DisplayName("Un estudiante inactivo no puede pedir préstamos")
    void inactiveStudentCannotBorrow() {
        Student s = validStudent();
        assertDoesNotThrow(s::ensureCanBorrow);
        s.update(s.getFullName(), s.getGrade(), s.getEmail(), false);
        assertThrows(DomainException.class, s::ensureCanBorrow);
    }

    @Test
    @DisplayName("El id solo se puede asignar una vez")
    void idAssignedOnce() {
        Student s = validStudent();
        s.assignId(5L);
        assertEquals(5L, s.getId());
        assertThrows(DomainException.class, () -> s.assignId(6L));
    }
}
