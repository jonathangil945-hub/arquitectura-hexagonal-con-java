package co.edu.usta.schoolsports.core.model;

import co.edu.usta.schoolsports.core.exception.DomainException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EquipmentTest {

    private Equipment balls() {
        return Equipment.create("BAL-001", "Balón de fútbol", EquipmentCategory.BALL, 10);
    }

    @Test
    @DisplayName("Un implemento nuevo tiene todas sus unidades disponibles")
    void newEquipmentFullyAvailable() {
        Equipment e = Equipment.create("bal-001", " Balón de fútbol ", EquipmentCategory.BALL, 10);
        assertEquals("BAL-001", e.getCode());
        assertEquals("Balón de fútbol", e.getName());
        assertEquals(10, e.getTotalQuantity());
        assertEquals(10, e.getAvailableQuantity());
        assertEquals(0, e.getLentQuantity());
        assertTrue(e.isAvailable());
    }

    @Test
    @DisplayName("Valida el formato del código AAA-000")
    void validatesCode() {
        assertThrows(DomainException.class, () -> Equipment.create("BAL1", "Balón", EquipmentCategory.BALL, 1));
        assertThrows(DomainException.class, () -> Equipment.create("BA-001", "Balón", EquipmentCategory.BALL, 1));
        assertThrows(DomainException.class, () -> Equipment.create(null, "Balón", EquipmentCategory.BALL, 1));
    }

    @Test
    @DisplayName("Valida nombre, categoría y cantidades")
    void validatesOtherFields() {
        assertThrows(DomainException.class, () -> Equipment.create("BAL-001", "Ba", EquipmentCategory.BALL, 1));
        assertThrows(DomainException.class, () -> Equipment.create("BAL-001", "Balón", null, 1));
        assertThrows(DomainException.class, () -> Equipment.create("BAL-001", "Balón", EquipmentCategory.BALL, -1));
        assertThrows(DomainException.class, () -> Equipment.create("BAL-001", "Balón", EquipmentCategory.BALL, 501));
        assertThrows(DomainException.class,
                () -> new Equipment(1L, "BAL-001", "Balón", EquipmentCategory.BALL, 5, 6));
    }

    @Test
    @DisplayName("Prestar descuenta unidades disponibles")
    void lendReducesAvailability() {
        Equipment e = balls();
        e.lend(3);
        assertEquals(7, e.getAvailableQuantity());
        assertEquals(3, e.getLentQuantity());
    }

    @Test
    @DisplayName("No se puede prestar más de lo disponible ni cantidades no positivas")
    void cannotLendMoreThanAvailable() {
        Equipment e = balls();
        e.lend(10);
        assertFalse(e.isAvailable());
        assertThrows(DomainException.class, () -> e.lend(1));
        assertThrows(DomainException.class, () -> balls().lend(0));
    }

    @Test
    @DisplayName("Recibir de vuelta suma unidades, sin pasar del total")
    void receiveBack() {
        Equipment e = balls();
        e.lend(4);
        e.receiveBack(4);
        assertEquals(10, e.getAvailableQuantity());
        assertThrows(DomainException.class, () -> e.receiveBack(1));
    }

    @Test
    @DisplayName("Dar de baja descuenta del total las unidades prestadas")
    void writeOff() {
        Equipment e = balls();
        e.lend(2);
        e.writeOff(1);
        assertEquals(9, e.getTotalQuantity());
        assertEquals(8, e.getAvailableQuantity());
        assertEquals(1, e.getLentQuantity());
        assertThrows(DomainException.class, () -> e.writeOff(2));
    }

    @Test
    @DisplayName("Al editar el total se conservan las unidades prestadas")
    void updateKeepsLentUnits() {
        Equipment e = balls();
        e.lend(3);
        e.update("Balón de fútbol N.º 5", EquipmentCategory.BALL, 15);
        assertEquals(15, e.getTotalQuantity());
        assertEquals(12, e.getAvailableQuantity());
        assertThrows(DomainException.class, () -> e.update("Balón", EquipmentCategory.BALL, 2));
    }
}
