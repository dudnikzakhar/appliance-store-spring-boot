package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDto;
import com.epam.rd.autocode.assessment.appliances.dto.ClientRegistrationDto;
import com.epam.rd.autocode.assessment.appliances.exception.BusinessRuleException;
import com.epam.rd.autocode.assessment.appliances.exception.DuplicateResourceException;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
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
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @PageableDefault(size = 10) Pageable pageable,
                       Model model) {
        Page<ClientDto> page = clientService.findAll(keyword, pageable);
        model.addAttribute("page", page);
        model.addAttribute("clients", page.getContent());
        model.addAttribute("keyword", keyword);
        return "client/clients";
    }

    @GetMapping("/add")
    public String showCreateForm(Model model) {
        model.addAttribute("client", new ClientRegistrationDto());
        return "client/newClient";
    }

    @GetMapping("/add-client")
    public String redirectCreateForm() {
        return "redirect:/clients/add";
    }

    @PostMapping("/add-client")
    public String create(@Valid @ModelAttribute("client") ClientRegistrationDto dto,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "client/newClient";
        }
        try {
            clientService.register(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Client created successfully");
            return "redirect:/clients";
        } catch (DuplicateResourceException | BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "client/newClient";
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("client", clientService.findById(id));
        return "client/editClient";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("client") ClientDto dto,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            dto.setId(id);
            return "client/editClient";
        }
        try {
            clientService.update(id, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Client updated successfully");
            return "redirect:/clients";
        } catch (DuplicateResourceException | BusinessRuleException ex) {
            dto.setId(id);
            model.addAttribute("errorMessage", ex.getMessage());
            return "client/editClient";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            clientService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Client deleted successfully");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/clients";
    }
}
