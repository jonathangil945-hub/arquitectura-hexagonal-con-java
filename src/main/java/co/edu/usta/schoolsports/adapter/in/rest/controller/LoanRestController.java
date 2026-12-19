package co.edu.usta.schoolsports.adapter.in.rest.controller;

import co.edu.usta.schoolsports.adapter.in.rest.dto.LoanActionRequest;
import co.edu.usta.schoolsports.adapter.in.rest.dto.LoanRequest;
import co.edu.usta.schoolsports.adapter.in.rest.dto.LoanResponse;
import co.edu.usta.schoolsports.adapter.in.rest.dto.RestDtoMapper;
import co.edu.usta.schoolsports.core.exception.DomainException;
import co.edu.usta.schoolsports.core.model.Loan;
import co.edu.usta.schoolsports.core.model.LoanStatus;
import co.edu.usta.schoolsports.port.in.LoanUseCase;
import io.javalin.http.Context;

import java.time.LocalDate;
import java.util.List;

import static co.edu.usta.schoolsports.adapter.in.rest.controller.RestSupport.pathId;
import static co.edu.usta.schoolsports.adapter.in.rest.controller.RestSupport.required;

/** REST endpoints for loans: create, list and change state. */
public class LoanRestController {

    private final LoanUseCase loanUseCase;

    public LoanRestController(LoanUseCase loanUseCase) {
        this.loanUseCase = loanUseCase;
    }

    /** GET /api/loans?status=ACTIVE|RETURNED|LOST (optional filter). */
    public void list(Context ctx) {
        String status = ctx.queryParam("status");
        List<Loan> loans;
        if (status == null || status.isBlank()) {
            loans = loanUseCase.listAll();
        } else {
            try {
                loans = loanUseCase.listByStatus(LoanStatus.valueOf(status.trim().toUpperCase()));
            } catch (IllegalArgumentException ex) {
                throw new DomainException("Estado no válido. Use ACTIVE, RETURNED o LOST");
            }
        }
        ctx.json(toResponses(loans));
    }

    public void overdue(Context ctx) {
        ctx.json(toResponses(loanUseCase.listOverdue()));
    }

    public void get(Context ctx) {
        ctx.json(RestDtoMapper.toResponse(loanUseCase.getById(pathId(ctx)), loanUseCase.today()));
    }

    public void create(Context ctx) {
        LoanRequest body = ctx.bodyAsClass(LoanRequest.class);
        Loan loan = loanUseCase.lend(
                required(body.studentId(), "studentId"),
                required(body.equipmentId(), "equipmentId"),
                body.quantity() == null ? 1 : body.quantity(),
                required(body.dueDate(), "dueDate"),
                required(body.lentBy(), "lentBy"),
                body.notes());
        ctx.status(201).json(RestDtoMapper.toResponse(loan, loanUseCase.today()));
    }

    /** PATCH /api/loans/{id}/return */
    public void giveBack(Context ctx) {
        Loan loan = loanUseCase.giveBack(pathId(ctx), notesOf(ctx));
        ctx.json(RestDtoMapper.toResponse(loan, loanUseCase.today()));
    }

    /** PATCH /api/loans/{id}/lost */
    public void reportLost(Context ctx) {
        Loan loan = loanUseCase.reportLost(pathId(ctx), notesOf(ctx));
        ctx.json(RestDtoMapper.toResponse(loan, loanUseCase.today()));
    }

    private static String notesOf(Context ctx) {
        if (ctx.body().isBlank()) {
            return null;
        }
        return ctx.bodyAsClass(LoanActionRequest.class).notes();
    }

    private List<LoanResponse> toResponses(List<Loan> loans) {
        LocalDate today = loanUseCase.today();
        return loans.stream().map(l -> RestDtoMapper.toResponse(l, today)).toList();
    }
}
