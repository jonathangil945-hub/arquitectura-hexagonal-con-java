package co.edu.usta.schoolsports.adapter.in.web.form;

import co.edu.usta.schoolsports.core.model.Student;

/** Data of the student HTML form. Validation lives in the domain. */
public class StudentForm {

    private String documentNumber;
    private String fullName;
    private String grade;
    private String email;
    private boolean active = true;

    public static StudentForm from(Student s) {
        StudentForm f = new StudentForm();
        f.documentNumber = s.getDocumentNumber();
        f.fullName = s.getFullName();
        f.grade = s.getGrade();
        f.email = s.getEmail();
        f.active = s.isActive();
        return f;
    }

    public String getDocumentNumber() { return documentNumber; }
    public void setDocumentNumber(String documentNumber) { this.documentNumber = documentNumber; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
