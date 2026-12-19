package co.edu.usta.schoolsports.adapter.in.web.controller;

import co.edu.usta.schoolsports.core.exception.DomainException;
import co.edu.usta.schoolsports.core.model.LoanStatus;
import co.edu.usta.schoolsports.port.in.LoanUseCase;
import co.edu.usta.schoolsports.port.in.ReportUseCase;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

/** Report page and PDF downloads from the browser. */
@Controller
@RequestMapping("/reports")
public class ReportWebController {

    private final ReportUseCase reportUseCase;
    private final LoanUseCase loanUseCase;

    public ReportWebController(ReportUseCase reportUseCase, LoanUseCase loanUseCase) {
        this.reportUseCase = reportUseCase;
        this.loanUseCase = loanUseCase;
    }

    @GetMapping
    public String form(Model model) {
        LocalDate today = loanUseCase.today();
        model.addAttribute("from", today.withDayOfMonth(1));
        model.addAttribute("to", today);
        model.addAttribute("statuses", LoanStatus.values());
        return "reports/form";
    }

    @GetMapping("/loans.pdf")
    public Object loansPdf(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                           @RequestParam(required = false) LoanStatus status,
                           Model model) {
        try {
            byte[] pdf = reportUseCase.loansReport(from, to, status);
            return pdfResponse(pdf, "reporte-prestamos-" + from + "_" + to + ".pdf");
        } catch (DomainException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("from", from);
            model.addAttribute("to", to);
            model.addAttribute("statuses", LoanStatus.values());
            return "reports/form";
        }
    }

    @GetMapping("/loans/{id}/receipt.pdf")
    public ResponseEntity<byte[]> receiptPdf(@PathVariable Long id) {
        return pdfResponse(reportUseCase.loanReceipt(id), "comprobante-prestamo-" + id + ".pdf");
    }

    private static ResponseEntity<byte[]> pdfResponse(byte[] pdf, String fileName) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment().filename(fileName).build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }
}
