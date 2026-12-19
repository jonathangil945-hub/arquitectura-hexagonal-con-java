package co.edu.usta.schoolsports.adapter.in.rest.dto;

/** JSON body to create or update equipment. code is ignored on update. */
public record EquipmentRequest(String code, String name, String category, Integer totalQuantity) {
}
