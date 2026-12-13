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

    /**
     * Khởi tạo CustomerRegistrationController với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param customerService giá trị customerService phục vụ thao tác
     */
    public CustomerRegistrationController(CustomerService customerService) {
        this.customerService = customerService;
    }

    /**
     * Thực hiện thao tác form trong phạm vi trách nhiệm của CustomerRegistrationController.
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    @GetMapping("/register")
    public String form(Model model) {
        model.addAttribute("registrationForm", new CustomerRegistrationForm());
        return "auth/register";
    }

    /**
     * Tạo mới dữ liệu CustomerRegistrationController sau khi kiểm tra các điều kiện đầu vào.
     * @param registrationForm giá trị registrationForm phục vụ thao tác
     * @param errors kết quả validation của biểu mẫu
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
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
