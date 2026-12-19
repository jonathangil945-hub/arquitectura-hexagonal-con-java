package co.edu.usta.schoolsports.adapter.in.rest.controller;

import co.edu.usta.schoolsports.adapter.in.rest.dto.RestDtoMapper;
import co.edu.usta.schoolsports.adapter.in.rest.dto.StudentRequest;
import co.edu.usta.schoolsports.core.model.Student;
import co.edu.usta.schoolsports.port.in.StudentUseCase;
import io.javalin.http.Context;

import static co.edu.usta.schoolsports.adapter.in.rest.controller.RestSupport.pathId;

/** REST endpoints for students. Talks only to the input port. */
public class StudentRestController {

    private final StudentUseCase studentUseCase;

    public StudentRestController(StudentUseCase studentUseCase) {
        this.studentUseCase = studentUseCase;
    }

    public void list(Context ctx) {
        ctx.json(studentUseCase.listAll().stream().map(RestDtoMapper::toResponse).toList());
    }

    public void get(Context ctx) {
        ctx.json(RestDtoMapper.toResponse(studentUseCase.getById(pathId(ctx))));
    }

    public void create(Context ctx) {
        StudentRequest body = ctx.bodyAsClass(StudentRequest.class);
        Student created = studentUseCase.register(body.documentNumber(), body.fullName(), body.grade(), body.email());
        ctx.status(201).json(RestDtoMapper.toResponse(created));
    }

    public void update(Context ctx) {
        StudentRequest body = ctx.bodyAsClass(StudentRequest.class);
        boolean active = body.active() == null || body.active();
        Student updated = studentUseCase.update(pathId(ctx), body.fullName(), body.grade(), body.email(), active);
        ctx.json(RestDtoMapper.toResponse(updated));
    }
}
