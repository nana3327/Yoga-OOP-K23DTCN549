package com.yoga.controller.teacher;

import com.yoga.service.TeacherPortalService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/** Trang tổng quan riêng của giảng viên hiện đang đăng nhập. */
@Controller
@RequestMapping("/teacher")
public class TeacherDashboardController {
    private final TeacherPortalService teacherPortalService;

    public TeacherDashboardController(TeacherPortalService teacherPortalService) {
        this.teacherPortalService = teacherPortalService;
    }

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Authentication authentication, Model model) {
        model.addAttribute("dashboard", teacherPortalService.dashboard(authentication.getName()));
        return "teacher/dashboard";
    }
}
