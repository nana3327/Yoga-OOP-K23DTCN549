package com.yoga.controller.admin;

import com.yoga.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/** Trang dashboard quản trị viên. */
@Controller
@RequestMapping("/admin")
public class AdminDashboardController {
    private final DashboardService dashboardService;

    public AdminDashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("stats", dashboardService.adminStats());
        model.addAttribute("pageTitle", "Tổng quan");
        return "admin/dashboard";
    }
}
