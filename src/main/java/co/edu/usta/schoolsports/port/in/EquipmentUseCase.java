package co.edu.usta.schoolsports.port.in;

import co.edu.usta.schoolsports.core.model.Equipment;
import co.edu.usta.schoolsports.core.model.EquipmentCategory;

import java.util.List;

/** Input port: use cases about the sports equipment inventory. */
public interface EquipmentUseCase {

    Equipment register(String code, String name, EquipmentCategory category, int totalQuantity);

    Equipment update(Long id, String name, EquipmentCategory category, int totalQuantity);

    Equipment getById(Long id);

    List<Equipment> listAll();
}
