package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDto;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDto;
import com.epam.rd.autocode.assessment.appliances.dto.OrderDto;
import com.epam.rd.autocode.assessment.appliances.dto.OrderRowDto;
import com.epam.rd.autocode.assessment.appliances.exception.BusinessRuleException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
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

import java.util.Objects;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrdersController {

    private final OrderService orderService;
    private final ClientService clientService;
    private final EmployeeService employeeService;
    private final ApplianceService applianceService;

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Long clientId,
                       @RequestParam(required = false) Long employeeId,
                       @RequestParam(required = false) Boolean approved,
                       @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
                       Authentication authentication,
                       Model model) {
        boolean isStaff = isStaff(authentication);
        Long effectiveClientId = clientId;
        if (!isStaff) {
            ClientDto currentClient = findCurrentClientOrNull(authentication);
            effectiveClientId = currentClient != null ? currentClient.getId() : -1L;
        }

        Page<OrderDto> page = orderService.findAll(keyword, effectiveClientId, isStaff ? employeeId : null, approved, pageable);
        model.addAttribute("page", page);
        model.addAttribute("orders", page.getContent());
        model.addAttribute("keyword", keyword);
        model.addAttribute("clientId", clientId);
        model.addAttribute("employeeId", employeeId);
        model.addAttribute("approved", approved);
        model.addAttribute("isStaff", isStaff);
        if (isStaff) {
            model.addAttribute("clients", clientService.findAll());
            model.addAttribute("employees", employeeService.findAll());
        }
        return "order/orders";
    }

    @GetMapping("/add")
    public String showCreateForm(Authentication authentication, Model model) {
        OrderDto orderDto = new OrderDto();
        boolean isStaff = isStaff(authentication);
        if (!isStaff) {
            ClientDto currentClient = findCurrentClientOrNull(authentication);
            if (currentClient != null) {
                orderDto.setClientId(currentClient.getId());
                orderDto.setClientName(currentClient.getName());
            }
        }
        model.addAttribute("order", orderDto);
        model.addAttribute("isStaff", isStaff);
        model.addAttribute("clients", clientService.findAll());
        model.addAttribute("employees", employeeService.findAll());
        return "order/newOrder";
    }

    @GetMapping("/add-order")
    public String redirectCreateForm() {
        return "redirect:/orders/add";
    }

    @PostMapping("/add-order")
    public String create(@Valid @ModelAttribute("order") OrderDto dto,
                         BindingResult bindingResult,
                         Authentication authentication,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        boolean isStaff = isStaff(authentication);
        if (!isStaff) {
            ClientDto currentClient = findCurrentClientOrNull(authentication);
            if (currentClient != null) {
                dto.setClientId(currentClient.getId());
                dto.setEmployeeId(null);
            }
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("isStaff", isStaff);
            model.addAttribute("clients", clientService.findAll());
            model.addAttribute("employees", employeeService.findAll());
            return "order/newOrder";
        }
        OrderDto created = orderService.create(dto);
        redirectAttributes.addFlashAttribute("successMessage", "Order created successfully");
        return "redirect:/orders/" + created.getId() + "/edit";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Authentication authentication, Model model) {
        OrderDto order = orderService.findById(id);
        verifyOrderAccess(order, authentication);
        model.addAttribute("order", order);
        model.addAttribute("rows", order.getOrderRows());
        if (isAdmin(authentication)) {
            model.addAttribute("employees", employeeService.findAll());
        } else if (isStaff(authentication)) {
            model.addAttribute("currentEmployeeId", findCurrentEmployeeIdOrNull(authentication));
        }
        return "order/editOrder";
    }

    @PostMapping("/{id}/assign-employee")
    public String assignEmployee(@PathVariable Long id,
                                 @RequestParam(required = false) Long employeeId,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) {
        Long targetEmployeeId = isAdmin(authentication)
                ? employeeId
                : findCurrentEmployeeIdOrNull(authentication);

        if (targetEmployeeId == null) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    isAdmin(authentication) ? "Please select an employee" : "No employee profile found for current user");
            return "redirect:/orders/" + id + "/edit";
        }
        try {
            orderService.assignEmployee(id, targetEmployeeId);
            redirectAttributes.addFlashAttribute("successMessage", "Employee assigned to order");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/orders/" + id + "/edit";
    }

    @GetMapping("/{id}/choice-appliance")
    public String showChoiceAppliance(@PathVariable Long id, Authentication authentication, Model model) {
        OrderDto order = orderService.findById(id);
        verifyOrderAccess(order, authentication);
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
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        OrderDto order = orderService.findById(id);
        verifyOrderAccess(order, authentication);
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

    @PostMapping("/{id}/rows/{rowId}/quantity")
    public String updateRowQuantity(@PathVariable Long id,
                                    @PathVariable Long rowId,
                                    @RequestParam(required = false) Long number,
                                    RedirectAttributes redirectAttributes) {
        if (number == null || number <= 0) {
            redirectAttributes.addFlashAttribute("errorMessage", "Quantity must be a positive number");
            return "redirect:/orders/" + id + "/edit";
        }
        try {
            orderService.updateRowQuantity(id, rowId, number);
            redirectAttributes.addFlashAttribute("successMessage", "Quantity updated");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/orders/" + id + "/edit";
    }

    @PostMapping("/{id}/rows/{rowId}/delete")
    public String removeRow(@PathVariable Long id,
                            @PathVariable Long rowId,
                            Authentication authentication,
                            RedirectAttributes redirectAttributes) {
        OrderDto order = orderService.findById(id);
        verifyOrderAccess(order, authentication);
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
                          Authentication authentication,
                          RedirectAttributes redirectAttributes) {
        Long effectiveEmployeeId = employeeId;
        if (effectiveEmployeeId == null && authentication != null) {
            effectiveEmployeeId = findCurrentEmployeeIdOrNull(authentication);
        }
        try {
            orderService.approve(id, effectiveEmployeeId);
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
    public String delete(@PathVariable Long id,
                         Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        OrderDto order = orderService.findById(id);
        verifyOrderAccess(order, authentication);
        try {
            orderService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Order deleted successfully");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/orders";
    }

    private boolean isAdmin(Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    private boolean isStaff(Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_EMPLOYEE".equals(a.getAuthority()) || "ROLE_ADMIN".equals(a.getAuthority()));
    }

    private void verifyOrderAccess(OrderDto order, Authentication authentication) {
        if (isStaff(authentication)) {
            return;
        }
        ClientDto currentClient = findCurrentClientOrNull(authentication);
        if (currentClient == null || !Objects.equals(order.getClientId(), currentClient.getId())) {
            throw new AccessDeniedException("Clients can only access their own orders");
        }
    }

    private ClientDto findCurrentClientOrNull(Authentication authentication) {
        if (authentication == null) {
            return null;
        }
        try {
            return clientService.findByEmail(authentication.getName());
        } catch (ResourceNotFoundException ex) {
            return null;
        }
    }

    private Long findCurrentEmployeeIdOrNull(Authentication authentication) {
        if (authentication == null) {
            return null;
        }
        try {
            EmployeeDto employee = employeeService.findByEmail(authentication.getName());
            return employee.getId();
        } catch (ResourceNotFoundException ex) {
            return null;
        }
    }
}
