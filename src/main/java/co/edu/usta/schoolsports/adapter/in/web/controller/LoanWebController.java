package co.edu.usta.schoolsports.adapter.in.web.controller;

import co.edu.usta.schoolsports.adapter.in.web.form.LoanForm;
import co.edu.usta.schoolsports.core.exception.DomainException;
import co.edu.usta.schoolsports.core.model.Equipment;
import co.edu.usta.schoolsports.core.model.Loan;
import co.edu.usta.schoolsports.core.model.LoanStatus;
import co.edu.usta.schoolsports.core.model.Student;
import co.edu.usta.schoolsports.port.in.EquipmentUseCase;
import co.edu.usta.schoolsports.port.in.LoanUseCase;
import co.edu.usta.schoolsports.port.in.StudentUseCase;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/** HTML views for loans: create, list, detail and state changes. */
@Controller
@RequestMapping("/loans")
public class LoanWebController {

    private final LoanUseCase loanUseCase;
    private final StudentUseCase studentUseCase;
    private final EquipmentUseCase equipmentUseCase;

    public LoanWebController(LoanUseCase loanUseCase, StudentUseCase studentUseCase, EquipmentUseCase equipmentUseCase) {
        this.loanUseCase = loanUseCase;
        this.studentUseCase = studentUseCase;
        this.equipmentUseCase = equipmentUseCase;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String status, Model model) {
        List<Loan> loans;
        if ("OVERDUE".equals(status)) {
            loans = loanUseCase.listOverdue();
        } else if (status != null && !status.isBlank()) {
            try {
                loans = loanUseCase.listByStatus(LoanStatus.valueOf(status));
            } catch (IllegalArgumentException ex) {
                loans = loanUseCase.listAll();
                status = null;
            }
        } else {
            loans = loanUseCase.listAll();
        }
        model.addAttribute("loans", loans);
        model.addAttribute("status", status);
        model.addAttribute("statuses", LoanStatus.values());
        model.addAttribute("today", loanUseCase.today());
        return "loans/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        LoanForm form = new LoanForm();
        form.setDueDate(loanUseCase.today().plusDays(1));
        model.addAttribute("form", form);
        fillFormOptions(model);
        return "loans/form";
    }

    @PostMapping
    public String create(@ModelAttribute("form") LoanForm form, Authentication auth,
                         Model model, RedirectAttributes flash) {
        try {
            if (form.getStudentId() == null) throw new DomainException("Seleccione un estudiante");
            if (form.getEquipmentId() == null) throw new DomainException("Seleccione un implemento");
            int quantity = form.getQuantity() == null ? 1 : form.getQuantity();
            Loan loan = loanUseCase.lend(form.getStudentId(), form.getEquipmentId(), quantity,
                    form.getDueDate(), auth.getName(), form.getNotes());
            flash.addFlashAttribute("success", "Préstamo N.º " + loan.getId() + " registrado. Puede imprimir el comprobante.");
            return "redirect:/loans/" + loan.getId();
        } catch (DomainException ex) {
            model.addAttribute("error", ex.getMessage());
            fillFormOptions(model);
            return "loans/form";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("loan", loanUseCase.getById(id));
        model.addAttribute("today", loanUseCase.today());
        return "loans/detail";
    }

    @PostMapping("/{id}/return")
    public String giveBack(@PathVariable Long id, @RequestParam(required = false) String notes, RedirectAttributes flash) {
        try {
            loanUseCase.giveBack(id, notes);
            flash.addFlashAttribute("success", "Devolución registrada correctamente");
        } catch (DomainException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/loans/" + id;
    }

    @PostMapping("/{id}/lost")
    public String reportLost(@PathVariable Long id, @RequestParam(required = false) String notes, RedirectAttributes flash) {
        try {
            loanUseCase.reportLost(id, notes);
            flash.addFlashAttribute("success", "Se registró el implemento como perdido o dañado");
        } catch (DomainException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/loans/" + id;
    }

    private void fillFormOptions(Model model) {
        List<Student> students = studentUseCase.listAll().stream().filter(Student::isActive).toList();
        List<Equipment> equipment = equipmentUseCase.listAll().stream().filter(Equipment::isAvailable).toList();
        model.addAttribute("students", students);
        model.addAttribute("equipmentList", equipment);
        model.addAttribute("today", loanUseCase.today());
        model.addAttribute("maxDueDate", loanUseCase.today().plusDays(Loan.MAX_LOAN_DAYS));
    }
}
