package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.EmployeeCreateDto;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDto;
import com.epam.rd.autocode.assessment.appliances.exception.BusinessRuleException;
import com.epam.rd.autocode.assessment.appliances.exception.DuplicateResourceException;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "id") String sortBy,
                       @RequestParam(defaultValue = "desc") String sortDir,
                       @PageableDefault(size = 10) Pageable pageable,
                       Model model) {
        String effectiveSortBy = "department".equalsIgnoreCase(sortBy) ? "department" : "id";
        String effectiveSortDir = "asc".equalsIgnoreCase(sortDir) ? "asc" : "desc";
        Page<EmployeeDto> page = employeeService.findAll(keyword, effectiveSortBy, effectiveSortDir, pageable);
        model.addAttribute("page", page);
        model.addAttribute("employees", page.getContent());
        model.addAttribute("keyword", keyword);
        model.addAttribute("sortBy", effectiveSortBy);
        model.addAttribute("sortDir", effectiveSortDir);
        return "employee/employees";
    }

    @GetMapping("/add")
    public String showCreateForm(Model model) {
        model.addAttribute("employee", new EmployeeCreateDto());
        return "employee/newEmployee";
    }

    @GetMapping("/add-employee")
    public String redirectCreateForm() {
        return "redirect:/employees/add";
    }

    @PostMapping("/add-employee")
    public String create(@Valid @ModelAttribute("employee") EmployeeCreateDto dto,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "employee/newEmployee";
        }
        try {
            employeeService.create(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Employee created successfully");
            return "redirect:/employees";
        } catch (DuplicateResourceException | BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "employee/newEmployee";
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("employee", employeeService.findById(id));
        return "employee/editEmployee";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("employee") EmployeeDto dto,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            dto.setId(id);
            return "employee/editEmployee";
        }
        try {
            employeeService.update(id, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Employee updated successfully");
            return "redirect:/employees";
        } catch (DuplicateResourceException | BusinessRuleException ex) {
            dto.setId(id);
            model.addAttribute("errorMessage", ex.getMessage());
            return "employee/editEmployee";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            employeeService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Employee deleted successfully");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/employees";
    }
}
