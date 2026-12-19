package co.edu.usta.schoolsports.adapter.in.rest.dto;

import java.time.LocalDate;

public record LoanResponse(Long id,
                           Long studentId, String studentName, String studentGrade,
                           Long equipmentId, String equipmentCode, String equipmentName,
                           int quantity, LocalDate loanDate, LocalDate dueDate, LocalDate returnDate,
                           String status, boolean overdue, long daysOverdue,
                           String lentBy, String notes) {
}
