package co.edu.usta.schoolsports.core.model;

import co.edu.usta.schoolsports.core.exception.DomainException;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Student of the school who can borrow sports equipment.
 * Pure domain class: no framework annotations.
 */
public class Student {

    /** Colombian identity document: only digits, 6 to 12 characters. */
    private static final Pattern DOCUMENT_PATTERN = Pattern.compile("^\\d{6,12}$");
    /** Grade (1 to 11) followed by the group letter, e.g. 6A, 10B, 11C. */
    private static final Pattern GRADE_PATTERN = Pattern.compile("^([1-9]|1[01])[A-Z]$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private Long id;
    private String documentNumber;
    private String fullName;
    private String grade;
    private String email;
    private boolean active;

    public Student(Long id, String documentNumber, String fullName, String grade, String email, boolean active) {
        this.id = id;
        this.documentNumber = validateDocument(documentNumber);
        this.fullName = validateName(fullName);
        this.grade = validateGrade(grade);
        this.email = validateEmail(email);
        this.active = active;
    }

    /** Factory for a new student (no id yet, active by default). */
    public static Student create(String documentNumber, String fullName, String grade, String email) {
        return new Student(null, documentNumber, fullName, grade, email, true);
    }

    /** Updates the editable data, applying the same validations. */
    public void update(String fullName, String grade, String email, boolean active) {
        this.fullName = validateName(fullName);
        this.grade = validateGrade(grade);
        this.email = validateEmail(email);
        this.active = active;
    }

    /** Business rule: an inactive (withdrawn) student cannot borrow equipment. */
    public void ensureCanBorrow() {
        if (!active) {
            throw new DomainException("El estudiante " + fullName + " está inactivo y no puede recibir préstamos");
        }
    }

    // ---------- validations ----------

    private static String validateDocument(String value) {
        String clean = value == null ? "" : value.trim();
        if (!DOCUMENT_PATTERN.matcher(clean).matches()) {
            throw new DomainException("El documento debe tener entre 6 y 12 dígitos numéricos");
        }
        return clean;
    }

    private static String validateName(String value) {
        String clean = value == null ? "" : value.trim().replaceAll("\\s+", " ");
        if (clean.length() < 3 || clean.length() > 100) {
            throw new DomainException("El nombre debe tener entre 3 y 100 caracteres");
        }
        return clean;
    }

    private static String validateGrade(String value) {
        String clean = value == null ? "" : value.trim().toUpperCase();
        if (!GRADE_PATTERN.matcher(clean).matches()) {
            throw new DomainException("El grado debe ser de 1 a 11 seguido de la letra del grupo (ej: 6A, 10B)");
        }
        return clean;
    }

    private static String validateEmail(String value) {
        if (value == null || value.isBlank()) {
            return null; // email is optional (many students do not have one)
        }
        String clean = value.trim().toLowerCase();
        if (!EMAIL_PATTERN.matcher(clean).matches()) {
            throw new DomainException("El correo electrónico no es válido");
        }
        return clean;
    }

    // ---------- getters ----------

    public Long getId() { return id; }
    public String getDocumentNumber() { return documentNumber; }
    public String getFullName() { return fullName; }
    public String getGrade() { return grade; }
    public String getEmail() { return email; }
    public boolean isActive() { return active; }

    /** Used only by the persistence adapter after inserting. */
    public void assignId(Long id) {
        if (this.id != null) {
            throw new DomainException("El estudiante ya tiene un identificador");
        }
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student other)) return false;
        return Objects.equals(documentNumber, other.documentNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(documentNumber);
    }
}
