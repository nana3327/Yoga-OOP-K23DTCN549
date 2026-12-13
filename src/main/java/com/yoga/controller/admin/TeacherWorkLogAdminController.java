package com.yoga.controller.admin;

import com.yoga.exception.BusinessRuleException;
import com.yoga.service.TeacherWorkLogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Quản trị viên duyệt hoặc từ chối các đề nghị chấm công. */
@Controller
@RequestMapping("/admin/work-logs")
public class TeacherWorkLogAdminController {
    private final TeacherWorkLogService workLogService;

    public TeacherWorkLogAdminController(TeacherWorkLogService workLogService) {
        this.workLogService = workLogService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("workLogs", workLogService.pendingForAdmin());
        return "admin/work-logs";
    }

    @PostMapping("/{id}/approve")
    public String approve(@PathVariable long id, org.springframework.security.core.Authentication authentication,
                          RedirectAttributes redirectAttributes) {
        try {
            workLogService.approve(authentication.getName(), id);
            redirectAttributes.addFlashAttribute("success", "Đã duyệt giờ công.");
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/work-logs";
    }

    @PostMapping("/{id}/reject")
    public String reject(@PathVariable long id, RedirectAttributes redirectAttributes) {
        try {
            workLogService.reject(id);
            redirectAttributes.addFlashAttribute("success", "Đã từ chối đề nghị chấm công.");
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/work-logs";
    }
}
