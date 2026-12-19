package co.edu.usta.schoolsports.adapter.in.web.controller;

import co.edu.usta.schoolsports.core.model.Equipment;
import co.edu.usta.schoolsports.core.model.LoanStatus;
import co.edu.usta.schoolsports.port.in.EquipmentUseCase;
import co.edu.usta.schoolsports.port.in.LoanUseCase;
import co.edu.usta.schoolsports.port.in.StudentUseCase;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/** Dashboard and login page. */
@Controller
public class HomeController {

    private final StudentUseCase studentUseCase;
    private final EquipmentUseCase equipmentUseCase;
    private final LoanUseCase loanUseCase;

    public HomeController(StudentUseCase studentUseCase, EquipmentUseCase equipmentUseCase, LoanUseCase loanUseCase) {
        this.studentUseCase = studentUseCase;
        this.equipmentUseCase = equipmentUseCase;
        this.loanUseCase = loanUseCase;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        List<Equipment> equipment = equipmentUseCase.listAll();
        model.addAttribute("studentCount", studentUseCase.listAll().size());
        model.addAttribute("equipmentUnits", equipment.stream().mapToInt(Equipment::getTotalQuantity).sum());
        model.addAttribute("availableUnits", equipment.stream().mapToInt(Equipment::getAvailableQuantity).sum());
        model.addAttribute("activeLoans", loanUseCase.listByStatus(LoanStatus.ACTIVE).size());
        model.addAttribute("overdueLoans", loanUseCase.listOverdue());
        model.addAttribute("lowStock", equipment.stream()
                .filter(e -> e.getTotalQuantity() > 0 && e.getAvailableQuantity() == 0).toList());
        model.addAttribute("today", loanUseCase.today());
        return "index";
    }
}
