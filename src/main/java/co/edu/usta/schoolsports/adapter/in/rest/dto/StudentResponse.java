package co.edu.usta.schoolsports.adapter.in.rest.dto;

public record StudentResponse(Long id, String documentNumber, String fullName, String grade,
                              String email, boolean active) {
}
