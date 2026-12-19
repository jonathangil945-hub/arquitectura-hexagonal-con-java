package co.edu.usta.schoolsports.adapter.in.rest.dto;

import java.time.LocalDate;

/** JSON body to open a loan. Dates use the ISO format yyyy-MM-dd. */
public record LoanRequest(Long studentId, Long equipmentId, Integer quantity,
                          LocalDate dueDate, String lentBy, String notes) {
}
