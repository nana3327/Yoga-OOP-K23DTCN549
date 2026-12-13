package com.yoga.controller.teacher;

import com.yoga.service.TeacherPortalService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/** Trang chấm công và bảng lương chỉ đọc của giảng viên hiện hành. */
@Controller
@RequestMapping("/teacher")
public class TeacherFinanceController {
    private final TeacherPortalService teacherPortalService;

    public TeacherFinanceController(TeacherPortalService teacherPortalService) {
        this.teacherPortalService = teacherPortalService;
    }

    @GetMapping("/work-logs")
    public String workLogs(Authentication authentication, Model model) {
        model.addAttribute("dashboard", teacherPortalService.dashboard(authentication.getName()));
        return "teacher/work-logs";
    }

    @GetMapping("/payrolls")
    public String payrolls(Authentication authentication, Model model) {
        model.addAttribute("dashboard", teacherPortalService.dashboard(authentication.getName()));
        return "teacher/payrolls";
    }
}
