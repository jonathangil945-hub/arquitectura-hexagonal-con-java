package co.edu.usta.schoolsports.adapter.in.rest.dto;

import co.edu.usta.schoolsports.core.model.Equipment;
import co.edu.usta.schoolsports.core.model.Loan;
import co.edu.usta.schoolsports.core.model.Student;

import java.time.LocalDate;

/** Converts domain objects into the JSON responses of the REST adapter. */
public final class RestDtoMapper {

    private RestDtoMapper() {
    }

    public static StudentResponse toResponse(Student s) {
        return new StudentResponse(s.getId(), s.getDocumentNumber(), s.getFullName(),
                s.getGrade(), s.getEmail(), s.isActive());
    }

    public static EquipmentResponse toResponse(Equipment e) {
        return new EquipmentResponse(e.getId(), e.getCode(), e.getName(), e.getCategory().name(),
                e.getCategory().getLabel(), e.getTotalQuantity(), e.getAvailableQuantity(), e.getLentQuantity());
    }

    public static LoanResponse toResponse(Loan l, LocalDate today) {
        return new LoanResponse(l.getId(),
                l.getStudent().getId(), l.getStudent().getFullName(), l.getStudent().getGrade(),
                l.getEquipment().getId(), l.getEquipment().getCode(), l.getEquipment().getName(),
                l.getQuantity(), l.getLoanDate(), l.getDueDate(), l.getReturnDate(),
                l.getStatus().name(), l.isOverdue(today), l.daysOverdue(today),
                l.getLentBy(), l.getNotes());
    }
}
