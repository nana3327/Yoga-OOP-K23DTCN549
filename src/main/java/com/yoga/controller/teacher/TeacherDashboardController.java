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

    /**
     * Khởi tạo TeacherDashboardController với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param teacherPortalService giá trị teacherPortalService phục vụ thao tác
     */
    public TeacherDashboardController(TeacherPortalService teacherPortalService) {
        this.teacherPortalService = teacherPortalService;
    }

    /**
     * Tổng hợp dữ liệu bảng điều khiển của người dùng đã xác thực và chuyển cho tầng hiển thị.
     * @param authentication thông tin người dùng đã xác thực
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Authentication authentication, Model model) {
        model.addAttribute("dashboard", teacherPortalService.dashboard(authentication.getName()));
        return "teacher/dashboard";
    }
}
