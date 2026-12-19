package co.edu.usta.schoolsports.core.model;

/**
 * Life cycle of a loan.
 * ACTIVE  -> the student still has the equipment.
 * RETURNED -> the equipment came back to the storeroom.
 * LOST    -> the equipment was lost or damaged and will not come back.
 */
public enum LoanStatus {
    ACTIVE("Activo"),
    RETURNED("Devuelto"),
    LOST("Perdido / dañado");

    private final String label;

    LoanStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
