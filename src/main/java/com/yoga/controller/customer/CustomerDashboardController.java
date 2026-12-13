package com.yoga.controller.customer;

import com.yoga.dto.RegistrationSummary;
import com.yoga.service.ClassService;
import com.yoga.service.RegistrationService;
import com.yoga.service.AttendanceService;
import com.yoga.exception.BusinessRuleException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Dashboard và thao tác đăng ký lớp của học viên đã xác thực. */
@Controller
@RequestMapping("/customer")
public class CustomerDashboardController {
    private final RegistrationService registrationService;
    private final ClassService classService;
    private final AttendanceService attendanceService;

    public CustomerDashboardController(RegistrationService registrationService, ClassService classService,
                                       AttendanceService attendanceService) {
        this.registrationService = registrationService;
        this.classService = classService;
        this.attendanceService = attendanceService;
    }

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Authentication authentication, Model model) {
        model.addAttribute("registrations",
                registrationService.summariesForCurrentCustomer(authentication.getName()));
        model.addAttribute("classes", classService.listPublic());
        model.addAttribute("attendanceHistory", attendanceService.historyForCustomer(authentication.getName()));
        return "customer/dashboard";
    }

    @PostMapping("/registrations")
    public String register(Authentication authentication, @RequestParam long classId,
                           @RequestParam int packageMonths, RedirectAttributes redirectAttributes) {
        try {
            registrationService.register(authentication.getName(), classId, packageMonths);
            redirectAttributes.addFlashAttribute("success", "Đã gửi yêu cầu đăng ký. Trung tâm sẽ xác nhận sớm.");
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/customer/dashboard";
    }

    @PostMapping("/registrations/cancel")
    public String cancel(Authentication authentication, @RequestParam long registrationId,
                         RedirectAttributes redirectAttributes) {
        try {
            registrationService.cancel(authentication.getName(), registrationId);
            redirectAttributes.addFlashAttribute("success", "Đã hủy yêu cầu đăng ký.");
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/customer/dashboard";
    }
}
