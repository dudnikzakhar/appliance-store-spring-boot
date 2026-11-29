package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDto;
import com.epam.rd.autocode.assessment.appliances.exception.BusinessRuleException;
import com.epam.rd.autocode.assessment.appliances.exception.DuplicateResourceException;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
@RequestMapping("/manufacturers")
@RequiredArgsConstructor
public class ManufacturerController {

    private final ManufacturerService manufacturerService;

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @PageableDefault(size = 10, sort = "name", direction = Sort.Direction.ASC) Pageable pageable,
                       Model model) {
        Page<ManufacturerDto> page = manufacturerService.searchByName(keyword, pageable);
        model.addAttribute("page", page);
        model.addAttribute("manufacturers", page.getContent());
        model.addAttribute("keyword", keyword);
        return "manufacture/manufacturers";
    }

    @GetMapping("/add")
    public String showCreateForm(Model model) {
        model.addAttribute("manufacturer", new ManufacturerDto());
        return "manufacture/newManufacturer";
    }

    @GetMapping("/add-manufacturer")
    public String redirectCreateForm() {
        return "redirect:/manufacturers/add";
    }

    @PostMapping("/add-manufacturer")
    public String create(@Valid @ModelAttribute("manufacturer") ManufacturerDto dto,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "manufacture/newManufacturer";
        }
        try {
            manufacturerService.create(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Manufacturer created successfully");
            return "redirect:/manufacturers";
        } catch (DuplicateResourceException ex) {
            bindingResult.rejectValue("name", "duplicate", ex.getMessage());
            model.addAttribute("errorMessage", ex.getMessage());
            return "manufacture/newManufacturer";
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("manufacturer", manufacturerService.findById(id));
        return "manufacture/newManufacturer";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("manufacturer") ManufacturerDto dto,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            dto.setId(id);
            return "manufacture/newManufacturer";
        }
        try {
            manufacturerService.update(id, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Manufacturer updated successfully");
            return "redirect:/manufacturers";
        } catch (DuplicateResourceException ex) {
            dto.setId(id);
            bindingResult.rejectValue("name", "duplicate", ex.getMessage());
            model.addAttribute("errorMessage", ex.getMessage());
            return "manufacture/newManufacturer";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            manufacturerService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Manufacturer deleted successfully");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/manufacturers";
    }
}
