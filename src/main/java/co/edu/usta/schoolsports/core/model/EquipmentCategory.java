package co.edu.usta.schoolsports.core.model;

/**
 * Category of a sports equipment item. The label is the text shown to users.
 */
public enum EquipmentCategory {
    BALL("Balones"),
    RACKET("Raquetas y bates"),
    NET("Mallas y redes"),
    PROTECTION("Protección"),
    TRAINING("Entrenamiento (conos, lazos, aros)"),
    OTHER("Otros");

    private final String label;

    EquipmentCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
