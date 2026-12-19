package co.edu.usta.schoolsports.adapter.in.rest.dto;

public record EquipmentResponse(Long id, String code, String name, String category, String categoryLabel,
                                int totalQuantity, int availableQuantity, int lentQuantity) {
}
