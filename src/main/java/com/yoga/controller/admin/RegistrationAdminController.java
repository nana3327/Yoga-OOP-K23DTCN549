package com.yoga.controller.admin;

import com.yoga.exception.BusinessRuleException;
import com.yoga.service.RegistrationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Duyệt/từ chối yêu cầu tham gia lớp của học viên. */
@Controller
@RequestMapping("/admin/registrations")
public class RegistrationAdminController {
    private final RegistrationService registrationService;

    public RegistrationAdminController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("registrations", registrationService.summariesAll());
        return "admin/registrations/list";
    }

    @PostMapping("/{id}/approve")
    public String approve(@PathVariable long id, RedirectAttributes redirectAttributes) {
        try {
            registrationService.approve(id);
            redirectAttributes.addFlashAttribute("success", "Đã xác nhận đăng ký.");
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/registrations";
    }

    @PostMapping("/{id}/reject")
    public String reject(@PathVariable long id, RedirectAttributes redirectAttributes) {
        try {
            registrationService.reject(id);
            redirectAttributes.addFlashAttribute("success", "Đã từ chối yêu cầu.");
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/registrations";
    }
}
