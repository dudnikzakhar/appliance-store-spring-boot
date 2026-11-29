package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDto;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceFilterDto;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceFormDto;
import com.epam.rd.autocode.assessment.appliances.exception.BusinessRuleException;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/appliances")
@RequiredArgsConstructor
public class ApplianceController {

    private final ApplianceService applianceService;
    private final ManufacturerService manufacturerService;

    @GetMapping
    public String list(@Valid @ModelAttribute("filter") ApplianceFilterDto filter,
                       BindingResult bindingResult,
                       Model model) {
        populateFilterOptions(model);
        if (bindingResult.hasErrors()) {
            Page<ApplianceDto> page = applianceService.findAll(new ApplianceFilterDto());
            model.addAttribute("page", page);
            model.addAttribute("appliances", page.getContent());
            return "appliance/appliances";
        }
        try {
            Page<ApplianceDto> page = applianceService.findAll(filter);
            model.addAttribute("page", page);
            model.addAttribute("appliances", page.getContent());
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            Page<ApplianceDto> page = applianceService.findAll(new ApplianceFilterDto());
            model.addAttribute("page", page);
            model.addAttribute("appliances", page.getContent());
        }
        return "appliance/appliances";
    }

    @GetMapping("/add")
    public String showCreateForm(Model model) {
        model.addAttribute("appliance", new ApplianceFormDto());
        populateFormOptions(model);
        return "appliance/newAppliance";
    }

    @GetMapping("/add-appliance")
    public String redirectCreateForm() {
        return "redirect:/appliances/add";
    }

    @PostMapping("/add-appliance")
    public String create(@Valid @ModelAttribute("appliance") ApplianceFormDto dto,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateFormOptions(model);
            return "appliance/newAppliance";
        }
        applianceService.create(dto);
        redirectAttributes.addFlashAttribute("successMessage", "Appliance created successfully");
        return "redirect:/appliances";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("appliance", applianceService.findFormById(id));
        populateFormOptions(model);
        return "appliance/newAppliance";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("appliance") ApplianceFormDto dto,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            dto.setId(id);
            populateFormOptions(model);
            return "appliance/newAppliance";
        }
        applianceService.update(id, dto);
        redirectAttributes.addFlashAttribute("successMessage", "Appliance updated successfully");
        return "redirect:/appliances";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            applianceService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Appliance deleted successfully");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/appliances";
    }

    private void populateFormOptions(Model model) {
        model.addAttribute("categories", Category.values());
        model.addAttribute("powerTypes", PowerType.values());
        model.addAttribute("manufacturers", manufacturerService.findAll());
    }

    private void populateFilterOptions(Model model) {
        model.addAttribute("categories", Category.values());
        model.addAttribute("powerTypes", PowerType.values());
        model.addAttribute("manufacturers", manufacturerService.findAll());
    }
}
