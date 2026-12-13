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

    /**
     * Khởi tạo AdminDashboardController với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param dashboardService giá trị dashboardService phục vụ thao tác
     */
    public AdminDashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * Tổng hợp dữ liệu bảng điều khiển của người dùng đã xác thực và chuyển cho tầng hiển thị.
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("stats", dashboardService.adminStats());
        model.addAttribute("pageTitle", "Tổng quan");
        return "admin/dashboard";
    }
}
