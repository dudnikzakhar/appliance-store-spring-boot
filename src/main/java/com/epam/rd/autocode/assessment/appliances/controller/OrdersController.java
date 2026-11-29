package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.OrderDto;
import com.epam.rd.autocode.assessment.appliances.dto.OrderRowDto;
import com.epam.rd.autocode.assessment.appliances.exception.BusinessRuleException;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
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
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrdersController {

    private final OrderService orderService;
    private final ClientService clientService;
    private final EmployeeService employeeService;
    private final ApplianceService applianceService;

    @GetMapping
    public String list(@RequestParam(required = false) Long clientId,
                       @RequestParam(required = false) Long employeeId,
                       @RequestParam(required = false) Boolean approved,
                       @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
                       Model model) {
        Page<OrderDto> page = orderService.findAll(clientId, employeeId, approved, pageable);
        model.addAttribute("page", page);
        model.addAttribute("orders", page.getContent());
        model.addAttribute("clientId", clientId);
        model.addAttribute("employeeId", employeeId);
        model.addAttribute("approved", approved);
        model.addAttribute("clients", clientService.findAll());
        model.addAttribute("employees", employeeService.findAll());
        return "order/orders";
    }

    @GetMapping("/add")
    public String showCreateForm(Model model) {
        model.addAttribute("order", new OrderDto());
        model.addAttribute("clients", clientService.findAll());
        model.addAttribute("employees", employeeService.findAll());
        return "order/newOrder";
    }

    @PostMapping("/add-order")
    public String create(@Valid @ModelAttribute("order") OrderDto dto,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("clients", clientService.findAll());
            model.addAttribute("employees", employeeService.findAll());
            return "order/newOrder";
        }
        OrderDto created = orderService.create(dto);
        redirectAttributes.addFlashAttribute("successMessage", "Order created successfully");
        return "redirect:/orders/" + created.getId() + "/edit";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        OrderDto order = orderService.findById(id);
        model.addAttribute("order", order);
        model.addAttribute("rows", order.getOrderRows());
        return "order/editOrder";
    }

    @GetMapping("/{id}/choice-appliance")
    public String showChoiceAppliance(@PathVariable Long id, Model model) {
        OrderDto order = orderService.findById(id);
        model.addAttribute("order", order);
        model.addAttribute("ordersId", id);
        model.addAttribute("appliances", applianceService.findAllList());
        model.addAttribute("row", new OrderRowDto());
        return "order/choiceAppliance";
    }

    @PostMapping("/{id}/add-into-order")
    public String addIntoOrder(@PathVariable Long id,
                               @Valid @ModelAttribute("row") OrderRowDto rowDto,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid appliance or quantity");
            return "redirect:/orders/" + id + "/choice-appliance";
        }
        try {
            orderService.addOrUpdateRow(id, rowDto);
            redirectAttributes.addFlashAttribute("successMessage", "Appliance added to order");
            return "redirect:/orders/" + id + "/edit";
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/orders/" + id + "/edit";
        }
    }

    @PostMapping("/{id}/rows/{rowId}/delete")
    public String removeRow(@PathVariable Long id,
                            @PathVariable Long rowId,
                            RedirectAttributes redirectAttributes) {
        try {
            orderService.removeRow(id, rowId);
            redirectAttributes.addFlashAttribute("successMessage", "Item removed from order");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/orders/" + id + "/edit";
    }

    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Long id,
                          @RequestParam(required = false) Long employeeId,
                          RedirectAttributes redirectAttributes) {
        try {
            orderService.approve(id, employeeId);
            redirectAttributes.addFlashAttribute("successMessage", "Order approved");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/orders";
    }

    @PostMapping("/{id}/unapprove")
    public String unapprove(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        orderService.unapprove(id);
        redirectAttributes.addFlashAttribute("successMessage", "Order unapproved");
        return "redirect:/orders";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            orderService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Order deleted successfully");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/orders";
    }
}
