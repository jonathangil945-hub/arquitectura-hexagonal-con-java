package co.edu.usta.schoolsports.adapter.in.rest.controller;

import co.edu.usta.schoolsports.core.exception.DomainException;
import co.edu.usta.schoolsports.core.model.LoanStatus;
import co.edu.usta.schoolsports.port.in.ReportUseCase;
import io.javalin.http.Context;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import static co.edu.usta.schoolsports.adapter.in.rest.controller.RestSupport.pathId;

/** REST endpoints that return PDF files. */
public class ReportRestController {

    private final ReportUseCase reportUseCase;

    public ReportRestController(ReportUseCase reportUseCase) {
        this.reportUseCase = reportUseCase;
    }

    /** GET /api/reports/loans?from=2026-11-01&to=2026-11-30&status=ACTIVE */
    public void loans(Context ctx) {
        LocalDate from = parseDate(ctx.queryParam("from"), "from");
        LocalDate to = parseDate(ctx.queryParam("to"), "to");
        String statusParam = ctx.queryParam("status");
        LoanStatus status = null;
        if (statusParam != null && !statusParam.isBlank()) {
            try {
                status = LoanStatus.valueOf(statusParam.trim().toUpperCase());
            } catch (IllegalArgumentException ex) {
                throw new DomainException("Estado no válido. Use ACTIVE, RETURNED o LOST");
            }
        }
        sendPdf(ctx, reportUseCase.loansReport(from, to, status), "reporte-prestamos-" + from + "_" + to + ".pdf");
    }

    /** GET /api/reports/loans/{id}/receipt */
    public void receipt(Context ctx) {
        Long id = pathId(ctx);
        sendPdf(ctx, reportUseCase.loanReceipt(id), "comprobante-prestamo-" + id + ".pdf");
    }

    private static void sendPdf(Context ctx, byte[] pdf, String fileName) {
        ctx.contentType("application/pdf");
        ctx.header("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
        ctx.result(pdf);
    }

    private static LocalDate parseDate(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new DomainException("El parámetro '" + name + "' es obligatorio (formato yyyy-MM-dd)");
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException ex) {
            throw new DomainException("El parámetro '" + name + "' debe tener el formato yyyy-MM-dd");
        }
    }
}
