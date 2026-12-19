package co.edu.usta.schoolsports.adapter.in.rest.controller;

import co.edu.usta.schoolsports.adapter.in.rest.dto.EquipmentRequest;
import co.edu.usta.schoolsports.adapter.in.rest.dto.RestDtoMapper;
import co.edu.usta.schoolsports.core.exception.DomainException;
import co.edu.usta.schoolsports.core.model.Equipment;
import co.edu.usta.schoolsports.core.model.EquipmentCategory;
import co.edu.usta.schoolsports.port.in.EquipmentUseCase;
import io.javalin.http.Context;

import static co.edu.usta.schoolsports.adapter.in.rest.controller.RestSupport.pathId;
import static co.edu.usta.schoolsports.adapter.in.rest.controller.RestSupport.required;

/** REST endpoints for the equipment inventory. */
public class EquipmentRestController {

    private final EquipmentUseCase equipmentUseCase;

    public EquipmentRestController(EquipmentUseCase equipmentUseCase) {
        this.equipmentUseCase = equipmentUseCase;
    }

    public void list(Context ctx) {
        ctx.json(equipmentUseCase.listAll().stream().map(RestDtoMapper::toResponse).toList());
    }

    public void get(Context ctx) {
        ctx.json(RestDtoMapper.toResponse(equipmentUseCase.getById(pathId(ctx))));
    }

    public void create(Context ctx) {
        EquipmentRequest body = ctx.bodyAsClass(EquipmentRequest.class);
        Equipment created = equipmentUseCase.register(body.code(), body.name(),
                parseCategory(body.category()), required(body.totalQuantity(), "totalQuantity"));
        ctx.status(201).json(RestDtoMapper.toResponse(created));
    }

    public void update(Context ctx) {
        EquipmentRequest body = ctx.bodyAsClass(EquipmentRequest.class);
        Equipment updated = equipmentUseCase.update(pathId(ctx), body.name(),
                parseCategory(body.category()), required(body.totalQuantity(), "totalQuantity"));
        ctx.json(RestDtoMapper.toResponse(updated));
    }

    private static EquipmentCategory parseCategory(String value) {
        try {
            return EquipmentCategory.valueOf(required(value, "category").trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new DomainException("Categoría no válida. Use una de: BALL, RACKET, NET, PROTECTION, TRAINING, OTHER");
        }
    }
}
