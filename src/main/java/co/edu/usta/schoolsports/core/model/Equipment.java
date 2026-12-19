package co.edu.usta.schoolsports.core.model;

import co.edu.usta.schoolsports.core.exception.DomainException;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Sports equipment item kept in the school storeroom.
 * It controls its own stock: total units and units available to lend.
 */
public class Equipment {

    /** Code like BAL-001, RAQ-012 (3 letters, dash, 3 digits). */
    private static final Pattern CODE_PATTERN = Pattern.compile("^[A-Z]{3}-\\d{3}$");
    private static final int MAX_UNITS = 500;

    private Long id;
    private String code;
    private String name;
    private EquipmentCategory category;
    private int totalQuantity;
    private int availableQuantity;

    public Equipment(Long id, String code, String name, EquipmentCategory category,
                     int totalQuantity, int availableQuantity) {
        this.id = id;
        this.code = validateCode(code);
        this.name = validateName(name);
        this.category = validateCategory(category);
        validateQuantities(totalQuantity, availableQuantity);
        this.totalQuantity = totalQuantity;
        this.availableQuantity = availableQuantity;
    }

    /** Factory for new equipment: every unit starts available. */
    public static Equipment create(String code, String name, EquipmentCategory category, int totalQuantity) {
        return new Equipment(null, code, name, category, totalQuantity, totalQuantity);
    }

    /**
     * Updates name, category and total units. The units currently on loan
     * are kept, so the new total cannot be smaller than the lent units.
     */
    public void update(String name, EquipmentCategory category, int newTotalQuantity) {
        int lent = getLentQuantity();
        if (newTotalQuantity < lent) {
            throw new DomainException("No puede dejar " + newTotalQuantity
                    + " unidades: hay " + lent + " prestadas en este momento");
        }
        String validName = validateName(name);
        EquipmentCategory validCategory = validateCategory(category);
        validateQuantities(newTotalQuantity, newTotalQuantity - lent);
        this.name = validName;
        this.category = validCategory;
        this.totalQuantity = newTotalQuantity;
        this.availableQuantity = newTotalQuantity - lent;
    }

    /** Takes units out of the storeroom for a loan. */
    public void lend(int quantity) {
        if (quantity <= 0) {
            throw new DomainException("La cantidad a prestar debe ser mayor que cero");
        }
        if (quantity > availableQuantity) {
            throw new DomainException("No hay suficientes unidades de " + name
                    + ": disponibles " + availableQuantity + ", solicitadas " + quantity);
        }
        availableQuantity -= quantity;
    }

    /** Units come back to the storeroom. */
    public void receiveBack(int quantity) {
        if (quantity <= 0 || availableQuantity + quantity > totalQuantity) {
            throw new DomainException("La devolución de " + quantity + " unidades de " + name + " no es válida");
        }
        availableQuantity += quantity;
    }

    /** Units were lost or damaged: they leave the inventory for good. */
    public void writeOff(int quantity) {
        if (quantity <= 0 || quantity > getLentQuantity()) {
            throw new DomainException("No se pueden dar de baja " + quantity + " unidades de " + name);
        }
        totalQuantity -= quantity;
    }

    public int getLentQuantity() {
        return totalQuantity - availableQuantity;
    }

    public boolean isAvailable() {
        return availableQuantity > 0;
    }

    // ---------- validations ----------

    private static String validateCode(String value) {
        String clean = value == null ? "" : value.trim().toUpperCase();
        if (!CODE_PATTERN.matcher(clean).matches()) {
            throw new DomainException("El código debe tener el formato AAA-000 (ej: BAL-001)");
        }
        return clean;
    }

    private static String validateName(String value) {
        String clean = value == null ? "" : value.trim();
        if (clean.length() < 3 || clean.length() > 80) {
            throw new DomainException("El nombre del implemento debe tener entre 3 y 80 caracteres");
        }
        return clean;
    }

    private static EquipmentCategory validateCategory(EquipmentCategory value) {
        if (value == null) {
            throw new DomainException("La categoría es obligatoria");
        }
        return value;
    }

    private static void validateQuantities(int total, int available) {
        if (total < 0 || total > MAX_UNITS) {
            throw new DomainException("La cantidad total debe estar entre 0 y " + MAX_UNITS);
        }
        if (available < 0 || available > total) {
            throw new DomainException("Las unidades disponibles deben estar entre 0 y el total");
        }
    }

    // ---------- getters ----------

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public EquipmentCategory getCategory() { return category; }
    public int getTotalQuantity() { return totalQuantity; }
    public int getAvailableQuantity() { return availableQuantity; }

    public void assignId(Long id) {
        if (this.id != null) {
            throw new DomainException("El implemento ya tiene un identificador");
        }
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Equipment other)) return false;
        return Objects.equals(code, other.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }
}
