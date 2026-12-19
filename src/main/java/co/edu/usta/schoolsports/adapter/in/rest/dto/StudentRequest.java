package co.edu.usta.schoolsports.adapter.in.rest.dto;

/** JSON body to create or update a student. documentNumber is ignored on update. */
public record StudentRequest(String documentNumber, String fullName, String grade, String email, Boolean active) {
}
