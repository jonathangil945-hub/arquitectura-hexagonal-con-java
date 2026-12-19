package co.edu.usta.schoolsports.port.in;

import co.edu.usta.schoolsports.core.model.Student;

import java.util.List;

/** Input port: use cases about students. */
public interface StudentUseCase {

    Student register(String documentNumber, String fullName, String grade, String email);

    Student update(Long id, String fullName, String grade, String email, boolean active);

    Student getById(Long id);

    List<Student> listAll();
}
