package co.edu.usta.schoolsports.core.service;

import co.edu.usta.schoolsports.core.exception.DomainException;
import co.edu.usta.schoolsports.core.exception.NotFoundException;
import co.edu.usta.schoolsports.core.model.Student;
import co.edu.usta.schoolsports.port.in.StudentUseCase;
import co.edu.usta.schoolsports.port.out.StudentRepositoryPort;

import java.util.List;

/** Implements the student use cases. Depends only on ports (interfaces). */
public class StudentService implements StudentUseCase {

    private final StudentRepositoryPort studentRepository;

    public StudentService(StudentRepositoryPort studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public Student register(String documentNumber, String fullName, String grade, String email) {
        Student student = Student.create(documentNumber, fullName, grade, email);
        if (studentRepository.findByDocumentNumber(student.getDocumentNumber()).isPresent()) {
            throw new DomainException("Ya existe un estudiante con el documento " + student.getDocumentNumber());
        }
        return studentRepository.save(student);
    }

    @Override
    public Student update(Long id, String fullName, String grade, String email, boolean active) {
        Student student = getById(id);
        student.update(fullName, grade, email, active);
        studentRepository.update(student);
        return student;
    }

    @Override
    public Student getById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("No existe el estudiante con id " + id));
    }

    @Override
    public List<Student> listAll() {
        return studentRepository.findAll();
    }
}
