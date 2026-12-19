package co.edu.usta.schoolsports.adapter.in.web.controller;

import co.edu.usta.schoolsports.adapter.in.web.form.StudentForm;
import co.edu.usta.schoolsports.core.exception.DomainException;
import co.edu.usta.schoolsports.core.model.Student;
import co.edu.usta.schoolsports.port.in.StudentUseCase;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** HTML views for students: list, create and edit. */
@Controller
@RequestMapping("/students")
public class StudentWebController {

    private final StudentUseCase studentUseCase;

    public StudentWebController(StudentUseCase studentUseCase) {
        this.studentUseCase = studentUseCase;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("students", studentUseCase.listAll());
        return "students/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new StudentForm());
        model.addAttribute("editing", false);
        return "students/form";
    }

    @PostMapping
    public String create(@ModelAttribute("form") StudentForm form, Model model, RedirectAttributes flash) {
        try {
            Student s = studentUseCase.register(form.getDocumentNumber(), form.getFullName(), form.getGrade(), form.getEmail());
            flash.addFlashAttribute("success", "Estudiante " + s.getFullName() + " registrado correctamente");
            return "redirect:/students";
        } catch (DomainException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("editing", false);
            return "students/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", StudentForm.from(studentUseCase.getById(id)));
        model.addAttribute("studentId", id);
        model.addAttribute("editing", true);
        return "students/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute("form") StudentForm form,
                         Model model, RedirectAttributes flash) {
        try {
            Student s = studentUseCase.update(id, form.getFullName(), form.getGrade(), form.getEmail(), form.isActive());
            flash.addFlashAttribute("success", "Datos de " + s.getFullName() + " actualizados");
            return "redirect:/students";
        } catch (DomainException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("studentId", id);
            model.addAttribute("editing", true);
            return "students/form";
        }
    }
}
