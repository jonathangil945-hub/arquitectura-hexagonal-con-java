package co.edu.usta.schoolsports.adapter.in.web.controller;

import co.edu.usta.schoolsports.adapter.in.web.form.EquipmentForm;
import co.edu.usta.schoolsports.core.exception.DomainException;
import co.edu.usta.schoolsports.core.model.Equipment;
import co.edu.usta.schoolsports.core.model.EquipmentCategory;
import co.edu.usta.schoolsports.port.in.EquipmentUseCase;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** HTML views for the equipment inventory. */
@Controller
@RequestMapping("/equipment")
public class EquipmentWebController {

    private final EquipmentUseCase equipmentUseCase;

    public EquipmentWebController(EquipmentUseCase equipmentUseCase) {
        this.equipmentUseCase = equipmentUseCase;
    }

    @ModelAttribute("categories")
    public EquipmentCategory[] categories() {
        return EquipmentCategory.values();
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("equipmentList", equipmentUseCase.listAll());
        return "equipment/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new EquipmentForm());
        model.addAttribute("editing", false);
        return "equipment/form";
    }

    @PostMapping
    public String create(@ModelAttribute("form") EquipmentForm form, Model model, RedirectAttributes flash) {
        try {
            Equipment e = equipmentUseCase.register(form.getCode(), form.getName(), form.getCategory(), form.totalOrZero());
            flash.addFlashAttribute("success", "Implemento " + e.getCode() + " registrado correctamente");
            return "redirect:/equipment";
        } catch (DomainException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("editing", false);
            return "equipment/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Equipment e = equipmentUseCase.getById(id);
        model.addAttribute("form", EquipmentForm.from(e));
        model.addAttribute("equipmentId", id);
        model.addAttribute("lent", e.getLentQuantity());
        model.addAttribute("editing", true);
        return "equipment/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute("form") EquipmentForm form,
                         Model model, RedirectAttributes flash) {
        try {
            Equipment e = equipmentUseCase.update(id, form.getName(), form.getCategory(), form.totalOrZero());
            flash.addFlashAttribute("success", "Implemento " + e.getCode() + " actualizado");
            return "redirect:/equipment";
        } catch (DomainException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("equipmentId", id);
            model.addAttribute("lent", equipmentUseCase.getById(id).getLentQuantity());
            model.addAttribute("editing", true);
            return "equipment/form";
        }
    }
}
