package com.yoga.controller.admin;

import com.yoga.dto.CustomerForm;
import com.yoga.entity.Customer;
import com.yoga.exception.BusinessRuleException;
import com.yoga.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Quản trị hồ sơ học viên và khóa tài khoản khi lưu trữ hồ sơ. */
@Controller
@RequestMapping("/admin/customers")
public class CustomerAdminController {
    private final CustomerService customerService;

    public CustomerAdminController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword, Model model) {
        model.addAttribute("customers", customerService.search(keyword));
        model.addAttribute("keyword", keyword);
        model.addAttribute("pageTitle", "Quản lý học viên");
        return "admin/customers/list";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable long id, Model model) {
        Customer customer = customerService.findById(id);
        CustomerForm form = new CustomerForm();
        form.setFullName(customer.getFullName());
        form.setEmail(customer.getEmail());
        form.setPhone(customer.getPhone());
        form.setBirthday(customer.getBirthday());
        form.setGender(customer.getGender());
        form.setAddress(customer.getAddress());
        model.addAttribute("customerForm", form);
        model.addAttribute("customerId", id);
        return "admin/customers/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable long id, @Valid CustomerForm customerForm,
                         BindingResult errors, Model model, RedirectAttributes redirectAttributes) {
        if (errors.hasErrors()) {
            model.addAttribute("customerId", id);
            return "admin/customers/form";
        }
        try {
            customerService.update(id, customerForm);
            redirectAttributes.addFlashAttribute("success", "Đã cập nhật hồ sơ học viên.");
        } catch (BusinessRuleException exception) {
            errors.reject("customer.update", exception.getMessage());
            model.addAttribute("customerId", id);
            return "admin/customers/form";
        }
        return "redirect:/admin/customers";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id, RedirectAttributes redirectAttributes) {
        try {
            customerService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Đã lưu trữ hồ sơ học viên và khóa tài khoản.");
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/customers";
    }
}
