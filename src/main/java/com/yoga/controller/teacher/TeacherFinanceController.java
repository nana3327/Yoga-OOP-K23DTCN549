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

    /**
     * Khởi tạo TeacherFinanceController với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param teacherPortalService giá trị teacherPortalService phục vụ thao tác
     */
    public TeacherFinanceController(TeacherPortalService teacherPortalService) {
        this.teacherPortalService = teacherPortalService;
    }

    /**
     * Hiển thị lịch sử chấm công của giảng viên đang đăng nhập.
     * @param authentication thông tin người dùng đã xác thực
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @GetMapping("/work-logs")
    public String workLogs(Authentication authentication, Model model) {
        model.addAttribute("dashboard", teacherPortalService.dashboard(authentication.getName()));
        return "teacher/work-logs";
    }

    /**
     * Hiển thị các bảng lương của giảng viên đang đăng nhập.
     * @param authentication thông tin người dùng đã xác thực
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @GetMapping("/payrolls")
    public String payrolls(Authentication authentication, Model model) {
        model.addAttribute("dashboard", teacherPortalService.dashboard(authentication.getName()));
        return "teacher/payrolls";
    }
}
