package co.edu.usta.schoolsports.core.service;

import co.edu.usta.schoolsports.core.exception.DomainException;
import co.edu.usta.schoolsports.core.exception.NotFoundException;
import co.edu.usta.schoolsports.core.model.Equipment;
import co.edu.usta.schoolsports.core.model.EquipmentCategory;
import co.edu.usta.schoolsports.port.in.EquipmentUseCase;
import co.edu.usta.schoolsports.port.out.EquipmentRepositoryPort;

import java.util.List;

/** Implements the equipment (inventory) use cases. */
public class EquipmentService implements EquipmentUseCase {

    private final EquipmentRepositoryPort equipmentRepository;

    public EquipmentService(EquipmentRepositoryPort equipmentRepository) {
        this.equipmentRepository = equipmentRepository;
    }

    @Override
    public Equipment register(String code, String name, EquipmentCategory category, int totalQuantity) {
        Equipment equipment = Equipment.create(code, name, category, totalQuantity);
        if (equipmentRepository.findByCode(equipment.getCode()).isPresent()) {
            throw new DomainException("Ya existe un implemento con el código " + equipment.getCode());
        }
        return equipmentRepository.save(equipment);
    }

    @Override
    public Equipment update(Long id, String name, EquipmentCategory category, int totalQuantity) {
        Equipment equipment = getById(id);
        equipment.update(name, category, totalQuantity);
        equipmentRepository.update(equipment);
        return equipment;
    }

    @Override
    public Equipment getById(Long id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("No existe el implemento con id " + id));
    }

    @Override
    public List<Equipment> listAll() {
        return equipmentRepository.findAll();
    }
}
