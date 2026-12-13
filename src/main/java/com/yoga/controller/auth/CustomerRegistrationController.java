package com.yoga.controller.auth;

import com.yoga.dto.CustomerRegistrationForm;
import com.yoga.exception.BusinessRuleException;
import com.yoga.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

/** Đăng ký tài khoản học viên trước khi dùng chức năng đặt lớp. */
@Controller
public class CustomerRegistrationController {
    private final CustomerService customerService;

    public CustomerRegistrationController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/register")
    public String form(Model model) {
        model.addAttribute("registrationForm", new CustomerRegistrationForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid CustomerRegistrationForm registrationForm, BindingResult errors, Model model) {
        if (errors.hasErrors()) return "auth/register";
        try {
            customerService.register(registrationForm);
        } catch (BusinessRuleException exception) {
            errors.reject("customer.register", exception.getMessage());
            return "auth/register";
        }
        return "redirect:/login?registered";
    }
}
